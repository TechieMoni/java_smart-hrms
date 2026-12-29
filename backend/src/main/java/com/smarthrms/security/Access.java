package com.smarthrms.security;

import com.smarthrms.common.ApiException;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import com.smarthrms.user.Role;
import com.smarthrms.user.RoleRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class Access {
    private final AppUserRepository users;
    private final RoleRepository roles;
    private final DisplayIdService displayIds;

    public Access(AppUserRepository users, RoleRepository roles, DisplayIdService displayIds) {
        this.users = users;
        this.roles = roles;
        this.displayIds = displayIds;
    }

    public CurrentUser me() {
        return AuthContext.require();
    }

    public String companyId() {
        return AuthContext.companyId();
    }

    public void need(String permission) {
        if (!me().can(permission)) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
    }

    public void needAny(String... permissions) {
        CurrentUser user = me();
        for (String permission : permissions) {
            if (user.can(permission)) return;
        }
        throw ApiException.forbidden("Your role does not allow this.");
    }

    public void notSuperEmployee() {
        if (me().superAdmin()) {
            throw ApiException.badRequest("Super Admin is not an employee of this company.");
        }
    }

    public AppUser user(String id) {
        String scope = me().companyId();
        String resolved = displayIds.resolve("user", scope, id);
        return users.findById(resolved).or(() -> users.findById(id)).orElseThrow(() -> ApiException.notFound("That person was not found."));
    }

    public AppUser sameCompany(String id) {
        AppUser user = user(id);
        if (user.getCompanyId() == null || !user.getCompanyId().equals(companyId())) {
            throw ApiException.forbidden("That person is not in this company.");
        }
        return user;
    }

    public Role role(String id) {
        return roles.findById(id).orElseThrow(() -> ApiException.notFound("That role was not found."));
    }

    public boolean covers(Set<String> needed) {
        return me().covers(needed);
    }

    public List<AppUser> companyUsers() {
        return users.findByCompanyId(companyId());
    }

    public List<AppUser> scope() {
        CurrentUser me = me();
        return companyUsers().stream()
                .filter(u -> !u.getId().equals(me.userId()))
                .filter(u -> me.can("employees.all") || me.userId().equals(u.getManagerId()))
                .toList();
    }

    public boolean inScope(String userId) {
        if (me().userId().equals(userId)) return true;
        return scope().stream().anyMatch(u -> u.getId().equals(userId));
    }

    public void requireScope(String userId) {
        if (!inScope(userId) && !me().can("employees.all")) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        if (!me().can("employees.all") && !me().userId().equals(userId)
                && scope().stream().noneMatch(u -> u.getId().equals(userId))) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
    }
}
