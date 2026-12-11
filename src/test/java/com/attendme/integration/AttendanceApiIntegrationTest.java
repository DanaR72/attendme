package com.attendme.integration;

import com.attendme.config.JwtService;
import com.attendme.entity.User;
import com.attendme.repository.AttendanceLogRepository;
import com.attendme.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AttendanceApiIntegrationTest extends IntegrationTestBase {

    @Autowired AttendanceLogRepository logRepo;
    @Autowired UserRepository userRepo;
    @Autowired JwtService jwtService;

    @Test
    @DisplayName("IT-01 تسجيل دخول المحاضر وفتح جلسة لشعبته")
    void instructorOpensSession() throws Exception {
        String token = login(SARAH, TEACH_PW);
        mvc.perform(post("/api/sections/" + SECTION_1 + "/sessions")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("lateAfterMin", 10))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").isNumber())
                .andExpect(jsonPath("$.sessionCode", matchesPattern("\\d{6}")))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.courseCode").value("CS3809"));
    }

    @Test
    @DisplayName("IT-02 تسجيل حضور الطالب المسجل باستخدام الرمز الصحيح")
    void studentChecksIn() throws Exception {
        JsonNode session = openSession(login(SARAH, TEACH_PW), SECTION_1);
        long sessionId = session.get("sessionId").asLong();
        String code = session.get("sessionCode").asText();

        mvc.perform(post("/api/sessions/" + sessionId + "/check-in")
                        .header("Authorization", bearer(login(STUDENT1, STUD_PW)))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("code", code))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PRESENT"))
                .andExpect(jsonPath("$.sessionId").value(sessionId));

        User student1 = userRepo.findByEmailIgnoreCase(STUDENT1).orElseThrow();
        assertTrue(logRepo.existsBySession_IdAndStudent_Id(sessionId, student1.getId()));
    }

    @Test
    @DisplayName("IT-03 إغلاق الجلسة من قِبل المحاضر واسترجاع القائمة الكاملة")
    void instructorClosesSession() throws Exception {
        String sarah = login(SARAH, TEACH_PW);
        JsonNode session = openSession(sarah, SECTION_1);
        long sessionId = session.get("sessionId").asLong();
        mvc.perform(post("/api/sessions/" + sessionId + "/check-in")
                        .header("Authorization", bearer(login(STUDENT1, STUD_PW)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("code", session.get("sessionCode").asText()))))
                .andExpect(status().isCreated());

        mvc.perform(patch("/api/sessions/" + sessionId + "/close").header("Authorization", bearer(sarah)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.session.status").value("CLOSED"))
                .andExpect(jsonPath("$.enrolled").value(7))
                .andExpect(jsonPath("$.present").value(1))
                .andExpect(jsonPath("$.absent").value(6))
                .andExpect(jsonPath("$.students", hasSize(7)))
                .andExpect(jsonPath("$.students[*].status", everyItem(notNullValue())));
    }

    @Test
    @DisplayName("IT-04 يرى الطالب مقرراته المسجلة فقط")
    void studentSeesOwnAttendance() throws Exception {
        mvc.perform(get("/api/me/attendance").header("Authorization", bearer(login(STUDENT1, STUD_PW))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].courseCode", containsInAnyOrder("CS3809", "CS2201")))
                .andExpect(jsonPath("$[0].closedSessions").value(8));
    }

    @Test
    @DisplayName("IT-05 يحصل المدير على تقرير الشعبة وتصدير ملف CSV")
    void adminReportAndExport() throws Exception {
        String admin = login(ADMIN, ADMIN_PW);
        mvc.perform(get("/api/reports/sections").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].courseCode").value("CS3809"))
                .andExpect(jsonPath("$[0].closedSessions").value(8))
                .andExpect(jsonPath("$[0].enrolledStudents").value(7));

        String csv = mvc.perform(get("/api/reports/sections/" + SECTION_1 + "/export").header("Authorization", bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String[] lines = csv.trim().split("\n");
        assertEquals("الرقم الجامعي,الاسم الكامل,حاضر,متأخر,غائب,نسبة الغياب", lines[0]);
        assertEquals(8, lines.length);
    }

    @Test
    @DisplayName("IT-06 لا يمكن للطالب استدعاء واجهة خاصة بالمحاضر")
    void studentCannotUseInstructorEndpoint() throws Exception {
        mvc.perform(get("/api/instructor/sections").header("Authorization", bearer(login(STUDENT1, STUD_PW))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("IT-07 رفض الطلبات بدون رمز دخول أو برمز منتهي الصلاحية")
    void missingOrExpiredToken() throws Exception {
        mvc.perform(get("/api/me/attendance"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));

        User student1 = userRepo.findByEmailIgnoreCase(STUDENT1).orElseThrow();
        String expired = jwtService.generateToken(student1, Duration.ofSeconds(-60));
        mvc.perform(get("/api/me/attendance").header("Authorization", bearer(expired)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("IT-08 لا يمكن لمحاضر قراءة جلسة محاضر آخر")
    void instructorCannotReadOtherInstructorsSession() throws Exception {
        long sessionId = openSession(login(SARAH, TEACH_PW), SECTION_1).get("sessionId").asLong();
        mvc.perform(get("/api/sessions/" + sessionId + "/attendance").header("Authorization", bearer(login(KHALID, TEACH_PW))))
                .andExpect(status().isForbidden());
    }
}
