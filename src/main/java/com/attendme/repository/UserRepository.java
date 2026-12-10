package com.attendme.repository;

import com.attendme.entity.Role;
import com.attendme.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUniversityId(String universityId);

    List<User> findAllByOrderByIdAsc();

    long countByRole(Role role);
}
