package com.attendme.unit;

import com.attendme.dto.StudentCourseAttendance;
import com.attendme.entity.*;
import com.attendme.repository.*;
import com.attendme.service.ReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    private static final long STUDENT_ID = 7L;

    @Mock EnrollmentRepository enrollmentRepo;
    @Mock SessionRepository sessionRepo;
    @Mock AttendanceLogRepository logRepo;
    @Mock SectionRepository sectionRepo;
    @Mock UserRepository userRepo;
    @Mock CourseRepository courseRepo;

    private ReportService service() {
        return new ReportService(enrollmentRepo, sessionRepo, logRepo, sectionRepo, userRepo, courseRepo,
                TestData.clockAt(0, 0));
    }

    @Test
    @DisplayName("UT-08 أربع حالات غياب من أصل 20 جلسة مغلقة بحد غياب 25% تعطي 20% وتنبيهاً")
    void absencePercentageAndWarning() {
        User student = TestData.student(STUDENT_ID);
        Section section = TestData.section(1L, TestData.instructor(2L));
        List<AttendanceLog> logs = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Session s = TestData.openSession(100L + i, section, "000000");
            s.setStatus(SessionStatus.CLOSED);
            logs.add(new AttendanceLog(s, student, i < 4 ? AttendanceStatus.ABSENT : AttendanceStatus.PRESENT, null));
        }
        when(enrollmentRepo.findByStudent_IdOrderBySection_IdAsc(STUDENT_ID))
                .thenReturn(List.of(new Enrollment(1L, student, section)));
        when(sessionRepo.countBySection_IdAndStatus(1L, SessionStatus.CLOSED)).thenReturn(20L);
        when(logRepo.findByStudent_IdAndSession_Section_IdOrderBySession_OpenedAtDesc(STUDENT_ID, 1L)).thenReturn(logs);

        StudentCourseAttendance course = service().studentAttendance(STUDENT_ID).get(0);

        assertEquals(20.0, course.absencePct());
        assertEquals(4, course.absent());
        assertEquals(16, course.present());
        assertTrue(course.warning());
    }

    @Test
    @DisplayName("UT-09 الشعبة التي لا تحتوي على جلسات مغلقة تعطي 0% دون خطأ القسمة على صفر")
    void noClosedSessions_givesZero() {
        User student = TestData.student(STUDENT_ID);
        Section section = TestData.section(1L, TestData.instructor(2L));
        when(enrollmentRepo.findByStudent_IdOrderBySection_IdAsc(STUDENT_ID))
                .thenReturn(List.of(new Enrollment(1L, student, section)));
        when(sessionRepo.countBySection_IdAndStatus(1L, SessionStatus.CLOSED)).thenReturn(0L);
        when(logRepo.findByStudent_IdAndSession_Section_IdOrderBySession_OpenedAtDesc(STUDENT_ID, 1L)).thenReturn(List.of());

        StudentCourseAttendance course = assertDoesNotThrow(() -> service().studentAttendance(STUDENT_ID).get(0));

        assertEquals(0.0, course.absencePct());
        assertFalse(course.warning());
        assertEquals(0.0, service().absencePercentage(0, 0));
    }
}
