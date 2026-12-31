package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.domain.model.AuthTokenType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataAuthTokenRepository extends JpaRepository<AuthTokenJpaEntity, UUID> {

    @Query("SELECT t FROM AuthTokenJpaEntity t WHERE t.tokenHash = :tokenHash AND t.tokenType = :tokenType")
    Optional<AuthTokenJpaEntity> findByTokenHash(@Param("tokenHash") String tokenHash, @Param("tokenType") AuthTokenType tokenType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM AuthTokenJpaEntity t WHERE t.tokenHash = :tokenHash AND t.tokenType = :tokenType")
    Optional<AuthTokenJpaEntity> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash, @Param("tokenType") AuthTokenType tokenType);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE AuthTokenJpaEntity t SET t.usedAt = :usedAt WHERE t.userId = :userId AND t.tokenType = :tokenType AND t.usedAt IS NULL")
    void invalidateUnusedTokens(@Param("userId") UUID userId, @Param("tokenType") AuthTokenType tokenType, @Param("usedAt") Instant usedAt);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE AuthTokenJpaEntity t SET t.usedAt = :usedAt WHERE t.userId = :userId AND t.usedAt IS NULL")
    void invalidateAllUnusedTokens(@Param("userId") UUID userId, @Param("usedAt") Instant usedAt);
}
