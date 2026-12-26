package com.smarthrms.auth;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, String> {
    java.util.Optional<PasswordResetToken> findByTokenHashAndUsedFalse(String tokenHash);
}
