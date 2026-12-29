package com.smarthrms.employee;

import com.smarthrms.asset.AssetRepository;
import com.smarthrms.audit.AuditLog;
import com.smarthrms.audit.AuditService;
import com.smarthrms.auth.AuthService;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.organization.Department;
import com.smarthrms.organization.DepartmentRepository;
import com.smarthrms.organization.Designation;
import com.smarthrms.organization.DesignationRepository;
import com.smarthrms.platform.PlatformService;
import com.smarthrms.security.Access;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import com.smarthrms.user.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class PeopleService {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 -]{7,15}$");
    private static final Pattern SELF_PHONE = Pattern.compile("^\\+?[0-9 ()-]{8,20}$");
    private final AppUserRepository users;
    private final DepartmentRepository departments;
    private final DesignationRepository designations;
    private final OnboardingTaskRepository onboarding;
    private final OffboardingRepository offboarding;
    private final OffboardingTaskRepository offTasks;
    private final AssetRepository assets;
    private final Access access;
    private final AuthService auth;
    private final PlatformService platform;
    private final AuditService audit;
    private final PasswordEncoder encoder;
    private final DisplayIdService displayIds;

    public PeopleService(AppUserRepository users, DepartmentRepository departments, DesignationRepository designations,
                         OnboardingTaskRepository onboarding, OffboardingRepository offboarding, OffboardingTaskRepository offTasks,
                         AssetRepository assets, Access access, AuthService auth, PlatformService platform,
                         AuditService audit, PasswordEncoder encoder, DisplayIdService displayIds) {
        this.users = users;
        this.departments = departments;
        this.designations = designations;
        this.onboarding = onboarding;
        this.offboarding = offboarding;
        this.offTasks = offTasks;
        this.assets = assets;
        this.access = access;
        this.auth = auth;
        this.platform = platform;
        this.audit = audit;
        this.encoder = encoder;
        this.displayIds = displayIds;
    }

    public List<Map<String, Object>> employees(String q, String status, String dept) {
        // Any signed-in company member can load the company directory. The Angular tenant cache
        // needs names for organization, chat, meetings and approvals. The employees screen still
        // filters by employees.all / manager scope in the UI.
        List<AppUser> list = access.companyUsers();
        return list.stream()
                .filter(u -> q == null || q.isBlank() || (u.getName() + " " + u.getEmail() + " " + n(u.getTitle()) + " " + displayIds.get(u.getId())).toLowerCase().contains(q.toLowerCase()))
                .filter(u -> status == null || status.isBlank() || status.equals(displayStatus(u)))
                .filter(u -> dept == null || dept.isBlank() || dept.equals(u.getDept()))
                .map(this::employeeView)
                .toList();
    }

    public Map<String, Object> employee(String id) {
        access.need("employees");
        AppUser u = access.sameCompany(id);
        if (!access.me().can("employees.all") && !u.getId().equals(access.me().userId())
                && access.scope().stream().noneMatch(x -> x.getId().equals(id))) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> addEmployee(Map<String, Object> body) {
        access.need("employees.manage");
        String roleId = str(body.get("roleId"));
        if (roleId.isBlank()) roleId = "employee";
        Role role = access.role(roleId);
        if ("super".equals(roleId) || !access.covers(role.getPermissions())) throw ApiException.forbidden("Your role does not allow this.");
        ensureOrg(str(body.get("dept")), str(body.get("title")));
        AppUser u = platform.createUser(access.companyId(), str(body.get("name")), str(body.get("email")), str(body.get("password")),
                roleId, str(body.get("title")), str(body.get("dept")), str(body.get("managerId")), str(body.get("joinDate")));
        seedOnboarding(u);
        audit.log("Employee added", u.getName());
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> updateEmployee(String id, Map<String, Object> body) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        Role role = access.role(u.getRoleId());
        if (!access.covers(role.getPermissions())) throw ApiException.forbidden("Your role does not allow this.");
        if (body.containsKey("name")) {
            String name = str(body.get("name")).trim();
            if (name.isBlank()) throw ApiException.badRequest("Name is required.");
            u.setName(name);
        }
        if (body.containsKey("phone")) {
            String phone = str(body.get("phone"));
            if (!phone.isBlank() && !PHONE.matcher(phone).matches()) throw ApiException.badRequest("Enter a valid phone number.");
            u.setPhone(phone);
        }
        if (body.containsKey("title")) u.setTitle(str(body.get("title")));
        if (body.containsKey("dept")) u.setDept(str(body.get("dept")));
        if (body.containsKey("joinDate") && !str(body.get("joinDate")).isBlank()) u.setJoinDate(LocalDate.parse(str(body.get("joinDate"))));
        if (body.containsKey("managerId")) {
            String managerId = PlatformService.blankToNull(str(body.get("managerId")));
            if (managerId != null) managerId = access.sameCompany(managerId).getId();
            platform.assertNoLoop(u.getId(), managerId);
            u.setManagerId(managerId);
        }
        if (body.containsKey("status")) u.setStatus(str(body.get("status")));
        ensureOrg(u.getDept(), u.getTitle());
        users.save(u);
        audit.log("Employee updated", u.getName());
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> importRows(List<Map<String, String>> rows) {
        access.need("employees.manage");
        if (rows == null || rows.isEmpty()) throw ApiException.badRequest("Add at least one row.");
        if (rows.size() > 500) throw ApiException.badRequest("Import is limited to 500 rows.");
        int created = 0;
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            try {
                String roleName = row.getOrDefault("role", "Employee");
                String roleId = switch (roleName.trim().toLowerCase()) {
                    case "company admin", "admin" -> "admin";
                    case "hr manager", "hr" -> "hr";
                    case "manager" -> "manager";
                    default -> "employee";
                };
                String managerId = null;
                String managerEmail = row.get("managerEmail");
                if (managerEmail != null && !managerEmail.isBlank()) {
                    managerId = users.findByCompanyIdAndEmailIgnoreCase(access.companyId(), managerEmail.trim())
                            .map(AppUser::getId).orElse(null);
                }
                Map<String, Object> body = new HashMap<>();
                body.put("name", row.get("name"));
                body.put("email", row.get("email"));
                body.put("password", row.get("password"));
                body.put("roleId", roleId);
                body.put("title", row.get("title"));
                body.put("dept", row.get("dept"));
                body.put("joinDate", row.get("joinDate"));
                body.put("managerId", managerId);
                addEmployee(body);
                created++;
            } catch (Exception e) {
                errors.add("Row " + (i + 1) + ": " + e.getMessage());
            }
        }
        return Map.of("created", created, "errors", errors);
    }

    @Transactional
    public Map<String, Object> setStatus(String id, String status) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        u.setStatus(status);
        users.save(u);
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> setActive(String id, boolean active) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        u.setActive(active);
        if (!active) u.setStatus("Disabled");
        users.save(u);
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> saveOnboarding(String id, List<Boolean> tasks) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        onboarding.deleteByUserId(id);
        for (int i = 0; i < tasks.size(); i++) {
            OnboardingTask t = new OnboardingTask();
            t.setId(Ids.next());
            t.setCompanyId(u.getCompanyId());
            t.setUserId(id);
            t.setTaskIndex(i);
            t.setDone(Boolean.TRUE.equals(tasks.get(i)));
            onboarding.save(t);
        }
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> startOffboarding(String id, String reason, String lastDay) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        LocalDate day = LocalDate.parse(lastDay);
        if (day.isBefore(LocalDate.now())) throw ApiException.badRequest("Last working day cannot be in the past.");
        Offboarding o = new Offboarding();
        o.setUserId(id);
        o.setCompanyId(u.getCompanyId());
        o.setReason(reason);
        o.setLastDay(day);
        o.setCompleted(false);
        offboarding.save(o);
        offTasks.deleteByUserId(id);
        for (int i = 0; i < 5; i++) {
            OffboardingTask t = new OffboardingTask();
            t.setId(Ids.next());
            t.setCompanyId(u.getCompanyId());
            t.setUserId(id);
            t.setTaskIndex(i);
            t.setDone(false);
            offTasks.save(t);
        }
        u.setStatus("Offboarding");
        users.save(u);
        audit.log("Offboarding started", u.getName());
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> saveOffboardingTasks(String id, List<Boolean> tasks) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        offTasks.deleteByUserId(id);
        for (int i = 0; i < tasks.size(); i++) {
            OffboardingTask t = new OffboardingTask();
            t.setId(Ids.next());
            t.setCompanyId(u.getCompanyId());
            t.setUserId(id);
            t.setTaskIndex(i);
            t.setDone(Boolean.TRUE.equals(tasks.get(i)));
            offTasks.save(t);
        }
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> cancelOffboarding(String id) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        offboarding.deleteById(id);
        offTasks.deleteByUserId(id);
        u.setStatus("Active");
        users.save(u);
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> completeOffboarding(String id) {
        access.need("employees.manage");
        AppUser u = access.sameCompany(id);
        Offboarding o = offboarding.findById(id).orElseThrow(() -> ApiException.badRequest("Offboarding has not started."));
        if (offTasks.findByUserIdOrderByTaskIndexAsc(id).stream().anyMatch(t -> !t.isDone())) {
            throw ApiException.badRequest("Finish every exit checklist item first.");
        }
        if (o.getLastDay().isAfter(LocalDate.now())) throw ApiException.badRequest("The last working day has not arrived.");
        if (assets.countByCompanyIdAndAssignedToAndStatus(u.getCompanyId(), id, "Assigned") > 0) {
            throw ApiException.badRequest("Return assigned assets before completing exit.");
        }
        o.setCompleted(true);
        offboarding.save(o);
        u.setActive(false);
        u.setStatus("Disabled");
        users.save(u);
        audit.log("Offboarding completed", u.getName());
        return employeeView(u);
    }

    public Map<String, Object> profile() {
        AppUser u = access.user(access.me().userId());
        return employeeView(u);
    }

    @Transactional
    public Map<String, Object> updateProfile(Map<String, Object> body) {
        AppUser u = access.user(access.me().userId());
        String phone = str(body.get("phone"));
        if (!phone.isBlank() && !SELF_PHONE.matcher(phone).matches()) throw ApiException.badRequest("Enter a valid phone number.");
        u.setPhone(phone);
        u.setLocation(str(body.get("location")));
        u.setBio(str(body.get("bio")));
        users.save(u);
        return employeeView(u);
    }

    @Transactional
    public void changePassword(String current, String next) {
        AppUser u = access.user(access.me().userId());
        if (!encoder.matches(current, u.getPasswordHash())) throw ApiException.badRequest("Current password is incorrect.");
        if (next == null || next.length() < 8) throw ApiException.badRequest("New password needs at least 8 characters.");
        if (next.equals(current)) throw ApiException.badRequest("Choose a password you have not used.");
        u.setPasswordHash(encoder.encode(next));
        users.save(u);
        audit.log("Password changed", "");
    }

    public List<AuditLog> activity() {
        String companyId = access.me().companyId();
        if (companyId == null) return List.of();
        return audit.list(companyId).stream().filter(a -> access.me().userId().equals(a.getUserId())).limit(50).toList();
    }

    public List<Department> departments() {
        return departments.findByCompanyIdOrderByNameAsc(access.companyId());
    }

    public List<Designation> designations() {
        return designations.findByCompanyIdOrderByNameAsc(access.companyId());
    }

    @Transactional
    public Department addDepartment(String name) {
        access.needAny("organization", "employees.manage");
        if (name == null || name.isBlank()) throw ApiException.badRequest("Enter a department name.");
        return departments.findByCompanyIdAndNameIgnoreCase(access.companyId(), name.trim()).orElseGet(() -> {
            Department d = new Department();
            d.setId(Ids.next());
            d.setCompanyId(access.companyId());
            d.setName(name.trim());
            departments.save(d);
            displayIds.assign("department", access.companyId(), d.getId());
            audit.log("Department added", name.trim());
            return d;
        });
    }

    @Transactional
    public Department setHead(String id, String headUserId) {
        access.need("organization");
        Department d = departments.findById(displayIds.resolve("department", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Department not found."));
        if (!access.companyId().equals(d.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        if (headUserId != null && !headUserId.isBlank()) headUserId = access.sameCompany(headUserId).getId();
        d.setHeadUserId(PlatformService.blankToNull(headUserId));
        return departments.save(d);
    }

    @Transactional
    public void deleteDepartment(String id) {
        access.need("organization");
        Department d = departments.findById(displayIds.resolve("department", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Department not found."));
        if (!access.companyId().equals(d.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        departments.delete(d);
        audit.log("Department deleted", d.getName());
    }

    @Transactional
    public Designation addDesignation(String name) {
        access.needAny("organization", "employees.manage");
        if (name == null || name.isBlank()) throw ApiException.badRequest("Enter a designation.");
        return designations.findByCompanyIdAndNameIgnoreCase(access.companyId(), name.trim()).orElseGet(() -> {
            Designation d = new Designation();
            d.setId(Ids.next());
            d.setCompanyId(access.companyId());
            d.setName(name.trim());
            designations.save(d);
            displayIds.assign("designation", access.companyId(), d.getId());
            audit.log("Designation added", name.trim());
            return d;
        });
    }

    @Transactional
    public void deleteDesignation(String id) {
        access.need("organization");
        Designation d = designations.findById(displayIds.resolve("designation", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Designation not found."));
        if (!access.companyId().equals(d.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        designations.delete(d);
    }

    public List<Map<String, Object>> chart() {
        access.need("organization");
        return access.companyUsers().stream().filter(AppUser::isActive).map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("name", u.getName());
            m.put("title", u.getTitle());
            m.put("dept", u.getDept());
            m.put("managerId", u.getManagerId());
            return m;
        }).toList();
    }

    public void ensureOrg(String dept, String title) {
        if (dept != null && !dept.isBlank()) addDepartment(dept);
        if (title != null && !title.isBlank()) addDesignation(title);
    }

    private void seedOnboarding(AppUser u) {
        for (int i = 0; i < 5; i++) {
            OnboardingTask t = new OnboardingTask();
            t.setId(Ids.next());
            t.setCompanyId(u.getCompanyId());
            t.setUserId(u.getId());
            t.setTaskIndex(i);
            t.setDone(false);
            onboarding.save(t);
        }
    }

    private Map<String, Object> employeeView(AppUser u) {
        Map<String, Object> m = new LinkedHashMap<>(auth.userView(u, u.getCompanyId()));
        m.put("password", null);
        m.put("tasks", onboarding.findByUserIdOrderByTaskIndexAsc(u.getId()).stream().map(OnboardingTask::isDone).toList());
        offboarding.findById(u.getId()).ifPresent(o -> {
            Map<String, Object> exit = new LinkedHashMap<>();
            exit.put("reason", o.getReason());
            exit.put("lastDay", o.getLastDay());
            exit.put("completed", o.isCompleted());
            exit.put("tasks", offTasks.findByUserIdOrderByTaskIndexAsc(u.getId()).stream().map(OffboardingTask::isDone).toList());
            m.put("exit", exit);
        });
        m.put("status", displayStatus(u));
        return m;
    }

    private String displayStatus(AppUser u) {
        if (!u.isActive()) return "Disabled";
        return u.getStatus() == null ? "Active" : u.getStatus();
    }

    private String n(String v) { return v == null ? "" : v; }
    private String str(Object v) { return v == null ? "" : String.valueOf(v); }
}
