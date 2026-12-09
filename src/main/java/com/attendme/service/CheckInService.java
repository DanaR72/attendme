package com.attendme.service;

import com.attendme.dto.CheckInResponse;
import com.attendme.dto.OpenSessionForStudent;
import com.attendme.entity.*;
import com.attendme.exception.BusinessException;
import com.attendme.exception.NotFoundException;
import com.attendme.repository.AttendanceLogRepository;
import com.attendme.repository.EnrollmentRepository;
import com.attendme.repository.SessionRepository;
import com.attendme.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckInService {

    private final SessionRepository sessionRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final AttendanceLogRepository logRepo;
    private final UserRepository userRepo;
    private final Clock clock;

    public CheckInService(SessionRepository sessionRepo, EnrollmentRepository enrollmentRepo,
                          AttendanceLogRepository logRepo, UserRepository userRepo, Clock clock) {
        this.sessionRepo = sessionRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.logRepo = logRepo;
        this.userRepo = userRepo;
        this.clock = clock;
    }

    @Transactional
    public CheckInResponse checkIn(Long studentId, Long sessionId, String code) {
        Session session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("SESSION_NOT_FOUND", "جلسة الحضور غير موجودة."));
        if (session.getStatus() != SessionStatus.OPEN) {
            throw new BusinessException(HttpStatus.CONFLICT, "SESSION_CLOSED", "جلسة الحضور هذه مغلقة.");
        }
        if (!enrollmentRepo.existsByStudent_IdAndSection_Id(studentId, session.getSection().getId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "NOT_ENROLLED", "أنت غير مسجل في هذه الشعبة.");
        }
        if (code == null || !code.equals(session.getSessionCode())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_CODE", "رمز الجلسة غير صحيح.");
        }
        if (logRepo.existsBySession_IdAndStudent_Id(sessionId, studentId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "ALREADY_CHECKED_IN",
                    "لقد قمت بتسجيل حضورك في هذه الجلسة مسبقاً.");
        }

        LocalDateTime now = LocalDateTime.now(clock).withNano(0);
        AttendanceStatus status = now.isAfter(session.getOpenedAt().plusMinutes(session.getLateAfterMin()))
                ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;

        logRepo.save(new AttendanceLog(session, userRepo.getReferenceById(studentId), status, now));
        return new CheckInResponse(sessionId, status, now);
    }

    @Transactional(readOnly = true)
    public List<OpenSessionForStudent> openSessions(Long studentId) {
        List<Long> sectionIds = enrollmentRepo.findByStudent_IdOrderBySection_IdAsc(studentId).stream()
                .map(e -> e.getSection().getId()).toList();
        if (sectionIds.isEmpty()) {
            return List.of();
        }
        return sessionRepo.findByStatusAndSection_IdInOrderByOpenedAtDesc(SessionStatus.OPEN, sectionIds).stream()
                .map(s -> new OpenSessionForStudent(s.getId(), s.getSection().getCourse().getCode(),
                        s.getSection().getCourse().getTitle(), s.getSection().getSectionNo(),
                        s.getSection().getInstructor().getFullName(), s.getOpenedAt(), s.getLateAfterMin(),
                        logRepo.findBySession_IdAndStudent_Id(s.getId(), studentId)
                                .map(AttendanceLog::getStatus).orElse(null)))
                .toList();
    }
}
