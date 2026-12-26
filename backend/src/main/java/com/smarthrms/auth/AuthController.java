package com.smarthrms.auth;

import com.smarthrms.common.ApiResponse;
import com.smarthrms.security.AuthContext;
import com.smarthrms.security.CurrentUser;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public record LoginRequest(@NotBlank String companyCode, @NotBlank String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record ForgotRequest(@NotBlank String email, String companyCode) {}
    public record ResetRequest(@NotBlank String token, @NotBlank String newPassword) {}
    public record SwitchRequest(@NotBlank String companyId) {}

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest req) {
        return ApiResponse.ok(auth.login(req.companyCode(), req.email(), req.password()));
    }

    @PostMapping("/refresh")
    public ApiResponse<Map<String, Object>> refresh(@RequestBody RefreshRequest req) {
        return ApiResponse.ok(auth.refresh(req.refreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        auth.logout(AuthContext.require().userId());
        return ApiResponse.ok("Signed out", null);
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        return ApiResponse.ok(auth.me(AuthContext.require()));
    }

    @PostMapping("/switch-company")
    public ApiResponse<Map<String, Object>> switchCompany(@RequestBody SwitchRequest req) {
        CurrentUser user = AuthContext.require();
        return ApiResponse.ok(auth.switchCompany(user, req.companyId()));
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgot(@RequestBody ForgotRequest req) {
        auth.forgot(req.email(), req.companyCode());
        return ApiResponse.ok("If that account exists, a reset link was created.", null);
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> reset(@RequestBody ResetRequest req) {
        auth.reset(req.token(), req.newPassword());
        return ApiResponse.ok("Password updated", null);
    }
}
