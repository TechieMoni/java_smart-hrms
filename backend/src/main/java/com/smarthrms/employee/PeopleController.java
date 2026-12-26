package com.smarthrms.employee;

import com.smarthrms.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PeopleController {
    private final PeopleService people;

    public PeopleController(PeopleService people) {
        this.people = people;
    }

    @GetMapping("/employees")
    public ApiResponse<?> employees(@RequestParam(required = false) String q, @RequestParam(required = false) String status, @RequestParam(required = false) String dept) {
        return ApiResponse.ok(people.employees(q, status, dept));
    }

    @GetMapping("/employees/{id}")
    public ApiResponse<?> employee(@PathVariable String id) { return ApiResponse.ok(people.employee(id)); }

    @PostMapping("/employees")
    public ApiResponse<?> add(@RequestBody Map<String, Object> body) { return ApiResponse.ok(people.addEmployee(body)); }

    @PutMapping("/employees/{id}")
    public ApiResponse<?> update(@PathVariable String id, @RequestBody Map<String, Object> body) { return ApiResponse.ok(people.updateEmployee(id, body)); }

    @PostMapping("/employees/import")
    public ApiResponse<?> importRows(@RequestBody List<Map<String, String>> rows) { return ApiResponse.ok(people.importRows(rows)); }

    @PatchMapping("/employees/{id}/status")
    public ApiResponse<?> status(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(people.setStatus(id, String.valueOf(body.get("status"))));
    }

    @PatchMapping("/employees/{id}/active")
    public ApiResponse<?> active(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(people.setActive(id, Boolean.TRUE.equals(body.get("active"))));
    }

    @PutMapping("/employees/{id}/onboarding-tasks")
    public ApiResponse<?> onboarding(@PathVariable String id, @RequestBody List<Boolean> tasks) {
        return ApiResponse.ok(people.saveOnboarding(id, tasks));
    }

    @PostMapping("/employees/{id}/offboarding")
    public ApiResponse<?> offboard(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(people.startOffboarding(id, String.valueOf(body.get("reason")), String.valueOf(body.get("lastDay"))));
    }

    @PutMapping("/employees/{id}/offboarding-tasks")
    public ApiResponse<?> offTasks(@PathVariable String id, @RequestBody List<Boolean> tasks) {
        return ApiResponse.ok(people.saveOffboardingTasks(id, tasks));
    }

    @PostMapping("/employees/{id}/offboarding/cancel")
    public ApiResponse<?> cancelOff(@PathVariable String id) { return ApiResponse.ok(people.cancelOffboarding(id)); }

    @PostMapping("/employees/{id}/offboarding/complete")
    public ApiResponse<?> completeOff(@PathVariable String id) { return ApiResponse.ok(people.completeOffboarding(id)); }

    @GetMapping("/organization/chart")
    public ApiResponse<?> chart() { return ApiResponse.ok(people.chart()); }

    @GetMapping("/departments")
    public ApiResponse<?> departments() { return ApiResponse.ok(people.departments()); }

    @PostMapping("/departments")
    public ApiResponse<?> addDept(@RequestBody Map<String, Object> body) { return ApiResponse.ok(people.addDepartment(String.valueOf(body.get("name")))); }

    @PatchMapping("/departments/{id}/head")
    public ApiResponse<?> head(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(people.setHead(id, body.get("headUserId") == null ? null : String.valueOf(body.get("headUserId"))));
    }

    @DeleteMapping("/departments/{id}")
    public ApiResponse<Void> delDept(@PathVariable String id) { people.deleteDepartment(id); return ApiResponse.ok("Deleted", null); }

    @GetMapping("/designations")
    public ApiResponse<?> designations() { return ApiResponse.ok(people.designations()); }

    @PostMapping("/designations")
    public ApiResponse<?> addDes(@RequestBody Map<String, Object> body) { return ApiResponse.ok(people.addDesignation(String.valueOf(body.get("name")))); }

    @DeleteMapping("/designations/{id}")
    public ApiResponse<Void> delDes(@PathVariable String id) { people.deleteDesignation(id); return ApiResponse.ok("Deleted", null); }

    @GetMapping("/profile")
    public ApiResponse<?> profile() { return ApiResponse.ok(people.profile()); }

    @PutMapping("/profile")
    public ApiResponse<?> updateProfile(@RequestBody Map<String, Object> body) { return ApiResponse.ok(people.updateProfile(body)); }

    @PostMapping("/profile/change-password")
    public ApiResponse<Void> password(@RequestBody Map<String, String> body) {
        people.changePassword(body.get("currentPassword"), body.get("newPassword"));
        return ApiResponse.ok("Password updated", null);
    }

    @GetMapping("/profile/activity")
    public ApiResponse<?> activity() { return ApiResponse.ok(people.activity()); }
}
