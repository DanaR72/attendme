package com.attendme.validation;

import com.attendme.integration.IntegrationTestBase;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InputValidationTest extends IntegrationTestBase {

    @ParameterizedTest(name = "الرمز \"{0}\"")
    @ValueSource(strings = {"12ab56", "12345", ""})
    @DisplayName("VT-01 رفض رموز الجلسة ذات الصيغة الخاطئة بالرمز VALIDATION_FAILED")
    void badlyFormattedCode(String code) throws Exception {
        long sessionId = openSession(login(SARAH, TEACH_PW), SECTION_1).get("sessionId").asLong();
        mvc.perform(post("/api/sessions/" + sessionId + "/check-in")
                        .header("Authorization", bearer(login(STUDENT1, STUD_PW)))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("code", code))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fields.code").exists());
    }

    @Test
    @DisplayName("VT-02 رفض الرمز الصحيح صياغةً والخاطئ قيمةً بالرمز INVALID_CODE")
    void wrongCode() throws Exception {
        JsonNode session = openSession(login(SARAH, TEACH_PW), SECTION_1);
        String wrong = "000000".equals(session.get("sessionCode").asText()) ? "111111" : "000000";
        mvc.perform(post("/api/sessions/" + session.get("sessionId").asLong() + "/check-in")
                        .header("Authorization", bearer(login(STUDENT1, STUD_PW)))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("code", wrong))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_CODE"));
    }

    @Test
    @DisplayName("VT-03 رفض البريد الإلكتروني غير الصالح عند تسجيل الدخول")
    void malformedEmail() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "sara@", "password", "Teach@1234"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fields.email").exists());
    }

    @Test
    @DisplayName("VT-04 كلمة المرور الخاطئة تعيد 401 مع رسالة موحدة")
    void wrongPassword() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", SARAH, "password", "WrongPass99"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("البريد الإلكتروني أو كلمة المرور غير صحيحة"));
    }

    @ParameterizedTest(name = "وقت التأخير = {0}")
    @ValueSource(ints = {0, 90})
    @DisplayName("VT-05 رفض وقت التأخير خارج النطاق 1–60 دقيقة")
    void lateAfterMinOutOfRange(int minutes) throws Exception {
        mvc.perform(post("/api/sections/" + SECTION_1 + "/sessions")
                        .header("Authorization", bearer(login(SARAH, TEACH_PW)))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("lateAfterMin", minutes))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.lateAfterMin").exists());
    }

    @Test
    @DisplayName("VT-06 رفض المعرف غير الرقمي في مسار الرابط")
    void nonNumericPathId() throws Exception {
        mvc.perform(get("/api/sessions/abc/attendance").header("Authorization", bearer(login(SARAH, TEACH_PW))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_PARAMETER"));
    }

    @Test
    @DisplayName("VT-07 تخزين وإرجاع الاسم المحتوي على وسم برمجي كنص عادي")
    void scriptInNameIsPlainText() throws Exception {
        String name = "<script>alert('x')</script>";
        mvc.perform(post("/api/admin/users")
                        .header("Authorization", bearer(login(ADMIN, ADMIN_PW)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("universityId", "446199999", "fullName", name,
                                "email", "xss.test@attendme.local", "password", "Stud@1234", "role", "STUDENT"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value(name))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("VT-08 تسجيل الطالب نفسه مرتين في نفس الشعبة يعيد 409")
    void duplicateEnrollment() throws Exception {
        mvc.perform(post("/api/admin/enrollments")
                        .header("Authorization", bearer(login(ADMIN, ADMIN_PW)))
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("studentId", 4, "sectionId", 1))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ALREADY_ENROLLED"));
    }
}
