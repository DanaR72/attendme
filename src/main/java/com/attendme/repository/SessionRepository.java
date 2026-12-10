package com.attendme.repository;

import com.attendme.entity.Session;
import com.attendme.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {

    boolean existsBySection_IdAndStatus(Long sectionId, SessionStatus status);

    Optional<Session> findFirstBySection_IdAndStatus(Long sectionId, SessionStatus status);

    long countBySection_IdAndStatus(Long sectionId, SessionStatus status);

    List<Session> findByStatusAndSection_IdInOrderByOpenedAtDesc(SessionStatus status, Collection<Long> sectionIds);

    long countByOpenedAtAfter(LocalDateTime time);
}
