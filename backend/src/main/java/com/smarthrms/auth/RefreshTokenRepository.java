package com.smarthrms.auth;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    java.util.Optional<RefreshToken> findByTokenHashAndRevokedFalse(String tokenHash); java.util.List<RefreshToken> findByUserIdAndRevokedFalse(String userId);
}
