package com.attendme.service;

import com.attendme.config.AuthUser;
import com.attendme.dto.AdminSummary;
import com.attendme.dto.SectionReport;
import com.attendme.dto.StudentCourseAttendance;
import com.attendme.entity.*;
import com.attendme.exception.BusinessException;
import com.attendme.exception.NotFoundException;
import com.attendme.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    public static final double WARNING_RATIO = 0.8;

    private final EnrollmentRepository enrollmentRepo;
    private final SessionRepository sessionRepo;
    private final AttendanceLogRepository logRepo;
    private final SectionRepository sectionRepo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final Clock clock;

    public ReportService(EnrollmentRepository enrollmentRepo, SessionRepository sessionRepo,
                         AttendanceLogRepository logRepo, SectionRepository sectionRepo,
                         UserRepository userRepo, CourseRepository courseRepo, Clock clock) {
        this.enrollmentRepo = enrollmentRepo;
        this.sessionRepo = sessionRepo;
        this.logRepo = logRepo;
        this.sectionRepo = sectionRepo;
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.clock = clock;
    }

    public double absencePercentage(long absent, long closedSessions) {
        if (closedSessions <= 0) {
            return 0.0;
        }
        return round1(absent * 100.0 / closedSessions);
    }

    public boolean isWarning(double absencePct, int absenceLimitPct, long closedSessions) {
        return closedSessions > 0 && absencePct >= absenceLimitPct * WARNING_RATIO;
    }

    @Transactional(readOnly = true)
    public List<StudentCourseAttendance> studentAttendance(Long studentId) {
        List<StudentCourseAttendance> result = new ArrayList<>();
        for (Enrollment e : enrollmentRepo.findByStudent_IdOrderBySection_IdAsc(studentId)) {
            Section sec = e.getSection();
            long closed = sessionRepo.countBySection_IdAndStatus(sec.getId(), SessionStatus.CLOSED);
            List<AttendanceLog> logs = logRepo
                    .findByStudent_IdAndSession_Section_IdOrderBySession_OpenedAtDesc(studentId, sec.getId());
            long present = countStatus(logs, AttendanceStatus.PRESENT);
            long late = countStatus(logs, AttendanceStatus.LATE);
            long absent = countStatus(logs, AttendanceStatus.ABSENT);
            double pct = absencePercentage(absent, closed);
            int limit = sec.getCourse().getAbsenceLimitPct();
            List<StudentCourseAttendance.SessionRecord> history = logs.stream()
                    .map(l -> new StudentCourseAttendance.SessionRecord(l.getSession().getId(),
                            l.getSession().getOpenedAt(), l.getStatus().name()))
                    .toList();
            result.add(new StudentCourseAttendance(sec.getId(), sec.getCourse().getCode(), sec.getCourse().getTitle(),
                    sec.getSectionNo(), sec.getInstructor().getFullName(), limit, closed, present, late, absent,
                    pct, isWarning(pct, limit, closed), history));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<SectionReport> sectionReports(AuthUser me, String term) {
        List<Section> sections = me.isAdmin()
                ? sectionRepo.findAllByOrderByIdAsc()
                : sectionRepo.findByInstructor_IdOrderByIdAsc(me.id());
        return sections.stream()
                .filter(s -> term == null || term.isBlank() || s.getTerm().equalsIgnoreCase(term.trim()))
                .map(this::buildReport)
                .toList();
    }

    @Transactional(readOnly = true)
    public String exportCsv(AuthUser me, Long sectionId) {
        Section sec = sectionRepo.findById(sectionId)
                .orElseThrow(() -> new NotFoundException("SECTION_NOT_FOUND", "الشعبة غير موجودة."));
        if (!me.isAdmin() && !sec.getInstructor().getId().equals(me.id())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "NOT_YOUR_SECTION",
                    "يمكنك تصدير تقارير الشعب التي تدرسها فقط.");
        }
        long closed = sessionRepo.countBySection_IdAndStatus(sectionId, SessionStatus.CLOSED);
        Map<Long, List<AttendanceLog>> byStudent = closedLogsByStudent(sectionId);

        StringBuilder csv = new StringBuilder("الرقم الجامعي,الاسم الكامل,حاضر,متأخر,غائب,نسبة الغياب\n");
        for (Enrollment e : enrollmentRepo.findBySection_IdOrderByStudent_FullNameAsc(sectionId)) {
            List<AttendanceLog> logs = byStudent.getOrDefault(e.getStudent().getId(), List.of());
            long absent = countStatus(logs, AttendanceStatus.ABSENT);
            csv.append(csvCell(e.getStudent().getUniversityId())).append(',')
               .append(csvCell(e.getStudent().getFullName())).append(',')
               .append(countStatus(logs, AttendanceStatus.PRESENT)).append(',')
               .append(countStatus(logs, AttendanceStatus.LATE)).append(',')
               .append(absent).append(',')
               .append(absencePercentage(absent, closed)).append('\n');
        }
        return csv.toString();
    }

    @Transactional(readOnly = true)
    public AdminSummary adminSummary() {
        return new AdminSummary(userRepo.countByRole(Role.STUDENT), userRepo.countByRole(Role.INSTRUCTOR),
                courseRepo.count(), sectionRepo.count(),
                sessionRepo.countByOpenedAtAfter(LocalDateTime.now(clock).minusDays(7)));
    }

    private SectionReport buildReport(Section sec) {
        long closed = sessionRepo.countBySection_IdAndStatus(sec.getId(), SessionStatus.CLOSED);
        Map<Long, List<AttendanceLog>> byStudent = closedLogsByStudent(sec.getId());
        List<Enrollment> enrolled = enrollmentRepo.findBySection_IdOrderByStudent_FullNameAsc(sec.getId());
        int limit = sec.getCourse().getAbsenceLimitPct();

        long present = 0, late = 0, absent = 0;
        List<SectionReport.StudentSummary> atRisk = new ArrayList<>();
        for (Enrollment e : enrolled) {
            List<AttendanceLog> logs = byStudent.getOrDefault(e.getStudent().getId(), List.of());
            long p = countStatus(logs, AttendanceStatus.PRESENT);
            long l = countStatus(logs, AttendanceStatus.LATE);
            long a = countStatus(logs, AttendanceStatus.ABSENT);
            present += p;
            late += l;
            absent += a;
            double pct = absencePercentage(a, closed);
            if (isWarning(pct, limit, closed)) {
                atRisk.add(new SectionReport.StudentSummary(e.getStudent().getId(), e.getStudent().getUniversityId(),
                        e.getStudent().getFullName(), p, l, a, pct));
            }
        }
        long total = present + late + absent;
        double rate = total == 0 ? 0.0 : round1((present + late) * 100.0 / total);
        return new SectionReport(sec.getId(), sec.getCourse().getCode(), sec.getCourse().getTitle(),
                sec.getSectionNo(), sec.getTerm(), sec.getInstructor().getFullName(), limit, enrolled.size(),
                closed, present, late, absent, rate, atRisk);
    }

    private Map<Long, List<AttendanceLog>> closedLogsByStudent(Long sectionId) {
        return logRepo.findBySession_Section_IdAndSession_Status(sectionId, SessionStatus.CLOSED).stream()
                .collect(Collectors.groupingBy(l -> l.getStudent().getId()));
    }

    private static long countStatus(List<AttendanceLog> logs, AttendanceStatus status) {
        return logs.stream().filter(l -> l.getStatus() == status).count();
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private static String csvCell(String value) {
        String v = value == null ? "" : value;
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
