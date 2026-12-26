package com.smarthrms.platform;

import com.smarthrms.audit.AuditLog;
import com.smarthrms.common.ApiResponse;
import com.smarthrms.report.InsightService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PlatformController {
    private final PlatformService platform;
    private final InsightService insight;

    public PlatformController(PlatformService platform, InsightService insight) {
        this.platform = platform;
        this.insight = insight;
    }

    @GetMapping("/companies")
    public ApiResponse<?> companies() {
        try { return ApiResponse.ok(platform.companies()); }
        catch (Exception e) { return ApiResponse.ok(platform.switcher()); }
    }

    @PostMapping("/companies")
    public ApiResponse<Map<String, Object>> addCompany(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        Map<String, String> admin = (Map<String, String>) body.get("admin");
        return ApiResponse.ok(platform.addCompany(String.valueOf(body.get("name")), String.valueOf(body.get("code")), admin));
    }

    @PatchMapping("/companies/{id}/status")
    public ApiResponse<Map<String, Object>> toggle(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(platform.toggleCompany(id, Boolean.TRUE.equals(body.get("active"))));
    }

    @GetMapping("/users")
    public ApiResponse<?> users(@RequestParam(required = false) String q, @RequestParam(required = false) String roleId) {
        return ApiResponse.ok(platform.users(q, roleId));
    }

    @PostMapping("/users")
    public ApiResponse<?> addUser(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(platform.addUser(body));
    }

    @PatchMapping("/users/{id}")
    public ApiResponse<?> patchUser(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(platform.patchUser(id, body));
    }

    @GetMapping("/roles")
    public ApiResponse<?> roles() { return ApiResponse.ok(platform.roles()); }

    @GetMapping("/permissions")
    public ApiResponse<?> permissions() { return ApiResponse.ok(platform.permissions()); }

    @PostMapping("/roles")
    public ApiResponse<?> addRole(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> perms = (List<String>) body.get("permissions");
        return ApiResponse.ok(platform.saveRole(null, String.valueOf(body.get("name")), perms));
    }

    @PutMapping("/roles/{id}")
    public ApiResponse<?> saveRole(@PathVariable String id, @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> perms = (List<String>) body.get("permissions");
        return ApiResponse.ok(platform.saveRole(id, String.valueOf(body.get("name")), perms));
    }

    @DeleteMapping("/roles/{id}")
    public ApiResponse<Void> deleteRole(@PathVariable String id) {
        platform.deleteRole(id);
        return ApiResponse.ok("Deleted", null);
    }

    @GetMapping("/settings")
    public ApiResponse<?> settings() { return ApiResponse.ok(platform.settings()); }

    @PutMapping("/settings")
    public ApiResponse<?> saveSettings(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(platform.saveSettings(body));
    }

    @GetMapping("/audit")
    public ApiResponse<List<AuditLog>> audit(@RequestParam(required = false) String q, @RequestParam(required = false) String userId) {
        return ApiResponse.ok(insight.auditList(q, userId));
    }

    @GetMapping("/audit/export")
    public ResponseEntity<String> auditExport(@RequestParam(required = false) String q, @RequestParam(required = false) String userId) {
        return csv("audit.csv", insight.auditCsv(q, userId));
    }

    public static ResponseEntity<String> csv(String name, String body) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(body);
    }
}
