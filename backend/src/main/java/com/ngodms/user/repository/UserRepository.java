package com.ngodms.user.repository;

import com.ngodms.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * USER repository (account data access).
 *
 * Study note: findByEmail is THE hot method — every login and every JWT
 * request filters a user by email, so the users_email column has a unique
 * index (see User model). countByRole/findByRole back the dashboard and
 * the admin listing filters.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Any admin listing request is normally filtered to students only,
    // so this method serves that default page.
    List<User> findByRole(String role);

    Page<User> findByRole(String role, Pageable pageable);

    long countByRole(String role);
}
