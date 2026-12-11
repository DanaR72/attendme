package com.attendme.unit;

import com.attendme.dto.CheckInResponse;
import com.attendme.entity.*;
import com.attendme.exception.BusinessException;
import com.attendme.repository.AttendanceLogRepository;
import com.attendme.repository.EnrollmentRepository;
import com.attendme.repository.SessionRepository;
import com.attendme.repository.UserRepository;
import com.attendme.service.CheckInService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckInServiceTest {

    private static final long SESSION_ID = 58L;
    private static final long STUDENT_ID = 7L;
    private static final String CODE = "493027";

    @Mock SessionRepository sessionRepo;
    @Mock EnrollmentRepository enrollmentRepo;
    @Mock AttendanceLogRepository logRepo;
    @Mock UserRepository userRepo;

    private Session session;

    @BeforeEach
    void setUp() {
        Section section = TestData.section(1L, TestData.instructor(2L));
        session = TestData.openSession(SESSION_ID, section, CODE);
    }

    private CheckInService serviceAt(int minutes, int seconds) {
        return new CheckInService(sessionRepo, enrollmentRepo, logRepo, userRepo, TestData.clockAt(minutes, seconds));
    }

    private void givenValidCheckIn() {
        when(sessionRepo.findById(SESSION_ID)).thenReturn(Optional.of(session));
        when(enrollmentRepo.existsByStudent_IdAndSection_Id(STUDENT_ID, 1L)).thenReturn(true);
        when(logRepo.existsBySession_IdAndStudent_Id(SESSION_ID, STUDENT_ID)).thenReturn(false);
        when(userRepo.getReferenceById(STUDENT_ID)).thenReturn(TestData.student(STUDENT_ID));
    }

    private AttendanceStatus savedStatus() {
        ArgumentCaptor<AttendanceLog> captor = ArgumentCaptor.forClass(AttendanceLog.class);
        verify(logRepo).save(captor.capture());
        return captor.getValue().getStatus();
    }

    @Test
    @DisplayName("UT-01 تسجيل الحضور بعد 3 دقائق من الفتح (حد التأخير 10) يُحسب حاضر")
    void checkInBeforeThreshold_isPresent() {
        givenValidCheckIn();
        CheckInResponse r = serviceAt(3, 0).checkIn(STUDENT_ID, SESSION_ID, CODE);
        assertEquals(AttendanceStatus.PRESENT, r.status());
        assertEquals(AttendanceStatus.PRESENT, savedStatus());
    }

    @Test
    @DisplayName("UT-02 تسجيل الحضور بعد 12 دقيقة من الفتح يُحسب متأخر")
    void checkInAfterThreshold_isLate() {
        givenValidCheckIn();
        CheckInResponse r = serviceAt(12, 0).checkIn(STUDENT_ID, SESSION_ID, CODE);
        assertEquals(AttendanceStatus.LATE, r.status());
        assertEquals(AttendanceStatus.LATE, savedStatus());
    }

    @Test
    @DisplayName("UT-03 تسجيل الحضور عند حد التأخير تماماً (10:00) يُحسب حاضر")
    void checkInExactlyAtThreshold_isPresent() {
        givenValidCheckIn();
        CheckInResponse r = serviceAt(10, 0).checkIn(STUDENT_ID, SESSION_ID, CODE);
        assertEquals(AttendanceStatus.PRESENT, r.status());
    }

    @Test
    @DisplayName("UT-04 رفض تسجيل الحضور في جلسة مغلقة بالرمز SESSION_CLOSED")
    void checkInClosedSession_isRejected() {
        session.setStatus(SessionStatus.CLOSED);
        when(sessionRepo.findById(SESSION_ID)).thenReturn(Optional.of(session));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> serviceAt(3, 0).checkIn(STUDENT_ID, SESSION_ID, CODE));
        assertEquals("SESSION_CLOSED", ex.getCode());
        verify(logRepo, never()).save(any());
    }

    @Test
    @DisplayName("UT-05 رفض تسجيل الحضور المكرر لنفس الطالب بالرمز ALREADY_CHECKED_IN")
    void secondCheckIn_isRejected() {
        when(sessionRepo.findById(SESSION_ID)).thenReturn(Optional.of(session));
        when(enrollmentRepo.existsByStudent_IdAndSection_Id(STUDENT_ID, 1L)).thenReturn(true);
        when(logRepo.existsBySession_IdAndStudent_Id(SESSION_ID, STUDENT_ID)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> serviceAt(3, 0).checkIn(STUDENT_ID, SESSION_ID, CODE));
        assertEquals("ALREADY_CHECKED_IN", ex.getCode());
        verify(logRepo, never()).save(any());
    }
}
