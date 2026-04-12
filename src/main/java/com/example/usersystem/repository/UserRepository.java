package com.example.usersystem.repository;

import com.example.usersystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Modifying
    @Query("UPDATE User u SET u.failedAttempts = :failedAttempts WHERE u.id = :id")
    void updateFailedAttempts(@Param("failedAttempts") Integer failedAttempts, @Param("id") Long id);

    @Modifying
    @Query("UPDATE User u SET u.lockTime = :lockTime WHERE u.id = :id")
    void updateLockTime(@Param("lockTime") LocalDateTime lockTime, @Param("id") Long id);

    @Modifying
    @Query("UPDATE User u SET u.password = :password WHERE u.id = :id")
    void updatePassword(@Param("password") String password, @Param("id") Long id);
}
