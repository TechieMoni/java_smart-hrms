package com.smarthrms.attendance;

import com.smarthrms.audit.AuditService;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.leave.LeaveRequest;
import com.smarthrms.leave.LeaveRequestRepository;
import com.smarthrms.leave.LeaveType;
import com.smarthrms.leave.LeaveTypeRepository;
import com.smarthrms.notification.NotifyService;
import com.smarthrms.security.Access;
import com.smarthrms.settings.CompanySettings;
import com.smarthrms.settings.CompanySettingsRepository;
import com.smarthrms.shift.Shift;
import com.smarthrms.shift.ShiftRepository;
import com.smarthrms.shift.ShiftRoster;
import com.smarthrms.shift.ShiftRosterRepository;
import com.smarthrms.timesheet.Project;
import com.smarthrms.timesheet.ProjectRepository;
import com.smarthrms.timesheet.Timesheet;
import com.smarthrms.timesheet.TimesheetLine;
import com.smarthrms.timesheet.TimesheetLineRepository;
import com.smarthrms.timesheet.TimesheetRepository;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
public class TimeService {
    private final AttendanceRecordRepository attendance;
    private final AttendanceRegularizationRepository regs;
    private final LeaveRequestRepository leaves;
    private final LeaveTypeRepository leaveTypes;
    private final CompanySettingsRepository settings;
    private final ShiftRepository shifts;
    private final ShiftRosterRepository roster;
    private final ProjectRepository projects;
    private final TimesheetRepository timesheets;
    private final TimesheetLineRepository lines;
    private final AppUserRepository users;
    private final Access access;
    private final NotifyService notes;
    private final AuditService audit;
    private final DisplayIdService displayIds;

    public TimeService(AttendanceRecordRepository attendance, AttendanceRegularizationRepository regs,
                       LeaveRequestRepository leaves, LeaveTypeRepository leaveTypes, CompanySettingsRepository settings,
                       ShiftRepository shifts, ShiftRosterRepository roster, ProjectRepository projects,
                       TimesheetRepository timesheets, TimesheetLineRepository lines, AppUserRepository users,
                       Access access, NotifyService notes, AuditService audit, DisplayIdService displayIds) {
        this.attendance = attendance;
        this.regs = regs;
        this.leaves = leaves;
        this.leaveTypes = leaveTypes;
        this.settings = settings;
        this.shifts = shifts;
        this.roster = roster;
        this.projects = projects;
        this.timesheets = timesheets;
        this.lines = lines;
        this.users = users;
        this.access = access;
        this.notes = notes;
        this.audit = audit;
        this.displayIds = displayIds;
    }

    public Map<String, Object> today() {
        access.notSuperEmployee();
        String uid = access.me().userId();
        LocalDate d = LocalDate.now();
        AttendanceRecord r = attendance.findByCompanyIdAndUserIdAndWorkDate(access.companyId(), uid, d).orElse(null);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("date", d.toString());
        m.put("in", r == null ? null : r.getPunchIn());
        m.put("out", r == null ? null : r.getPunchOut());
        m.put("status", dayStatus(uid, d));
        return m;
    }

    @Transactional
    public Map<String, Object> checkIn() {
        access.notSuperEmployee();
        String uid = access.me().userId();
        LocalDate d = LocalDate.now();
        AttendanceRecord r = attendance.findByCompanyIdAndUserIdAndWorkDate(access.companyId(), uid, d).orElse(null);
        if (r != null && r.getPunchOut() != null) throw ApiException.badRequest("You have already completed today’s attendance.");
        if (r != null && r.getPunchIn() != null) throw ApiException.badRequest("You have already checked in today.");
        if (onLeave(uid, d)) throw ApiException.badRequest("You are on approved leave today.");
        AppUser u = access.user(uid);
        if (u.getAttendanceStart() == null) {
            u.setAttendanceStart(d);
            users.save(u);
        }
        if (r == null) {
            r = new AttendanceRecord();
            r.setId(Ids.next());
            r.setCompanyId(access.companyId());
            r.setUserId(uid);
            r.setWorkDate(d);
        }
        r.setPunchIn(LocalTime.now().toString().substring(0, 5));
        attendance.save(r);
        return today();
    }

    @Transactional
    public Map<String, Object> checkOut() {
        access.notSuperEmployee();
        AttendanceRecord r = attendance.findByCompanyIdAndUserIdAndWorkDate(access.companyId(), access.me().userId(), LocalDate.now())
                .orElseThrow(() -> ApiException.badRequest("Check in first."));
        if (r.getPunchIn() == null) throw ApiException.badRequest("Check in first.");
        if (r.getPunchOut() != null) throw ApiException.badRequest("You have already checked out today.");
        r.setPunchOut(LocalTime.now().toString().substring(0, 5));
        attendance.save(r);
        return today();
    }

    public Map<String, Object> month(String userId, int year, int month) {
        String uid = userId == null || userId.isBlank() ? access.me().userId() : access.user(userId).getId();
        if (!uid.equals(access.me().userId())) {
            access.needAny("employees", "attendance");
            if (!access.me().can("employees.all") && access.scope().stream().noneMatch(u -> u.getId().equals(uid))) {
                throw ApiException.forbidden("Your role does not allow this.");
            }
        }
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
        List<Map<String, Object>> days = new ArrayList<>();
        int present = 0, late = 0, leave = 0, minutes = 0, workDays = 0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            String status = dayStatus(uid, d);
            AttendanceRecord r = attendance.findByCompanyIdAndUserIdAndWorkDate(access.companyId(), uid, d).orElse(null);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("date", d.toString());
            row.put("status", status);
            row.put("in", r == null ? null : r.getPunchIn());
            row.put("out", r == null ? null : r.getPunchOut());
            days.add(row);
            if ("Present".equals(status) || "Late".equals(status)) { present++; workDays++; }
            if ("Late".equals(status)) late++;
            if ("Leave".equals(status)) leave++;
            if (r != null && r.getPunchIn() != null && r.getPunchOut() != null) minutes += mins(r.getPunchOut()) - mins(r.getPunchIn());
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("present", present);
        summary.put("late", late);
        summary.put("leave", leave);
        summary.put("avgMinutes", workDays == 0 ? 0 : minutes / workDays);
        return Map.of("days", days, "summary", summary);
    }

    public String exportMonth(String userId, int year, int month) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> days = (List<Map<String, Object>>) month(userId, year, month).get("days");
        StringBuilder sb = new StringBuilder("date,status,in,out\n");
        for (Map<String, Object> d : days) {
            sb.append(d.get("date")).append(',').append(d.get("status")).append(',')
                    .append(n(d.get("in"))).append(',').append(n(d.get("out"))).append('\n');
        }
        return sb.toString();
    }

    @Transactional
    public AttendanceRegularization requestReg(Map<String, Object> body) {
        access.notSuperEmployee();
        String category = str(body.get("category"));
        String tin = str(body.get("in"));
        String tout = str(body.get("out"));
        String reason = str(body.get("reason"));
        LocalDate date = LocalDate.parse(str(body.get("date")));
        if (category.isBlank()) throw ApiException.badRequest("Select a regularization category.");
        if (tin.isBlank() || tout.isBlank()) throw ApiException.badRequest("Enter punch-in and punch-out time.");
        if (mins(tout) <= mins(tin)) throw ApiException.badRequest("Punch-out must be after punch-in.");
        if (reason.isBlank()) throw ApiException.badRequest("Please provide a reason for regularization.");
        if (date.isAfter(LocalDate.now())) throw ApiException.badRequest("You cannot regularize a future date.");
        if (regs.findFirstByCompanyIdAndUserIdAndWorkDateAndStatusNot(access.companyId(), access.me().userId(), date, "Rejected").isPresent()) {
            throw ApiException.badRequest("A request for this day already exists.");
        }
        AttendanceRegularization r = new AttendanceRegularization();
        r.setId(Ids.next());
        r.setCompanyId(access.companyId());
        r.setUserId(access.me().userId());
        r.setWorkDate(date);
        r.setCategory(category);
        r.setPunchIn(tin);
        r.setPunchOut(tout);
        r.setReason(reason.trim());
        r.setStatus("Pending");
        regs.save(r);
        displayIds.assign("regularization", access.companyId(), r.getId());
        notifyApprovers(access.me().userId(), access.me().name() + " asked to regularize " + date + ".");
        return r;
    }

    public List<AttendanceRegularization> myRegs() {
        return regs.findByCompanyIdAndUserIdOrderByWorkDateDesc(access.companyId(), access.me().userId());
    }

    public List<AttendanceRegularization> regQueue() {
        access.needAny("approvals", "leave.approve");
        return regs.findByCompanyIdAndStatus(access.companyId(), "Pending").stream()
                .filter(r -> !r.getUserId().equals(access.me().userId()))
                .filter(r -> access.me().can("employees.all") || access.user(r.getUserId()).getManagerId() != null
                        && access.me().userId().equals(access.user(r.getUserId()).getManagerId()))
                .toList();
    }

    @Transactional
    public AttendanceRegularization decideReg(String id, boolean approve) {
        final String resolved = displayIds.resolve("regularization", access.companyId(), id);
        AttendanceRegularization r = regs.findById(resolved).orElseThrow(() -> ApiException.notFound("Request not found."));
        if (!access.companyId().equals(r.getCompanyId()) || !"Pending".equals(r.getStatus())) throw ApiException.badRequest("That request cannot be decided.");
        if (regQueue().stream().noneMatch(x -> x.getId().equals(resolved))) throw ApiException.forbidden("Your role does not allow this.");
        r.setStatus(approve ? "Approved" : "Rejected");
        r.setDecidedBy(access.me().userId());
        regs.save(r);
        if (approve) {
            AttendanceRecord rec = attendance.findByCompanyIdAndUserIdAndWorkDate(r.getCompanyId(), r.getUserId(), r.getWorkDate()).orElseGet(() -> {
                AttendanceRecord n = new AttendanceRecord();
                n.setId(Ids.next());
                n.setCompanyId(r.getCompanyId());
                n.setUserId(r.getUserId());
                n.setWorkDate(r.getWorkDate());
                return n;
            });
            rec.setPunchIn(r.getPunchIn());
            rec.setPunchOut(r.getPunchOut());
            attendance.save(rec);
        }
        notes.push(r.getCompanyId(), r.getUserId(), "Regularization " + r.getStatus().toLowerCase(), r.getWorkDate().toString());
        return r;
    }

    public List<LeaveType> leaveTypeList() {
        return leaveTypes.findByCompanyId(access.companyId());
    }

    public Map<String, Double> balances() {
        Map<String, Double> out = new LinkedHashMap<>();
        int year = LocalDate.now().getYear();
        for (LeaveType t : leaveTypeList()) {
            double used = leaves.findByCompanyIdAndUserIdOrderByFromDateDesc(access.companyId(), access.me().userId()).stream()
                    .filter(l -> t.getName().equals(l.getType()) && l.getFromDate().getYear() == year)
                    .filter(l -> "Approved".equals(l.getStatus()) || "Pending".equals(l.getStatus()))
                    .mapToDouble(LeaveRequest::getDays).sum();
            out.put(t.getName(), t.getQuota() - used);
        }
        return out;
    }

    @Transactional
    public LeaveRequest applyLeave(Map<String, Object> body) {
        access.notSuperEmployee();
        String type = str(body.get("type"));
        LocalDate from = LocalDate.parse(str(body.get("from")));
        LocalDate to = LocalDate.parse(str(body.get("to")));
        String reason = str(body.get("reason"));
        String halfDay = str(body.get("halfDay"));
        if (leaveTypes.findByCompanyIdAndNameIgnoreCase(access.companyId(), type).isEmpty() || reason.isBlank()) {
            throw ApiException.badRequest("Fill in the type, both dates and a reason.");
        }
        if (from.isBefore(LocalDate.now())) throw ApiException.badRequest("Leave cannot start in the past.");
        if (to.isBefore(from)) throw ApiException.badRequest("The end date is before the start date.");
        if (from.getYear() != to.getYear()) throw ApiException.badRequest("Apply separately for each calendar year.");
        boolean overlap = leaves.findByCompanyIdAndUserIdOrderByFromDateDesc(access.companyId(), access.me().userId()).stream()
                .anyMatch(l -> ("Pending".equals(l.getStatus()) || "Approved".equals(l.getStatus()))
                        && !from.isAfter(l.getToDate()) && !to.isBefore(l.getFromDate()));
        if (overlap) throw ApiException.badRequest("You already have leave on these dates.");
        double days = 0;
        Set<Integer> weeklyOff = weeklyOff();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (!weeklyOff.contains(d.getDayOfWeek().getValue() % 7)) days++;
        }
        if (!halfDay.isBlank() && !from.equals(to)) throw ApiException.badRequest("Half-day leave must be a single date.");
        if (!halfDay.isBlank() && days > 0) days = 0.5;
        if (days == 0) throw ApiException.badRequest("Those dates are all weekend days.");
        if (days > balances().getOrDefault(type, 0d)) throw ApiException.badRequest("Not enough " + type + " leave left.");
        LeaveRequest l = new LeaveRequest();
        l.setId(Ids.next());
        l.setCompanyId(access.companyId());
        l.setUserId(access.me().userId());
        l.setType(type);
        l.setFromDate(from);
        l.setToDate(to);
        l.setDays(days);
        l.setHalfDay(halfDay.isBlank() ? null : halfDay);
        l.setReason(reason.trim());
        l.setStatus("Pending");
        leaves.save(l);
        displayIds.assign("leave", access.companyId(), l.getId());
        notifyApprovers(access.me().userId(), access.me().name() + " requested " + days + " day(s) of " + type + " leave.");
        audit.log("Leave applied", type + " " + from + " to " + to);
        return l;
    }

    public List<LeaveRequest> myLeave(String status) {
        return leaves.findByCompanyIdAndUserIdOrderByFromDateDesc(access.companyId(), access.me().userId()).stream()
                .filter(l -> status == null || status.isBlank() || "All".equals(status) || status.equals(l.getStatus()))
                .toList();
    }

    @Transactional
    public LeaveRequest cancelLeave(String id) {
        id = displayIds.resolve("leave", access.companyId(), id);
        LeaveRequest l = leaves.findById(id).orElseThrow(() -> ApiException.notFound("Leave not found."));
        if (!l.getUserId().equals(access.me().userId()) || !"Pending".equals(l.getStatus())) {
            throw ApiException.badRequest("Only a pending request can be cancelled.");
        }
        l.setStatus("Cancelled");
        return leaves.save(l);
    }

    public List<LeaveRequest> leaveQueue() {
        access.need("leave.approve");
        return leaves.findByCompanyIdAndStatus(access.companyId(), "Pending").stream()
                .filter(l -> !l.getUserId().equals(access.me().userId()))
                .filter(l -> access.me().can("employees.all") || access.me().userId().equals(access.user(l.getUserId()).getManagerId()))
                .toList();
    }

    @Transactional
    public LeaveRequest decideLeave(String id, boolean approve) {
        final String resolved = displayIds.resolve("leave", access.companyId(), id);
        LeaveRequest l = leaves.findById(resolved).orElseThrow(() -> ApiException.notFound("Leave not found."));
        if (leaveQueue().stream().noneMatch(x -> x.getId().equals(resolved))) throw ApiException.forbidden("Your role does not allow this.");
        l.setStatus(approve ? "Approved" : "Rejected");
        l.setDecidedBy(access.me().userId());
        leaves.save(l);
        notes.push(l.getCompanyId(), l.getUserId(), "Your " + l.getType() + " leave was " + l.getStatus().toLowerCase() + ".", "/leave");
        return l;
    }

    public List<LeaveRequest> leaveCalendar(LocalDate from, LocalDate to) {
        return leaves.findByCompanyIdAndFromDateLessThanEqualAndToDateGreaterThanEqual(access.companyId(), to, from).stream()
                .filter(l -> "Approved".equals(l.getStatus()) || "Pending".equals(l.getStatus()))
                .toList();
    }

    public List<Shift> shiftList() {
        access.need("shifts");
        return shifts.findByCompanyIdOrderByNameAsc(access.companyId());
    }

    @Transactional
    public Shift saveShift(String id, Map<String, Object> body) {
        access.need("shifts");
        Shift s = id == null ? new Shift() : shifts.findById(displayIds.resolve("shift", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Shift not found."));
        if (s.getId() == null) { s.setId(Ids.next()); s.setCompanyId(access.companyId()); }
        if (!access.companyId().equals(s.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        s.setName(str(body.get("name")));
        s.setStartTime(str(body.getOrDefault("start", body.get("startTime"))));
        s.setEndTime(str(body.getOrDefault("end", body.get("endTime"))));
        if (s.getName().isBlank()) throw ApiException.badRequest("Enter a shift name.");
        Shift saved = shifts.save(s);
        displayIds.assign("shift", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteShift(String id) {
        access.need("shifts");
        id = displayIds.resolve("shift", access.companyId(), id);
        if (roster.countByShiftId(id) > 0) throw ApiException.badRequest("This shift is used on the roster.");
        Shift s = shifts.findById(id).orElseThrow(() -> ApiException.notFound("Shift not found."));
        if (!access.companyId().equals(s.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        shifts.delete(s);
    }

    public List<ShiftRoster> rosterWeek(LocalDate weekStart) {
        access.need("shifts");
        return roster.findByCompanyIdAndWorkDateBetween(access.companyId(), weekStart, weekStart.plusDays(6));
    }

    @Transactional
    public ShiftRoster putRoster(String userId, LocalDate date, String shiftId) {
        access.need("shifts");
        final String resolvedUser = access.sameCompany(userId).getId();
        if (shiftId != null && !shiftId.isBlank()) shiftId = displayIds.resolve("shift", access.companyId(), shiftId);
        ShiftRoster row = roster.findByCompanyIdAndUserIdAndWorkDate(access.companyId(), resolvedUser, date).orElseGet(() -> {
            ShiftRoster n = new ShiftRoster();
            n.setId(Ids.next());
            n.setCompanyId(access.companyId());
            n.setUserId(resolvedUser);
            n.setWorkDate(date);
            return n;
        });
        if (shiftId == null || shiftId.isBlank()) {
            roster.delete(row);
            return row;
        }
        row.setShiftId(shiftId);
        return roster.save(row);
    }

    @Transactional
    public void fillRoster(LocalDate weekStart, String shiftId) {
        access.need("shifts");
        List<AppUser> people = new ArrayList<>(access.scope());
        users.findById(access.me().userId()).ifPresent(people::add);
        for (AppUser u : people) {
            for (int i = 0; i < 7; i++) {
                LocalDate d = weekStart.plusDays(i);
                if (weeklyOff().contains(d.getDayOfWeek().getValue() % 7)) continue;
                putRoster(u.getId(), d, shiftId);
            }
        }
    }

    @Transactional
    public void copyLastWeek(LocalDate weekStart) {
        access.need("shifts");
        LocalDate prev = weekStart.minusWeeks(1);
        for (ShiftRoster old : roster.findByCompanyIdAndWorkDateBetween(access.companyId(), prev, prev.plusDays(6))) {
            putRoster(old.getUserId(), old.getWorkDate().plusWeeks(1), old.getShiftId());
        }
    }

    public List<Project> projectList() {
        return projects.findByCompanyIdOrderByNameAsc(access.companyId());
    }

    @Transactional
    public Project addProject(Map<String, Object> body) {
        access.needAny("timesheets", "employees.manage");
        Project p = new Project();
        p.setId(Ids.next());
        p.setCompanyId(access.companyId());
        p.setCode(str(body.get("code")));
        p.setName(str(body.get("name")));
        p.setBillable(!Boolean.FALSE.equals(body.get("billable")));
        p.setActive(true);
        if (p.getCode().isBlank() || p.getName().isBlank()) throw ApiException.badRequest("Enter a project code and name.");
        Project saved = projects.save(p);
        displayIds.assign("project", access.companyId(), saved.getId());
        return saved;
    }

    @Transactional
    public Project setProjectActive(String id, boolean active) {
        Project p = projects.findById(displayIds.resolve("project", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Project not found."));
        if (!access.companyId().equals(p.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        p.setActive(active);
        return projects.save(p);
    }

    public Map<String, Object> timesheet(LocalDate week) {
        Timesheet t = timesheets.findByCompanyIdAndUserIdAndWeekStart(access.companyId(), access.me().userId(), week).orElse(null);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("weekStart", week.toString());
        m.put("status", t == null ? "Draft" : t.getStatus());
        m.put("reason", t == null ? null : t.getReason());
        m.put("lines", t == null ? List.of() : lines.findByTimesheetId(t.getId()));
        return m;
    }

    @Transactional
    public Map<String, Object> saveTimesheet(LocalDate week, List<Map<String, Object>> lineBodies, boolean submit) {
        access.notSuperEmployee();
        Timesheet t = timesheets.findByCompanyIdAndUserIdAndWeekStart(access.companyId(), access.me().userId(), week).orElseGet(() -> {
            Timesheet n = new Timesheet();
            n.setId(Ids.next());
            n.setCompanyId(access.companyId());
            n.setUserId(access.me().userId());
            n.setWeekStart(week);
            n.setStatus("Draft");
            return n;
        });
        if (!"Draft".equals(t.getStatus()) && !"Rejected".equals(t.getStatus())) throw ApiException.badRequest("This week is locked.");
        timesheets.save(t);
        displayIds.assign("timesheet", access.companyId(), t.getId());
        lines.deleteByTimesheetId(t.getId());
        if (lineBodies != null) {
            for (Map<String, Object> body : lineBodies) {
                TimesheetLine line = new TimesheetLine();
                line.setId(Ids.next());
                line.setTimesheetId(t.getId());
                line.setProjectId(str(body.get("projectId")));
                line.setHours(str(body.get("hours")));
                line.setNote(str(body.get("note")));
                lines.save(line);
            }
        }
        t.setStatus(submit ? "Submitted" : "Draft");
        timesheets.save(t);
        if (submit) notifyApprovers(access.me().userId(), access.me().name() + " submitted a timesheet.");
        audit.log(submit ? "Timesheet submitted" : "Timesheet saved", week.toString());
        return timesheet(week);
    }

    public List<Map<String, Object>> timesheetQueue() {
        access.need("approvals");
        return timesheets.findByCompanyIdAndStatus(access.companyId(), "Submitted").stream()
                .filter(t -> !t.getUserId().equals(access.me().userId()))
                .filter(t -> access.me().can("employees.all") || access.me().userId().equals(access.user(t.getUserId()).getManagerId()))
                .map(t -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", t.getId());
                    m.put("userId", t.getUserId());
                    m.put("weekStart", t.getWeekStart());
                    m.put("status", t.getStatus());
                    m.put("name", access.user(t.getUserId()).getName());
                    return m;
                }).toList();
    }

    @Transactional
    public Timesheet decideTimesheet(String userId, LocalDate week, boolean approve, String reason) {
        final String resolvedUser = access.user(userId).getId();
        Timesheet t = timesheets.findByCompanyIdAndUserIdAndWeekStart(access.companyId(), resolvedUser, week)
                .orElseThrow(() -> ApiException.notFound("Timesheet not found."));
        if (!"Submitted".equals(t.getStatus())) throw ApiException.badRequest("Only a submitted timesheet can be decided.");
        if (timesheetQueue().stream().noneMatch(x -> resolvedUser.equals(x.get("userId")) && week.equals(x.get("weekStart")))) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        t.setStatus(approve ? "Approved" : "Rejected");
        t.setReason(reason);
        t.setDecidedBy(access.me().userId());
        timesheets.save(t);
        notes.push(t.getCompanyId(), resolvedUser, "Your timesheet was " + t.getStatus().toLowerCase() + ".", "/timesheets");
        return t;
    }

    public List<Map<String, Object>> approvals(String kind) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (kind == null || kind.isBlank() || "leave".equals(kind)) {
            if (access.me().can("leave.approve")) {
                leaveQueue().forEach(l -> out.add(item("leave", l.getId(), l.getUserId(), l.getType() + " " + l.getFromDate() + " to " + l.getToDate())));
            }
        }
        if (kind == null || kind.isBlank() || "regularization".equals(kind)) {
            try { regQueue().forEach(r -> out.add(item("regularization", r.getId(), r.getUserId(), r.getCategory() + " " + r.getWorkDate()))); } catch (Exception ignored) {}
        }
        if (kind == null || kind.isBlank() || "timesheet".equals(kind)) {
            try { timesheetQueue().forEach(t -> out.add(item("timesheet", String.valueOf(t.get("id")), String.valueOf(t.get("userId")), "Week " + t.get("weekStart")))); } catch (Exception ignored) {}
        }
        return out;
    }

    public String dayStatus(String uid, LocalDate date) {
        AppUser u = access.user(uid);
        LocalDate start = u.getAttendanceStart() != null ? u.getAttendanceStart() : (u.getJoinDate() != null ? u.getJoinDate() : LocalDate.now());
        if (date.isBefore(start)) return "";
        AttendanceRecord r = attendance.findByCompanyIdAndUserIdAndWorkDate(u.getCompanyId(), uid, date).orElse(null);
        LocalDate today = LocalDate.now();
        if (r != null && r.getPunchIn() != null && (r.getPunchOut() != null || date.equals(today))) {
            return mins(r.getPunchIn()) > mins(shiftStart(uid, date)) + settings().getGraceMinutes() ? "Late" : "Present";
        }
        if (onLeave(uid, date)) return "Leave";
        boolean rostered = roster.findByCompanyIdAndUserIdAndWorkDate(u.getCompanyId(), uid, date).isPresent();
        if (weeklyOff().contains(date.getDayOfWeek().getValue() % 7) && !rostered) return "Weekend";
        if (date.isAfter(today) || date.equals(today)) return "Scheduled";
        return "Absent";
    }

    public boolean onLeave(String uid, LocalDate date) {
        return leaves.findByCompanyIdAndUserIdOrderByFromDateDesc(access.companyId(), uid).stream()
                .anyMatch(l -> "Approved".equals(l.getStatus()) && !date.isBefore(l.getFromDate()) && !date.isAfter(l.getToDate()));
    }

    private String shiftStart(String uid, LocalDate date) {
        return roster.findByCompanyIdAndUserIdAndWorkDate(access.companyId(), uid, date)
                .flatMap(r -> shifts.findById(r.getShiftId()))
                .map(Shift::getStartTime)
                .orElse(settings().getWorkStart());
    }

    private CompanySettings settings() {
        return settings.findById(access.companyId()).orElseGet(CompanySettings::new);
    }

    private Set<Integer> weeklyOff() {
        Set<Integer> set = new HashSet<>();
        for (String p : settings().getWeeklyOff().split(",")) if (!p.isBlank()) set.add(Integer.parseInt(p.trim()));
        return set;
    }

    private void notifyApprovers(String userId, String message) {
        AppUser u = access.user(userId);
        if (u.getManagerId() != null) {
            notes.push(u.getCompanyId(), u.getManagerId(), message, "/approvals");
            return;
        }
        users.findByCompanyId(u.getCompanyId()).stream()
                .filter(AppUser::isActive)
                .filter(x -> !x.getId().equals(userId) && ("admin".equals(x.getRoleId()) || "hr".equals(x.getRoleId())))
                .forEach(x -> notes.push(u.getCompanyId(), x.getId(), message, "/approvals"));
    }

    private Map<String, Object> item(String kind, String id, String userId, String title) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kind", kind);
        m.put("id", id);
        m.put("userId", userId);
        m.put("name", access.user(userId).getName());
        m.put("title", title);
        return m;
    }

    private int mins(String t) { return Integer.parseInt(t.substring(0, 2)) * 60 + Integer.parseInt(t.substring(3, 5)); }
    private String str(Object v) { return v == null ? "" : String.valueOf(v); }
    private String n(Object v) { return v == null ? "" : String.valueOf(v); }
}
