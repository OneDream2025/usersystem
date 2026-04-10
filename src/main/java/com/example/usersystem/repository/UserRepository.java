package com.example.usersystem.repository;

import com.example.usersystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.failedAttempts = :failedAttempts WHERE u.id = :id")
    void updateFailedAttempts(@Param("id") Long id, @Param("failedAttempts") int failedAttempts);

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.accountNonLocked = false, u.lockTime = CURRENT_TIMESTAMP WHERE u.id = :id")
    void lockAccount(@Param("id") Long id);

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.accountNonLocked = true, u.failedAttempts = 0, u.lockTime = null WHERE u.id = :id")
    void unlockAccount(@Param("id") Long id);
}
