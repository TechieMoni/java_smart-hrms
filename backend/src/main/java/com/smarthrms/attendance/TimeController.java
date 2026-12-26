package com.smarthrms.attendance;

import com.smarthrms.common.ApiResponse;
import com.smarthrms.platform.PlatformController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TimeController {
    private final TimeService time;

    public TimeController(TimeService time) {
        this.time = time;
    }

    @PostMapping("/attendance/check-in")
    public ApiResponse<?> checkIn() { return ApiResponse.ok(time.checkIn()); }

    @PostMapping("/attendance/check-out")
    public ApiResponse<?> checkOut() { return ApiResponse.ok(time.checkOut()); }

    @GetMapping("/attendance/today")
    public ApiResponse<?> today() { return ApiResponse.ok(time.today()); }

    @GetMapping("/attendance/month")
    public ApiResponse<?> month(@RequestParam(required = false) String userId, @RequestParam int year, @RequestParam int month) {
        return ApiResponse.ok(time.month(userId, year, month));
    }

    @GetMapping("/attendance/export")
    public ResponseEntity<String> export(@RequestParam(required = false) String userId, @RequestParam int year, @RequestParam int month) {
        return PlatformController.csv("attendance.csv", time.exportMonth(userId, year, month));
    }

    @PostMapping("/attendance/regularizations")
    public ApiResponse<?> requestReg(@RequestBody Map<String, Object> body) { return ApiResponse.ok(time.requestReg(body)); }

    @GetMapping("/attendance/regularizations/mine")
    public ApiResponse<?> myRegs() { return ApiResponse.ok(time.myRegs()); }

    @GetMapping("/attendance/regularizations/queue")
    public ApiResponse<?> regQueue() { return ApiResponse.ok(time.regQueue()); }

    @PostMapping("/attendance/regularizations/{id}/approve")
    public ApiResponse<?> approveReg(@PathVariable String id) { return ApiResponse.ok(time.decideReg(id, true)); }

    @PostMapping("/attendance/regularizations/{id}/reject")
    public ApiResponse<?> rejectReg(@PathVariable String id) { return ApiResponse.ok(time.decideReg(id, false)); }

    @GetMapping("/leave/balances")
    public ApiResponse<?> balances() { return ApiResponse.ok(time.balances()); }

    @GetMapping("/leave/types")
    public ApiResponse<?> types() { return ApiResponse.ok(time.leaveTypeList()); }

    @PostMapping("/leave")
    public ApiResponse<?> apply(@RequestBody Map<String, Object> body) { return ApiResponse.ok(time.applyLeave(body)); }

    @GetMapping("/leave/mine")
    public ApiResponse<?> mine(@RequestParam(required = false) String status) { return ApiResponse.ok(time.myLeave(status)); }

    @PostMapping("/leave/{id}/cancel")
    public ApiResponse<?> cancel(@PathVariable String id) { return ApiResponse.ok(time.cancelLeave(id)); }

    @GetMapping("/leave/queue")
    public ApiResponse<?> leaveQueue() { return ApiResponse.ok(time.leaveQueue()); }

    @PostMapping("/leave/{id}/approve")
    public ApiResponse<?> approveLeave(@PathVariable String id) { return ApiResponse.ok(time.decideLeave(id, true)); }

    @PostMapping("/leave/{id}/reject")
    public ApiResponse<?> rejectLeave(@PathVariable String id) { return ApiResponse.ok(time.decideLeave(id, false)); }

    @GetMapping("/leave/calendar")
    public ApiResponse<?> calendar(@RequestParam String from, @RequestParam String to) {
        return ApiResponse.ok(time.leaveCalendar(LocalDate.parse(from), LocalDate.parse(to)));
    }

    @GetMapping("/shifts")
    public ApiResponse<?> shifts() { return ApiResponse.ok(time.shiftList()); }

    @PostMapping("/shifts")
    public ApiResponse<?> addShift(@RequestBody Map<String, Object> body) { return ApiResponse.ok(time.saveShift(null, body)); }

    @PutMapping("/shifts/{id}")
    public ApiResponse<?> saveShift(@PathVariable String id, @RequestBody Map<String, Object> body) { return ApiResponse.ok(time.saveShift(id, body)); }

    @DeleteMapping("/shifts/{id}")
    public ApiResponse<Void> deleteShift(@PathVariable String id) { time.deleteShift(id); return ApiResponse.ok("Deleted", null); }

    @GetMapping("/shifts/roster")
    public ApiResponse<?> roster(@RequestParam String weekStart) { return ApiResponse.ok(time.rosterWeek(LocalDate.parse(weekStart))); }

    @PutMapping("/shifts/roster")
    public ApiResponse<?> putRoster(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(time.putRoster(String.valueOf(body.get("userId")), LocalDate.parse(String.valueOf(body.get("date"))),
                body.get("shiftId") == null ? null : String.valueOf(body.get("shiftId"))));
    }

    @PostMapping("/shifts/roster/fill")
    public ApiResponse<Void> fill(@RequestBody Map<String, Object> body) {
        time.fillRoster(LocalDate.parse(String.valueOf(body.get("weekStart"))), String.valueOf(body.get("shiftId")));
        return ApiResponse.ok("Filled", null);
    }

    @PostMapping("/shifts/roster/copy-last-week")
    public ApiResponse<Void> copy(@RequestBody Map<String, Object> body) {
        time.copyLastWeek(LocalDate.parse(String.valueOf(body.get("weekStart"))));
        return ApiResponse.ok("Copied", null);
    }

    @GetMapping("/projects")
    public ApiResponse<?> projects() { return ApiResponse.ok(time.projectList()); }

    @PostMapping("/projects")
    public ApiResponse<?> addProject(@RequestBody Map<String, Object> body) { return ApiResponse.ok(time.addProject(body)); }

    @PatchMapping("/projects/{id}/active")
    public ApiResponse<?> projectActive(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(time.setProjectActive(id, Boolean.TRUE.equals(body.get("active"))));
    }

    @GetMapping("/timesheets")
    public ApiResponse<?> timesheet(@RequestParam String week) { return ApiResponse.ok(time.timesheet(LocalDate.parse(week))); }

    @PutMapping("/timesheets")
    public ApiResponse<?> saveTimesheet(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) body.get("lines");
        return ApiResponse.ok(time.saveTimesheet(LocalDate.parse(String.valueOf(body.get("week"))), lines, false));
    }

    @PostMapping("/timesheets/submit")
    public ApiResponse<?> submitTimesheet(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) body.get("lines");
        return ApiResponse.ok(time.saveTimesheet(LocalDate.parse(String.valueOf(body.get("week"))), lines, true));
    }

    @GetMapping("/timesheets/queue")
    public ApiResponse<?> tsQueue() { return ApiResponse.ok(time.timesheetQueue()); }

    @PostMapping("/timesheets/{userId}/{week}/approve")
    public ApiResponse<?> approveTs(@PathVariable String userId, @PathVariable String week) {
        return ApiResponse.ok(time.decideTimesheet(userId, LocalDate.parse(week), true, null));
    }

    @PostMapping("/timesheets/{userId}/{week}/reject")
    public ApiResponse<?> rejectTs(@PathVariable String userId, @PathVariable String week, @RequestBody(required = false) Map<String, Object> body) {
        return ApiResponse.ok(time.decideTimesheet(userId, LocalDate.parse(week), false, body == null ? null : String.valueOf(body.get("reason"))));
    }

    @GetMapping("/approvals")
    public ApiResponse<?> approvals(@RequestParam(required = false) String kind) { return ApiResponse.ok(time.approvals(kind)); }
}
