package com.smarthrms.report;

import com.smarthrms.asset.Asset;
import com.smarthrms.asset.AssetRepository;
import com.smarthrms.attendance.AttendanceRecord;
import com.smarthrms.attendance.AttendanceRecordRepository;
import com.smarthrms.attendance.TimeService;
import com.smarthrms.audit.AuditLog;
import com.smarthrms.audit.AuditService;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.expense.ExpenseClaim;
import com.smarthrms.expense.ExpenseClaimRepository;
import com.smarthrms.helpdesk.HelpdeskTicketRepository;
import com.smarthrms.leave.LeaveRequest;
import com.smarthrms.leave.LeaveRequestRepository;
import com.smarthrms.leave.LeaveTypeRepository;
import com.smarthrms.meeting.Meeting;
import com.smarthrms.notification.AppNotificationRepository;
import com.smarthrms.payroll.PayrollLine;
import com.smarthrms.payroll.PayrollLineRepository;
import com.smarthrms.payroll.PayrollRun;
import com.smarthrms.payroll.PayrollRunRepository;
import com.smarthrms.performance.PerformanceGoal;
import com.smarthrms.performance.PerformanceGoalRepository;
import com.smarthrms.performance.PerformanceReview;
import com.smarthrms.performance.PerformanceReviewRepository;
import com.smarthrms.recruitment.Candidate;
import com.smarthrms.recruitment.CandidateRepository;
import com.smarthrms.security.Access;
import com.smarthrms.timesheet.Timesheet;
import com.smarthrms.timesheet.TimesheetLine;
import com.smarthrms.timesheet.TimesheetLineRepository;
import com.smarthrms.timesheet.TimesheetRepository;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import com.smarthrms.chat.WorkplaceService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class InsightService {
    private final Access access;
    private final AppUserRepository users;
    private final AttendanceRecordRepository attendance;
    private final LeaveRequestRepository leaves;
    private final LeaveTypeRepository leaveTypes;
    private final PayrollRunRepository runs;
    private final PayrollLineRepository lines;
    private final ExpenseClaimRepository expenses;
    private final TimesheetRepository timesheets;
    private final TimesheetLineRepository timesheetLines;
    private final AssetRepository assets;
    private final PerformanceGoalRepository goals;
    private final PerformanceReviewRepository reviews;
    private final CandidateRepository candidates;
    private final HelpdeskTicketRepository tickets;
    private final AppNotificationRepository notes;
    private final TimeService time;
    private final WorkplaceService workplace;
    private final AuditService audit;
    private final ReportScheduleRepository schedules;
    private final ReportSnapshotRepository snapshots;
    private final DisplayIdService displayIds;

    public InsightService(Access access, AppUserRepository users, AttendanceRecordRepository attendance,
                          LeaveRequestRepository leaves, LeaveTypeRepository leaveTypes, PayrollRunRepository runs,
                          PayrollLineRepository lines, ExpenseClaimRepository expenses, TimesheetRepository timesheets,
                          TimesheetLineRepository timesheetLines, AssetRepository assets, PerformanceGoalRepository goals,
                          PerformanceReviewRepository reviews, CandidateRepository candidates, HelpdeskTicketRepository tickets,
                          AppNotificationRepository notes, TimeService time, WorkplaceService workplace, AuditService audit,
                          ReportScheduleRepository schedules, ReportSnapshotRepository snapshots, DisplayIdService displayIds) {
        this.access = access;
        this.users = users;
        this.attendance = attendance;
        this.leaves = leaves;
        this.leaveTypes = leaveTypes;
        this.runs = runs;
        this.lines = lines;
        this.expenses = expenses;
        this.timesheets = timesheets;
        this.timesheetLines = timesheetLines;
        this.assets = assets;
        this.goals = goals;
        this.reviews = reviews;
        this.candidates = candidates;
        this.tickets = tickets;
        this.notes = notes;
        this.time = time;
        this.workplace = workplace;
        this.audit = audit;
        this.schedules = schedules;
        this.snapshots = snapshots;
        this.displayIds = displayIds;
    }

    public Map<String, Object> badges() {
        Map<String, Object> m = new LinkedHashMap<>();
        int approvals = 0;
        try { approvals = time.approvals(null).size(); } catch (Exception ignored) {}
        m.put("approvalsPending", approvals);
        m.put("unreadNotifications", notes.countByUserIdAndReadFlagFalse(access.me().userId()));
        long open = 0;
        try { open = tickets.countByCompanyIdAndStatus(access.companyId(), "Open"); } catch (Exception ignored) {}
        m.put("openTickets", open);
        return m;
    }

    public Map<String, Object> dashboard() {
        String companyId;
        try { companyId = access.companyId(); } catch (Exception e) {
            return Map.of("headcount", 0, "presentToday", 0, "presentPercent", 0, "onLeaveToday", 0, "pendingLeave", 0);
        }
        List<AppUser> people = users.findByCompanyId(companyId).stream().filter(AppUser::isActive).toList();
        LocalDate today = LocalDate.now();
        int present = 0, onLeave = 0;
        for (AppUser u : people) {
            String status = time.dayStatus(u.getId(), today);
            if ("Present".equals(status) || "Late".equals(status)) present++;
            if ("Leave".equals(status)) onLeave++;
        }
        int pendingLeave = leaves.findByCompanyIdAndStatus(companyId, "Pending").size();
        String month = YearMonth.now().toString();
        String payrollStatus = runs.findByCompanyIdAndMonth(companyId, month).map(PayrollRun::getStatus).orElse("Not run");
        List<Map<String, Object>> week = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            int p = 0;
            for (AppUser u : people) {
                String s = time.dayStatus(u.getId(), d);
                if ("Present".equals(s) || "Late".equals(s)) p++;
            }
            week.add(Map.of("day", d.getDayOfWeek().name().substring(0, 3), "percent", people.isEmpty() ? 0 : (p * 100 / people.size())));
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("headcount", people.size());
        m.put("presentToday", present);
        m.put("presentPercent", people.isEmpty() ? 0 : present * 100 / people.size());
        m.put("onLeaveToday", onLeave);
        m.put("pendingLeave", pendingLeave);
        m.put("payrollStatus", payrollStatus);
        m.put("payrollMonth", month);
        m.put("weekAttendance", week);
        m.put("pendingLeaveRequests", leaves.findByCompanyIdAndStatus(companyId, "Pending").stream().limit(5).toList());
        m.put("todaysMeetings", workplace.meetingsToday());
        m.put("recentNotifications", notes.findByUserIdOrderByAtDesc(access.me().userId()).stream().limit(5).toList());
        return m;
    }

    public Map<String, Object> analytics() {
        access.need("analytics");
        String companyId = access.companyId();
        List<AppUser> people = users.findByCompanyId(companyId);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        Map<String, Long> byDept = new LinkedHashMap<>();
        Map<String, Long> byRole = new LinkedHashMap<>();
        for (AppUser u : people) {
            byStatus.merge(u.isActive() ? (u.getStatus() == null ? "Active" : u.getStatus()) : "Disabled", 1L, Long::sum);
            byDept.merge(u.getDept() == null ? "Unassigned" : u.getDept(), 1L, Long::sum);
            byRole.merge(u.getRoleId(), 1L, Long::sum);
        }
        Map<String, Double> leaveDays = new LinkedHashMap<>();
        Map<String, Long> leaveOutcomes = new LinkedHashMap<>();
        for (LeaveRequest l : leaves.findByCompanyIdAndFromDateLessThanEqualAndToDateGreaterThanEqual(companyId, LocalDate.now().plusYears(1), LocalDate.now().minusYears(1))) {
            leaveDays.merge(l.getType(), l.getDays(), Double::sum);
            leaveOutcomes.merge(l.getStatus(), 1L, Long::sum);
        }
        Map<String, Long> pipeline = new LinkedHashMap<>();
        for (Candidate c : candidates.findByCompanyId(companyId)) pipeline.merge(c.getStage(), 1L, Long::sum);
        double avgProgress = goals.findByCompanyId(companyId).stream().mapToInt(PerformanceGoal::getProgress).average().orElse(0);
        double avgRating = reviews.findByCompanyId(companyId).stream().mapToInt(PerformanceReview::getRating).average().orElse(0);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("headcount", people.stream().filter(AppUser::isActive).count());
        m.put("pendingLeave", leaves.findByCompanyIdAndStatus(companyId, "Pending").size());
        m.put("avgGoalProgress", avgProgress);
        m.put("avgReviewRating", avgRating);
        m.put("byStatus", byStatus);
        m.put("byDept", byDept);
        m.put("byRole", byRole);
        m.put("leaveDays", leaveDays);
        m.put("leaveOutcomes", leaveOutcomes);
        m.put("pipeline", pipeline);
        return m;
    }

    public String report(String key, String month) {
        return switch (key) {
            case "employees" -> { access.need("employees.all"); yield employeesCsv(); }
            case "attendance" -> { access.need("employees.all"); yield attendanceCsv(month); }
            case "leave-balances" -> { access.need("employees.all"); yield leaveBalancesCsv(); }
            case "leave" -> { access.need("employees.all"); yield leaveCsv(); }
            case "payroll" -> { access.need("payroll.manage"); yield payrollCsv(month); }
            case "expenses" -> { access.need("employees.all"); yield expensesCsv(); }
            case "timesheets" -> { access.need("employees.all"); yield timesheetCsv(month); }
            case "assets" -> { access.need("employees.manage"); yield assetsCsv(); }
            default -> throw ApiException.notFound("Unknown report.");
        };
    }

    public List<ReportSchedule> schedules() {
        access.need("reports");
        return schedules.findByCompanyId(access.companyId());
    }

    @Transactional
    public ReportSchedule addSchedule(Map<String, Object> body) {
        access.need("reports");
        ReportSchedule s = new ReportSchedule();
        s.setId(Ids.next());
        s.setCompanyId(access.companyId());
        s.setReportKey(String.valueOf(body.get("reportKey")));
        s.setCadence(String.valueOf(body.getOrDefault("cadence", "Monthly")));
        s.setCreatedBy(access.me().userId());
        ReportSchedule saved = schedules.save(s);
        displayIds.assign("schedule", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteSchedule(String id) {
        access.need("reports");
        schedules.deleteById(displayIds.resolve("schedule", access.companyId(), id));
    }

    public List<ReportSnapshot> history() {
        access.need("reports");
        return snapshots.findByCompanyIdOrderByAtDesc(access.companyId());
    }

    public List<AuditLog> auditList(String q, String userId) {
        access.need("audit");
        return audit.list(access.companyId()).stream()
                .filter(a -> userId == null || userId.isBlank() || access.user(userId).getId().equals(a.getUserId()))
                .filter(a -> q == null || q.isBlank() || (a.getAction() + " " + a.getDetail() + " " + a.getName()).toLowerCase().contains(q.toLowerCase()))
                .limit(1000)
                .toList();
    }

    public String auditCsv(String q, String userId) {
        StringBuilder sb = new StringBuilder("at,name,action,detail\n");
        for (AuditLog a : auditList(q, userId)) {
            sb.append(a.getAt()).append(',').append(a.getName()).append(',').append(a.getAction()).append(',').append(a.getDetail()).append('\n');
        }
        return sb.toString();
    }

    @Scheduled(cron = "0 0 6 * * *")
    @Transactional
    public void runSchedules() {
        for (ReportSchedule s : schedules.findAll()) {
            try {
                ReportSnapshot snap = new ReportSnapshot();
                snap.setId(Ids.next());
                snap.setCompanyId(s.getCompanyId());
                snap.setReportKey(s.getReportKey());
                snap.setMonth(YearMonth.now().toString());
                snap.setCsvText("scheduled " + s.getReportKey());
                snap.setAt(java.time.Instant.now());
                snapshots.save(snap);
            } catch (Exception ignored) {}
        }
    }

    private String employeesCsv() {
        StringBuilder sb = new StringBuilder("name,email,title,dept,status\n");
        users.findByCompanyId(access.companyId()).forEach(u -> sb.append(u.getName()).append(',').append(u.getEmail()).append(',')
                .append(n(u.getTitle())).append(',').append(n(u.getDept())).append(',').append(u.getStatus()).append('\n'));
        return sb.toString();
    }

    private String attendanceCsv(String month) {
        YearMonth ym = month == null || month.isBlank() ? YearMonth.now() : YearMonth.parse(month);
        StringBuilder sb = new StringBuilder("name,date,in,out\n");
        for (AppUser u : users.findByCompanyId(access.companyId())) {
            for (AttendanceRecord r : attendance.findByCompanyIdAndUserIdAndWorkDateBetween(access.companyId(), u.getId(), ym.atDay(1), ym.atEndOfMonth())) {
                sb.append(u.getName()).append(',').append(r.getWorkDate()).append(',').append(n(r.getPunchIn())).append(',').append(n(r.getPunchOut())).append('\n');
            }
        }
        return sb.toString();
    }

    private String leaveBalancesCsv() {
        StringBuilder sb = new StringBuilder("name,type,quota\n");
        leaveTypes.findByCompanyId(access.companyId()).forEach(t ->
                users.findByCompanyId(access.companyId()).forEach(u -> sb.append(u.getName()).append(',').append(t.getName()).append(',').append(t.getQuota()).append('\n')));
        return sb.toString();
    }

    private String leaveCsv() {
        StringBuilder sb = new StringBuilder("userId,type,from,to,days,status\n");
        leaves.findByCompanyIdAndFromDateLessThanEqualAndToDateGreaterThanEqual(access.companyId(), LocalDate.now().plusYears(2), LocalDate.now().minusYears(2))
                .forEach(l -> sb.append(l.getUserId()).append(',').append(l.getType()).append(',').append(l.getFromDate()).append(',')
                        .append(l.getToDate()).append(',').append(l.getDays()).append(',').append(l.getStatus()).append('\n'));
        return sb.toString();
    }

    private String payrollCsv(String month) {
        String m = month == null || month.isBlank() ? YearMonth.now().toString() : month;
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), m).orElse(null);
        StringBuilder sb = new StringBuilder("name,gross,net\n");
        if (run != null) for (PayrollLine l : lines.findByRunId(run.getId())) sb.append(l.getName()).append(',').append(l.getGross()).append(',').append(l.getNet()).append('\n');
        return sb.toString();
    }

    private String expensesCsv() {
        StringBuilder sb = new StringBuilder("userId,cat,amount,status,date\n");
        for (ExpenseClaim e : expenses.findByCompanyIdOrderByAtDesc(access.companyId())) {
            sb.append(e.getUserId()).append(',').append(e.getCat()).append(',').append(e.getAmount()).append(',').append(e.getStatus()).append(',').append(e.getDate()).append('\n');
        }
        return sb.toString();
    }

    private String timesheetCsv(String month) {
        StringBuilder sb = new StringBuilder("userId,week,status,hours\n");
        for (Timesheet t : timesheets.findByCompanyIdAndWeekStart(access.companyId(), LocalDate.now().with(java.time.DayOfWeek.MONDAY))) {
            double hours = 0;
            for (TimesheetLine line : timesheetLines.findByTimesheetId(t.getId())) {
                for (String h : line.getHours().split(",")) try { hours += Double.parseDouble(h.trim()); } catch (Exception ignored) {}
            }
            sb.append(t.getUserId()).append(',').append(t.getWeekStart()).append(',').append(t.getStatus()).append(',').append(hours).append('\n');
        }
        return sb.toString();
    }

    private String assetsCsv() {
        StringBuilder sb = new StringBuilder("name,type,status,assignedTo\n");
        for (Asset a : assets.findByCompanyIdOrderByNameAsc(access.companyId())) {
            sb.append(a.getName()).append(',').append(a.getType()).append(',').append(a.getStatus()).append(',').append(n(a.getAssignedTo())).append('\n');
        }
        return sb.toString();
    }

    private String n(String v) { return v == null ? "" : v; }
}
