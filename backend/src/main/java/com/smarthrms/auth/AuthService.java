package com.smarthrms.auth;

import com.smarthrms.common.ApiException;
import com.smarthrms.common.Hashes;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.company.Company;
import com.smarthrms.company.CompanyRepository;
import com.smarthrms.security.CurrentUser;
import com.smarthrms.security.JwtService;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import com.smarthrms.user.Role;
import com.smarthrms.user.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final AppUserRepository users;
    private final RoleRepository roles;
    private final CompanyRepository companies;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final DisplayIdService displayIds;
    private final long refreshDays;
    private final long accessMinutes;

    public AuthService(AppUserRepository users, RoleRepository roles, CompanyRepository companies,
                       RefreshTokenRepository refreshTokens, PasswordResetTokenRepository resetTokens,
                       PasswordEncoder encoder, JwtService jwt, DisplayIdService displayIds,
                       @Value("${smarthrms.jwt.refresh-days}") long refreshDays,
                       @Value("${smarthrms.jwt.access-minutes}") long accessMinutes) {
        this.users = users;
        this.roles = roles;
        this.companies = companies;
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.encoder = encoder;
        this.jwt = jwt;
        this.displayIds = displayIds;
        this.refreshDays = refreshDays;
        this.accessMinutes = accessMinutes;
    }

    @Transactional
    public Map<String, Object> login(String companyCode, String email, String password) {
        AppUser user = findLogin(companyCode, email);
        if (user == null || !user.isActive() || !encoder.matches(password, user.getPasswordHash())) {
            throw ApiException.unauthorized("Company, email or password is incorrect, or the account is disabled.");
        }
        if (user.getCompanyId() != null) {
            Company company = companies.findById(user.getCompanyId()).orElse(null);
            if (company == null || !company.isActive()) {
                throw ApiException.unauthorized("Company, email or password is incorrect, or the account is disabled.");
            }
        }
        return tokensFor(user, user.getCompanyId());
    }

    @Transactional
    public Map<String, Object> refresh(String refreshToken) {
        RefreshToken stored = refreshTokens.findByTokenHashAndRevokedFalse(Hashes.sha256(refreshToken))
                .orElseThrow(() -> ApiException.unauthorized("Please sign in again."));
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            stored.setRevoked(true);
            throw ApiException.unauthorized("Please sign in again.");
        }
        AppUser user = users.findById(stored.getUserId()).orElseThrow(() -> ApiException.unauthorized("Please sign in again."));
        stored.setRevoked(true);
        refreshTokens.save(stored);
        return tokensFor(user, stored.getCompanyId() != null ? stored.getCompanyId() : user.getCompanyId());
    }

    @Transactional
    public void logout(String userId) {
        refreshTokens.findByUserIdAndRevokedFalse(userId).forEach(t -> {
            t.setRevoked(true);
            refreshTokens.save(t);
        });
    }

    @Transactional
    public Map<String, Object> switchCompany(CurrentUser current, String companyId) {
        if (!current.superAdmin()) throw ApiException.forbidden("Only Super Admin can switch company.");
        companyId = displayIds.resolve("company", DisplayIdService.GLOBAL, companyId);
        Company company = companies.findById(companyId).orElseThrow(() -> ApiException.notFound("Company not found."));
        if (!company.isActive()) throw ApiException.badRequest("That company is disabled.");
        AppUser user = users.findById(current.userId()).orElseThrow(() -> ApiException.unauthorized("Please sign in again."));
        return tokensFor(user, company.getId());
    }

    public Map<String, Object> me(CurrentUser current) {
        AppUser user = users.findById(current.userId()).orElseThrow(() -> ApiException.unauthorized("Please sign in again."));
        return userView(user, current.companyId());
    }

    @Transactional
    public void forgot(String email, String companyCode) {
        AppUser user = findLogin(companyCode == null || companyCode.isBlank() ? "platform" : companyCode, email);
        if (user == null && (companyCode == null || companyCode.isBlank())) {
            user = users.findAll().stream().filter(u -> u.getEmail().equalsIgnoreCase(email.trim())).findFirst().orElse(null);
        }
        if (user == null) return;
        String raw = UUID.randomUUID().toString();
        PasswordResetToken token = new PasswordResetToken();
        token.setId(Ids.next());
        token.setUserId(user.getId());
        token.setTokenHash(Hashes.sha256(raw));
        token.setExpiresAt(Instant.now().plus(2, ChronoUnit.HOURS));
        token.setUsed(false);
        resetTokens.save(token);
        log.info("Password reset token for {} is {}", user.getEmail(), raw);
    }

    @Transactional
    public void reset(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) throw ApiException.badRequest("Password needs at least 8 characters.");
        PasswordResetToken stored = resetTokens.findByTokenHashAndUsedFalse(Hashes.sha256(token))
                .orElseThrow(() -> ApiException.badRequest("That reset link is invalid or expired."));
        if (stored.getExpiresAt().isBefore(Instant.now())) throw ApiException.badRequest("That reset link is invalid or expired.");
        AppUser user = users.findById(stored.getUserId()).orElseThrow(() -> ApiException.badRequest("That reset link is invalid or expired."));
        user.setPasswordHash(encoder.encode(newPassword));
        users.save(user);
        stored.setUsed(true);
        resetTokens.save(stored);
    }

    public CurrentUser toCurrent(AppUser user, String companyId) {
        Role role = roles.findById(user.getRoleId()).orElseThrow(() -> ApiException.unauthorized("Please sign in again."));
        boolean superAdmin = "super".equals(role.getId()) || "Super Admin".equals(role.getName());
        return new CurrentUser(user.getId(), companyId, role.getId(), role.getName(), user.getName(), user.getEmail(),
                superAdmin, Set.copyOf(role.getPermissions()));
    }

    private Map<String, Object> tokensFor(AppUser user, String companyId) {
        CurrentUser current = toCurrent(user, companyId);
        String access = jwt.createAccessToken(current);
        String refresh = UUID.randomUUID().toString() + UUID.randomUUID();
        RefreshToken row = new RefreshToken();
        row.setId(Ids.next());
        row.setUserId(user.getId());
        row.setTokenHash(Hashes.sha256(refresh));
        row.setExpiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS));
        row.setRevoked(false);
        row.setCompanyId(companyId);
        refreshTokens.save(row);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("accessToken", access);
        data.put("refreshToken", refresh);
        data.put("expiresIn", accessMinutes * 60);
        data.put("user", userView(user, companyId));
        return data;
    }

    public Map<String, Object> userView(AppUser user, String companyId) {
        Role role = roles.findById(user.getRoleId()).orElse(null);
        Company company = companyId == null ? null : companies.findById(companyId).orElse(null);
        String code = company == null ? "platform" : company.getCode();
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", user.getId());
        view.put("displayId", user.getDisplayId() != null ? user.getDisplayId() : displayIds.get(user.getId()));
        view.put("name", user.getName());
        view.put("email", user.getEmail());
        view.put("companyId", companyId);
        view.put("companyCode", code);
        view.put("role", role == null ? "" : role.getName());
        view.put("roleId", user.getRoleId());
        view.put("initials", initials(user.getName()));
        view.put("permissions", role == null ? List.of() : List.copyOf(role.getPermissions()));
        view.put("active", user.isActive());
        view.put("status", user.getStatus());
        view.put("managerId", user.getManagerId());
        view.put("title", user.getTitle());
        view.put("dept", user.getDept());
        view.put("phone", user.getPhone());
        view.put("location", user.getLocation());
        view.put("bio", user.getBio());
        view.put("joinDate", user.getJoinDate());
        view.put("employeeCode", user.getEmployeeCode());
        return view;
    }

    private AppUser findLogin(String companyCode, String email) {
        if (companyCode == null || email == null) return null;
        String code = companyCode.trim().toLowerCase();
        String mail = email.trim().toLowerCase();
        if ("platform".equals(code)) {
            return users.findByCompanyIdIsNullAndEmailIgnoreCase(mail).orElse(null);
        }
        Company company = companies.findByCodeIgnoreCase(code).orElse(null);
        if (company == null) return null;
        return users.findByCompanyIdAndEmailIgnoreCase(company.getId(), mail).orElse(null);
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) sb.append(Character.toUpperCase(part.charAt(0)));
            if (sb.length() == 2) break;
        }
        return sb.toString();
    }
}
