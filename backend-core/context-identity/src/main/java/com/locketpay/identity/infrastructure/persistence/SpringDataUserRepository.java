package com.locketpay.identity.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM UserJpaEntity u WHERE u.id = :id")
    Optional<UserJpaEntity> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT u FROM UserJpaEntity u WHERE LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL")
    Optional<UserJpaEntity> findActiveByEmail(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM UserJpaEntity u WHERE LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL")
    Optional<UserJpaEntity> findActiveByEmailForUpdate(@Param("email") String email);

    @Query("SELECT u FROM UserJpaEntity u WHERE u.googleSub = :googleSub AND u.deletedAt IS NULL")
    Optional<UserJpaEntity> findActiveByGoogleSub(@Param("googleSub") String googleSub);

    @Query("SELECT COUNT(u) > 0 FROM UserJpaEntity u WHERE LOWER(u.email) = LOWER(:email) AND u.deletedAt IS NULL")
    boolean existsActiveByEmail(@Param("email") String email);
}
