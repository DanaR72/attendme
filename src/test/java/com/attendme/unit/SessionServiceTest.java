package com.attendme.unit;

import com.attendme.config.AuthUser;
import com.attendme.dto.SessionAttendanceResponse;
import com.attendme.entity.*;
import com.attendme.exception.BusinessException;
import com.attendme.repository.AttendanceLogRepository;
import com.attendme.repository.EnrollmentRepository;
import com.attendme.repository.SectionRepository;
import com.attendme.repository.SessionRepository;
import com.attendme.service.SessionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock SectionRepository sectionRepo;
    @Mock SessionRepository sessionRepo;
    @Mock EnrollmentRepository enrollmentRepo;
    @Mock AttendanceLogRepository logRepo;

    @Captor ArgumentCaptor<List<AttendanceLog>> logsCaptor;

    private SessionService service() {
        return new SessionService(sectionRepo, sessionRepo, enrollmentRepo, logRepo, TestData.clockAt(30, 0));
    }

    @Test
    @DisplayName("UT-06 لا يمكن لمحاضر فتح جلسة لشعبة لا يقوم بتدريسها")
    void openSessionForOtherSection_isForbidden() {
        Section section = TestData.section(1L, TestData.instructor(2L));
        when(sectionRepo.findById(1L)).thenReturn(Optional.of(section));
        AuthUser otherInstructor = new AuthUser(3L, "د. محاضر آخر", Role.INSTRUCTOR);

        BusinessException ex = assertThrows(BusinessException.class, () -> service().open(otherInstructor, 1L, 10));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(sessionRepo, never()).save(any());
    }

    @Test
    @DisplayName("UT-07 إغلاق جلسة سجل فيها 3 من أصل 5 طلاب ينشئ سجلَّي غياب")
    void closeSession_marksMissingStudentsAbsent() {
        User instructor = TestData.instructor(2L);
        Section section = TestData.section(1L, instructor);
        Session session = TestData.openSession(58L, section, "493027");
        List<User> students = LongStream.rangeClosed(10, 14).mapToObj(TestData::student).toList();
        List<Enrollment> enrollments = students.stream().map(s -> new Enrollment(null, s, section)).toList();
        List<AttendanceLog> existing = students.subList(0, 3).stream()
                .map(s -> new AttendanceLog(session, s, AttendanceStatus.PRESENT, TestData.OPENED_AT.plusMinutes(2)))
                .toList();

        when(sessionRepo.findById(58L)).thenReturn(Optional.of(session));
        when(logRepo.findBySession_Id(58L)).thenReturn(existing);
        when(enrollmentRepo.findBySection_IdOrderByStudent_FullNameAsc(1L)).thenReturn(enrollments);

        SessionAttendanceResponse result = service().close(new AuthUser(2L, "د. محاضر", Role.INSTRUCTOR), 58L);

        verify(logRepo).saveAll(logsCaptor.capture());
        List<AttendanceLog> absents = logsCaptor.getValue();
        assertEquals(2, absents.size());
        assertTrue(absents.stream().allMatch(l -> l.getStatus() == AttendanceStatus.ABSENT));
        assertEquals(List.of(13L, 14L), absents.stream().map(l -> l.getStudent().getId()).toList());
        assertEquals(SessionStatus.CLOSED, session.getStatus());
        assertNotNull(session.getClosedAt());
        assertEquals(5, result.enrolled());
    }
}
