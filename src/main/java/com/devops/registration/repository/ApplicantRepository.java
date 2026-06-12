package com.devops.registration.repository;

import com.devops.registration.entity.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository.
 * All basic CRUD operations are auto-generated — no SQL needed.
 */
@Repository
public interface ApplicantRepository extends JpaRepository<Applicant, Long> {

    /** Used to check for duplicate emails before saving. */
    Optional<Applicant> findByEmail(String email);

    boolean existsByEmail(String email);
}
