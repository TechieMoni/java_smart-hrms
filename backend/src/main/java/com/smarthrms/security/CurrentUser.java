package com.smarthrms.security;

import java.util.Set;

public record CurrentUser(
        String userId,
        String companyId,
        String roleId,
        String roleName,
        String name,
        String email,
        boolean superAdmin,
        Set<String> permissions
) {
    public boolean can(String permission) {
        return superAdmin || permissions.contains(permission)
                || "dashboard".equals(permission)
                || "profile".equals(permission)
                || "notifications".equals(permission);
    }

    public boolean covers(Set<String> needed) {
        return needed.stream().allMatch(this::can);
    }
}
