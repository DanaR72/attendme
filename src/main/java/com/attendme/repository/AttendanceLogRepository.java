package com.attendme.repository;

import com.attendme.entity.AttendanceLog;
import com.attendme.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, Long> {

    boolean existsBySession_IdAndStudent_Id(Long sessionId, Long studentId);

    Optional<AttendanceLog> findBySession_IdAndStudent_Id(Long sessionId, Long studentId);

    List<AttendanceLog> findBySession_Id(Long sessionId);

    List<AttendanceLog> findByStudent_IdAndSession_Section_IdOrderBySession_OpenedAtDesc(Long studentId, Long sectionId);

    List<AttendanceLog> findBySession_Section_IdAndSession_Status(Long sectionId, SessionStatus status);
}
