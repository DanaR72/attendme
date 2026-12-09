package com.attendme.service;

import com.attendme.config.AuthUser;
import com.attendme.dto.*;
import com.attendme.entity.*;
import com.attendme.exception.BusinessException;
import com.attendme.exception.NotFoundException;
import com.attendme.repository.AttendanceLogRepository;
import com.attendme.repository.EnrollmentRepository;
import com.attendme.repository.SectionRepository;
import com.attendme.repository.SessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SessionService {

    public static final int DEFAULT_LATE_AFTER_MIN = 10;

    private final SectionRepository sectionRepo;
    private final SessionRepository sessionRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final AttendanceLogRepository logRepo;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public SessionService(SectionRepository sectionRepo, SessionRepository sessionRepo,
                          EnrollmentRepository enrollmentRepo, AttendanceLogRepository logRepo, Clock clock) {
        this.sectionRepo = sectionRepo;
        this.sessionRepo = sessionRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.logRepo = logRepo;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<InstructorSectionResponse> mySections(Long instructorId) {
        return sectionRepo.findByInstructor_IdOrderByIdAsc(instructorId).stream()
                .map(sec -> new InstructorSectionResponse(sec.getId(), sec.getCourse().getCode(),
                        sec.getCourse().getTitle(), sec.getSectionNo(), sec.getTerm(),
                        enrollmentRepo.countBySection_Id(sec.getId()),
                        sessionRepo.countBySection_IdAndStatus(sec.getId(), SessionStatus.CLOSED),
                        sessionRepo.findFirstBySection_IdAndStatus(sec.getId(), SessionStatus.OPEN)
                                .map(Session::getId).orElse(null)))
                .toList();
    }

    @Transactional
    public SessionResponse open(AuthUser me, Long sectionId, Integer lateAfterMin) {
        Section section = sectionRepo.findById(sectionId)
                .orElseThrow(() -> new NotFoundException("SECTION_NOT_FOUND", "الشعبة غير موجودة."));
        if (!section.getInstructor().getId().equals(me.id())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "NOT_YOUR_SECTION",
                    "يمكنك فتح جلسات للشعب التي تدرسها فقط.");
        }
        if (sessionRepo.existsBySection_IdAndStatus(sectionId, SessionStatus.OPEN)) {
            throw new BusinessException(HttpStatus.CONFLICT, "SESSION_ALREADY_OPEN",
                    "توجد جلسة مفتوحة بالفعل لهذه الشعبة. أغلقها أولاً.");
        }
        int late = lateAfterMin == null ? DEFAULT_LATE_AFTER_MIN : lateAfterMin;
        Session session = new Session(null, section, LocalDateTime.now(clock).withNano(0), late, newCode());
        return SessionResponse.from(sessionRepo.save(session));
    }

    @Transactional
    public SessionAttendanceResponse close(AuthUser me, Long sessionId) {
        Session session = find(sessionId);
        checkOwner(me, session);
        if (session.getStatus() == SessionStatus.CLOSED) {
            throw new BusinessException(HttpStatus.CONFLICT, "SESSION_CLOSED", "جلسة الحضور هذه مغلقة بالفعل.");
        }
        session.setStatus(SessionStatus.CLOSED);
        session.setClosedAt(LocalDateTime.now(clock).withNano(0));

        Set<Long> checkedIn = logRepo.findBySession_Id(sessionId).stream()
                .map(l -> l.getStudent().getId()).collect(Collectors.toSet());
        List<AttendanceLog> absents = enrollmentRepo
                .findBySection_IdOrderByStudent_FullNameAsc(session.getSection().getId()).stream()
                .filter(e -> !checkedIn.contains(e.getStudent().getId()))
                .map(e -> new AttendanceLog(session, e.getStudent(), AttendanceStatus.ABSENT, null))
                .toList();
        logRepo.saveAll(absents);
        sessionRepo.save(session);
        return buildAttendance(session);
    }

    @Transactional(readOnly = true)
    public SessionAttendanceResponse attendance(AuthUser me, Long sessionId) {
        Session session = find(sessionId);
        if (!me.isAdmin()) {
            checkOwner(me, session);
        }
        return buildAttendance(session);
    }

    private SessionAttendanceResponse buildAttendance(Session session) {
        Map<Long, AttendanceLog> logs = logRepo.findBySession_Id(session.getId()).stream()
                .collect(Collectors.toMap(l -> l.getStudent().getId(), Function.identity(), (a, b) -> a));
        List<AttendanceRow> rows = new ArrayList<>();
        for (Enrollment e : enrollmentRepo.findBySection_IdOrderByStudent_FullNameAsc(session.getSection().getId())) {
            User st = e.getStudent();
            AttendanceLog log = logs.get(st.getId());
            rows.add(new AttendanceRow(st.getId(), st.getUniversityId(), st.getFullName(),
                    log == null ? null : log.getStatus(), log == null ? null : log.getCheckedInAt()));
        }
        long present = count(rows, AttendanceStatus.PRESENT);
        long late = count(rows, AttendanceStatus.LATE);
        long absent = count(rows, AttendanceStatus.ABSENT);
        return new SessionAttendanceResponse(SessionResponse.from(session), rows.size(), present, late, absent, rows);
    }

    private static long count(List<AttendanceRow> rows, AttendanceStatus status) {
        return rows.stream().filter(r -> r.status() == status).count();
    }

    private Session find(Long sessionId) {
        return sessionRepo.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("SESSION_NOT_FOUND", "جلسة الحضور غير موجودة."));
    }

    private void checkOwner(AuthUser me, Session session) {
        if (!session.getSection().getInstructor().getId().equals(me.id())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "NOT_YOUR_SECTION",
                    "هذه الجلسة تابعة لشعبة لا تقوم بتدريسها.");
        }
    }

    private String newCode() {
        return String.format("%06d", random.nextInt(1_000_000));
    }
}
