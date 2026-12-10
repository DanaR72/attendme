package com.attendme.repository;

import com.attendme.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndSection_Id(Long studentId, Long sectionId);

    List<Enrollment> findBySection_IdOrderByStudent_FullNameAsc(Long sectionId);

    List<Enrollment> findByStudent_IdOrderBySection_IdAsc(Long studentId);

    List<Enrollment> findAllByOrderByIdAsc();

    long countBySection_Id(Long sectionId);
}
