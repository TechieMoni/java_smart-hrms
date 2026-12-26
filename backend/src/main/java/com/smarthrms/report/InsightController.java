package com.smarthrms.report;

import com.smarthrms.common.ApiResponse;
import com.smarthrms.platform.PlatformController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class InsightController {
    private final InsightService insight;

    public InsightController(InsightService insight) {
        this.insight = insight;
    }

    @GetMapping("/metrics/badges")
    public ApiResponse<?> badges() { return ApiResponse.ok(insight.badges()); }

    @GetMapping("/dashboard")
    public ApiResponse<?> dashboard() { return ApiResponse.ok(insight.dashboard()); }

    @GetMapping("/analytics")
    public ApiResponse<?> analytics() { return ApiResponse.ok(insight.analytics()); }

    @GetMapping("/reports/schedules")
    public ApiResponse<?> schedules() { return ApiResponse.ok(insight.schedules()); }

    @PostMapping("/reports/schedules")
    public ApiResponse<?> addSchedule(@RequestBody Map<String, Object> body) { return ApiResponse.ok(insight.addSchedule(body)); }

    @DeleteMapping("/reports/schedules/{id}")
    public ApiResponse<Void> deleteSchedule(@PathVariable String id) { insight.deleteSchedule(id); return ApiResponse.ok("Deleted", null); }

    @GetMapping("/reports/history")
    public ApiResponse<?> history() { return ApiResponse.ok(insight.history()); }

    @GetMapping("/reports/{key:employees|attendance|leave-balances|leave|payroll|expenses|timesheets|assets}")
    public ApiResponse<?> report(@PathVariable String key, @RequestParam(required = false) String month) {
        return ApiResponse.ok(Map.of("csv", insight.report(key, month)));
    }

    @GetMapping("/reports/{key:employees|attendance|leave-balances|leave|payroll|expenses|timesheets|assets}/export")
    public ResponseEntity<String> export(@PathVariable String key, @RequestParam(required = false) String month) {
        return PlatformController.csv(key + ".csv", insight.report(key, month));
    }
}
