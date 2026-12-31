package com.locketpay.identity.application.port.out;

import com.locketpay.identity.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    Optional<User> findById(UUID id);
    Optional<User> findByIdForUpdate(UUID id);
    Optional<User> findActiveByEmail(String normalizedEmail);
    Optional<User> findActiveByEmailForUpdate(String normalizedEmail);
    Optional<User> findActiveByGoogleSub(String googleSub);
    boolean existsActiveByEmail(String normalizedEmail);
    User save(User user);
}
