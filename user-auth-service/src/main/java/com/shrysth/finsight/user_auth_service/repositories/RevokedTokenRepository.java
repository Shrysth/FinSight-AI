package com.shrysth.finsight.user_auth_service.repositories;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shrysth.finsight.user_auth_service.entities.RevokedToken;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, String> {

    boolean existsByJti(String jti);

    // Optional cleanup helper for expired tokens
    void deleteByExpiresAtBefore(Instant now);
}