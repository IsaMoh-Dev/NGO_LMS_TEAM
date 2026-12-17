package com.ngodms.user.repository;

import com.ngodms.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data access for accounts. Email lookups back authentication (JWT filter and
 * login provider); role-filtered queries back the admin listing and dashboard
 * counts.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(String role);

    Page<User> findByRole(String role, Pageable pageable);

    long countByRole(String role);
}
