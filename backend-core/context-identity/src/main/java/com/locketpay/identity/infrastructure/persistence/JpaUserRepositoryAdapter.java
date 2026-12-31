package com.locketpay.identity.infrastructure.persistence;

import com.locketpay.identity.application.port.out.UserRepositoryPort;
import com.locketpay.identity.domain.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaUserRepositoryAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repo;

    public JpaUserRepositoryAdapter(SpringDataUserRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repo.findById(id).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findByIdForUpdate(UUID id) {
        return repo.findByIdForUpdate(id).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findActiveByEmail(String normalizedEmail) {
        return repo.findActiveByEmail(normalizedEmail).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findActiveByEmailForUpdate(String normalizedEmail) {
        return repo.findActiveByEmailForUpdate(normalizedEmail).map(UserJpaEntity::toDomain);
    }

    @Override
    public Optional<User> findActiveByGoogleSub(String googleSub) {
        return repo.findActiveByGoogleSub(googleSub).map(UserJpaEntity::toDomain);
    }

    @Override
    public boolean existsActiveByEmail(String normalizedEmail) {
        return repo.existsActiveByEmail(normalizedEmail);
    }

    @Override
    public User save(User user) {
        return repo.save(UserJpaEntity.fromDomain(user)).toDomain();
    }
}
