package com.smarthrms.security;

import com.smarthrms.common.ApiException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthContext {
    private AuthContext() {}

    public static CurrentUser require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CurrentUser user)) {
            throw ApiException.unauthorized("Please sign in again.");
        }
        return user;
    }

    public static String companyId() {
        CurrentUser user = require();
        if (user.companyId() == null || user.companyId().isBlank()) {
            throw ApiException.badRequest("Select a company first.");
        }
        return user.companyId();
    }
}
