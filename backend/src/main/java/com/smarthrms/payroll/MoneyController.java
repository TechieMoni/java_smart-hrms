package com.smarthrms.payroll;

import com.smarthrms.common.ApiResponse;
import com.smarthrms.platform.PlatformController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MoneyController {
    private final MoneyService money;

    public MoneyController(MoneyService money) {
        this.money = money;
    }

    @GetMapping("/payroll/my-payslips")
    public ApiResponse<?> payslips() { return ApiResponse.ok(money.myPayslips()); }

    @GetMapping("/payroll/ytd")
    public ApiResponse<?> ytd() { return ApiResponse.ok(money.ytd()); }

    @GetMapping("/payroll/payslips/{month}")
    public ApiResponse<?> payslip(@PathVariable String month) {
        return ApiResponse.ok(money.myPayslips().stream().filter(p -> month.equals(p.get("month"))).findFirst().orElse(null));
    }

    @GetMapping("/payroll/salaries")
    public ApiResponse<?> salaries() { return ApiResponse.ok(money.salaryList()); }

    @PutMapping("/payroll/salaries/{userId}")
    public ApiResponse<?> saveSalary(@PathVariable String userId, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(money.saveSalary(userId, body));
    }

    @GetMapping("/payroll/runs")
    public ApiResponse<?> run(@RequestParam String month) { return ApiResponse.ok(money.run(month)); }

    @GetMapping("/payroll/history")
    public ApiResponse<?> history() { return ApiResponse.ok(money.history()); }

    @PostMapping("/payroll/runs/{month}/prepare")
    public ApiResponse<?> prepare(@PathVariable String month) { return ApiResponse.ok(money.prepare(month)); }

    @PutMapping("/payroll/runs/{month}/adjustments/{userId}")
    public ApiResponse<?> adj(@PathVariable String month, @PathVariable String userId, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(money.setAdjustment(month, userId, body));
    }

    @PostMapping("/payroll/runs/{month}/approve")
    public ApiResponse<?> approve(@PathVariable String month) { return ApiResponse.ok(money.approve(month)); }

    @PostMapping("/payroll/runs/{month}/pay")
    public ApiResponse<?> pay(@PathVariable String month) { return ApiResponse.ok(money.pay(month)); }

    @GetMapping("/payroll/runs/{month}/export")
    public ResponseEntity<String> export(@PathVariable String month) {
        return PlatformController.csv("payroll-" + month + ".csv", money.exportRun(month));
    }

    @GetMapping("/expenses/mine")
    public ApiResponse<?> myExpenses() { return ApiResponse.ok(money.myExpenses()); }

    @GetMapping("/expenses")
    public ApiResponse<?> expenses() { return ApiResponse.ok(money.allExpenses()); }

    @PostMapping("/expenses")
    public ApiResponse<?> addExpense(@RequestBody Map<String, Object> body) { return ApiResponse.ok(money.addExpense(body)); }

    @PostMapping("/expenses/{id}/withdraw")
    public ApiResponse<?> withdraw(@PathVariable String id) { return ApiResponse.ok(money.withdraw(id)); }

    @PostMapping("/expenses/{id}/approve")
    public ApiResponse<?> approveExp(@PathVariable String id) { return ApiResponse.ok(money.decideExpense(id, true)); }

    @PostMapping("/expenses/{id}/reject")
    public ApiResponse<?> rejectExp(@PathVariable String id) { return ApiResponse.ok(money.decideExpense(id, false)); }

    @GetMapping("/declarations/mine")
    public ApiResponse<?> myDec() { return ApiResponse.ok(money.myDeclaration()); }

    @PutMapping("/declarations/mine")
    public ApiResponse<?> saveDec(@RequestBody Map<String, Object> body) { return ApiResponse.ok(money.saveDeclaration(body)); }

    @PostMapping("/declarations/mine/submit")
    public ApiResponse<?> submitDec() { return ApiResponse.ok(money.submitDeclaration()); }

    @GetMapping("/declarations/review")
    public ApiResponse<?> reviewDec() { return ApiResponse.ok(money.reviewDeclarations()); }

    @PostMapping("/declarations/{userId}/approve")
    public ApiResponse<?> approveDec(@PathVariable String userId) { return ApiResponse.ok(money.decideDeclaration(userId, true, null)); }

    @PostMapping("/declarations/{userId}/return")
    public ApiResponse<?> returnDec(@PathVariable String userId, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(money.decideDeclaration(userId, false, String.valueOf(body.get("note"))));
    }
}
