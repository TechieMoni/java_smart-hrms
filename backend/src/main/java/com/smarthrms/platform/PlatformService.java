package com.smarthrms.platform;

import com.smarthrms.audit.AuditService;
import com.smarthrms.auth.AuthService;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.common.PermissionCatalog;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.company.Company;
import com.smarthrms.company.CompanyRepository;
import com.smarthrms.leave.LeaveType;
import com.smarthrms.leave.LeaveTypeRepository;
import com.smarthrms.security.Access;
import com.smarthrms.security.CurrentUser;
import com.smarthrms.settings.CompanySettings;
import com.smarthrms.settings.CompanySettingsRepository;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import com.smarthrms.user.Role;
import com.smarthrms.user.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class PlatformService {
    private static final Pattern CODE = Pattern.compile("^[a-z0-9-]+$");
    private static final Pattern EMAIL = Pattern.compile("^\\S+@\\S+\\.\\S+$");
    private final CompanyRepository companies;
    private final AppUserRepository users;
    private final RoleRepository roles;
    private final CompanySettingsRepository settings;
    private final LeaveTypeRepository leaveTypes;
    private final Access access;
    private final AuthService auth;
    private final AuditService audit;
    private final PasswordEncoder encoder;
    private final DisplayIdService displayIds;

    public PlatformService(CompanyRepository companies, AppUserRepository users, RoleRepository roles,
                           CompanySettingsRepository settings, LeaveTypeRepository leaveTypes, Access access,
                           AuthService auth, AuditService audit, PasswordEncoder encoder, DisplayIdService displayIds) {
        this.companies = companies;
        this.users = users;
        this.roles = roles;
        this.settings = settings;
        this.leaveTypes = leaveTypes;
        this.access = access;
        this.auth = auth;
        this.audit = audit;
        this.encoder = encoder;
        this.displayIds = displayIds;
    }

    public List<Map<String, Object>> companies() {
        access.need("companies");
        return companies.findAllByOrderByNameAsc().stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("displayId", displayIds.get(c.getId()));
            m.put("code", c.getCode());
            m.put("name", c.getName());
            m.put("active", c.isActive());
            m.put("userCount", users.countByCompanyId(c.getId()));
            return m;
        }).toList();
    }

    public List<Map<String, Object>> switcher() {
        CurrentUser me = access.me();
        if (!me.superAdmin()) {
            Company c = companies.findById(access.companyId()).orElseThrow(() -> ApiException.notFound("Company not found."));
            return List.of(Map.of("id", c.getId(), "code", c.getCode(), "name", c.getName(), "active", c.isActive()));
        }
        return companies.findAllByOrderByNameAsc().stream()
                .map(c -> Map.<String, Object>of("id", c.getId(), "code", c.getCode(), "name", c.getName(), "active", c.isActive()))
                .toList();
    }

    @Transactional
    public Map<String, Object> addCompany(String name, String code, Map<String, String> admin) {
        access.need("companies");
        code = code == null ? "" : code.trim().toLowerCase();
        if (name == null || name.isBlank() || !CODE.matcher(code).matches()) {
            throw ApiException.badRequest("Enter a name and a code using letters, numbers or hyphens.");
        }
        if ("platform".equals(code) || companies.findByCodeIgnoreCase(code).isPresent()) {
            throw ApiException.conflict("That company code is already taken.");
        }
        String id = Ids.next();
        Company c = new Company();
        c.setId(id);
        c.setCode(code);
        c.setName(name.trim());
        c.setActive(true);
        companies.save(c);
        displayIds.assign("company", DisplayIdService.GLOBAL, id);
        CompanySettings s = new CompanySettings();
        s.setCompanyId(id);
        settings.save(s);
        for (var e : Map.of("Casual", 12, "Sick", 10, "Earned", 18, "Comp-off", 2).entrySet()) {
            LeaveType t = new LeaveType();
            t.setId(Ids.next());
            t.setCompanyId(id);
            t.setName(e.getKey());
            t.setQuota(e.getValue());
            leaveTypes.save(t);
            displayIds.assign("leaveType", id, t.getId());
        }
        createUser(id, admin.get("name"), admin.get("email"), admin.get("password"), "admin", null, null, null, null);
        audit.log("Company added", name.trim());
        return Map.of("id", id, "displayId", displayIds.get(id), "code", code, "name", name.trim(), "active", true);
    }

    @Transactional
    public Map<String, Object> toggleCompany(String id, boolean active) {
        access.need("companies");
        Company c = companies.findById(displayIds.resolve("company", DisplayIdService.GLOBAL, id)).orElseThrow(() -> ApiException.notFound("Company not found."));
        c.setActive(active);
        companies.save(c);
        audit.log(active ? "Company enabled" : "Company disabled", c.getName());
        return Map.of("id", c.getId(), "code", c.getCode(), "name", c.getName(), "active", c.isActive());
    }

    public List<Map<String, Object>> users(String q, String roleId) {
        access.need("users");
        String companyId = access.companyId();
        return users.findByCompanyId(companyId).stream()
                .filter(u -> q == null || q.isBlank() || (u.getName() + " " + u.getEmail() + " " + displayIds.get(u.getId())).toLowerCase().contains(q.toLowerCase()))
                .filter(u -> roleId == null || roleId.isBlank() || roleId.equals(u.getRoleId()))
                .map(u -> auth.userView(u, companyId))
                .toList();
    }

    @Transactional
    public Map<String, Object> addUser(Map<String, Object> body) {
        access.need("users");
        String companyId = access.companyId();
        String roleId = str(body.get("roleId"));
        Role role = access.role(roleId);
        if ("super".equals(roleId) || !access.covers(role.getPermissions())) {
            throw ApiException.forbidden("Your role does not allow this.");
        }
        AppUser u = createUser(companyId, str(body.get("name")), str(body.get("email")), str(body.get("password")),
                roleId, str(body.get("title")), str(body.get("dept")), str(body.get("managerId")), str(body.get("joinDate")));
        audit.log("User created", u.getName() + " (" + role.getName() + ")");
        return auth.userView(u, companyId);
    }

    @Transactional
    public Map<String, Object> patchUser(String id, Map<String, Object> body) {
        access.need("users");
        AppUser u = access.sameCompany(id);
        CurrentUser me = access.me();
        if (u.getId().equals(me.userId())) throw ApiException.badRequest("You cannot change your own login here.");
        Role currentRole = access.role(u.getRoleId());
        if (!access.covers(currentRole.getPermissions())) throw ApiException.forbidden("Your role does not allow this.");
        if (body.containsKey("roleId")) {
            String roleId = str(body.get("roleId"));
            if ("super".equals(roleId)) throw ApiException.forbidden("Your role does not allow this.");
            Role next = access.role(roleId);
            if (!access.covers(next.getPermissions())) throw ApiException.forbidden("Your role does not allow this.");
            u.setRoleId(roleId);
        }
        if (body.containsKey("managerId")) {
            String managerId = blankToNull(str(body.get("managerId")));
            if (managerId != null) managerId = access.sameCompany(managerId).getId();
            assertNoLoop(u.getId(), managerId);
            u.setManagerId(managerId);
        }
        if (body.containsKey("active")) u.setActive(Boolean.TRUE.equals(body.get("active")) || "true".equals(String.valueOf(body.get("active"))));
        users.save(u);
        audit.log("User updated", u.getName());
        return auth.userView(u, access.companyId());
    }

    public List<Map<String, Object>> roles() {
        access.needAny("roles", "users");
        String companyId = access.companyId();
        List<Role> list = new ArrayList<>(roles.findByCompanyIdIsNull());
        list.addAll(roles.findByCompanyId(companyId));
        return list.stream().filter(r -> !"super".equals(r.getId()) || access.me().superAdmin()).map(this::roleView).toList();
    }

    public List<Map<String, String>> permissions() {
        List<Map<String, String>> out = new ArrayList<>();
        for (String key : PermissionCatalog.MENU) out.add(Map.of("key", key, "category", "menu", "label", key));
        for (String key : PermissionCatalog.ACTIONS) out.add(Map.of("key", key, "category", "action", "label", key));
        return out;
    }

    @Transactional
    public Map<String, Object> saveRole(String id, String name, List<String> permissions) {
        access.need("roles");
        String companyId = access.companyId();
        final String roleName = name == null ? "" : name.trim();
        if (roleName.isBlank()) throw ApiException.badRequest("Enter a role name.");
        Set<String> perms = new LinkedHashSet<>(permissions == null ? List.of() : permissions);
        perms.addAll(PermissionCatalog.ALWAYS);
        if (!access.covers(perms)) throw ApiException.forbidden("You cannot grant more access than you hold.");
        boolean clash = roles().stream().anyMatch(r -> !Objects.equals(r.get("id"), id) && roleName.equalsIgnoreCase(String.valueOf(r.get("name"))));
        if (clash) throw ApiException.conflict("A role with that name already exists.");
        Role role;
        if (id == null || id.isBlank()) {
            role = new Role();
            role.setId(Ids.next());
            role.setCompanyId(companyId);
            role.setBuiltIn(false);
        } else {
            role = roles.findById(displayIds.resolve("role", companyId, id)).orElseThrow(() -> ApiException.notFound("Role not found."));
            if (role.isBuiltIn()) throw ApiException.badRequest("Built-in roles cannot be edited.");
            if (!companyId.equals(role.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        }
        role.setName(roleName);
        role.setPermissions(perms);
        roles.save(role);
        if (!role.isBuiltIn()) displayIds.assign("role", companyId, role.getId());
        audit.log("Role saved", roleName);
        return roleView(role);
    }

    @Transactional
    public void deleteRole(String id) {
        access.need("roles");
        Role role = roles.findById(displayIds.resolve("role", access.companyId(), id)).orElseThrow(() -> ApiException.notFound("Role not found."));
        if (role.isBuiltIn() || !access.companyId().equals(role.getCompanyId())) throw ApiException.forbidden("Your role does not allow this.");
        if (!access.covers(role.getPermissions())) throw ApiException.forbidden("Your role does not allow this.");
        if (users.countByRoleId(id) > 0) throw ApiException.badRequest("Move its users to another role first.");
        roles.delete(role);
        audit.log("Role deleted", role.getName());
    }

    public Map<String, Object> settings() {
        String companyId = access.companyId();
        CompanySettings s = settings.findById(companyId).orElseGet(() -> {
            CompanySettings n = new CompanySettings();
            n.setCompanyId(companyId);
            return settings.save(n);
        });
        Map<String, Integer> quotas = new LinkedHashMap<>();
        leaveTypes.findByCompanyId(companyId).forEach(t -> quotas.put(t.getName(), t.getQuota()));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("workStart", s.getWorkStart());
        m.put("workEnd", s.getWorkEnd());
        m.put("graceMinutes", s.getGraceMinutes());
        m.put("weeklyOff", Arrays.stream(s.getWeeklyOff().split(",")).filter(x -> !x.isBlank()).map(Integer::parseInt).toList());
        m.put("quotas", quotas);
        m.put("pfCeiling", s.getPfCeiling());
        m.put("esiLimit", s.getEsiLimit());
        m.put("ptMonthly", s.getPtMonthly());
        return m;
    }

    @Transactional
    public Map<String, Object> saveSettings(Map<String, Object> body) {
        access.need("settings");
        String companyId = access.companyId();
        CompanySettings s = settings.findById(companyId).orElseGet(CompanySettings::new);
        s.setCompanyId(companyId);
        s.setWorkStart(str(body.get("workStart")));
        s.setWorkEnd(str(body.get("workEnd")));
        if (s.getWorkEnd().compareTo(s.getWorkStart()) <= 0) throw ApiException.badRequest("Work end must be after work start.");
        s.setGraceMinutes(num(body.get("graceMinutes")));
        if (s.getGraceMinutes() < 0 || s.getGraceMinutes() > 120) throw ApiException.badRequest("Grace minutes must be between 0 and 120.");
        @SuppressWarnings("unchecked")
        List<Object> off = (List<Object>) body.getOrDefault("weeklyOff", List.of(0, 6));
        if (off.size() > 3) throw ApiException.badRequest("Choose at most 3 weekly off days.");
        s.setWeeklyOff(String.join(",", off.stream().map(String::valueOf).toList()));
        s.setPfCeiling(num(body.get("pfCeiling")));
        s.setEsiLimit(num(body.get("esiLimit")));
        s.setPtMonthly(num(body.get("ptMonthly")));
        if (s.getPfCeiling() <= 0 || s.getEsiLimit() <= 0 || s.getPtMonthly() < 0) throw ApiException.badRequest("Check the statutory amounts.");
        settings.save(s);
        @SuppressWarnings("unchecked")
        Map<String, Object> quotas = (Map<String, Object>) body.get("quotas");
        if (quotas != null) {
            quotas.forEach((name, quota) -> {
                int q = num(quota);
                if (q < 0 || q > 60) throw ApiException.badRequest("Leave quotas must be whole days from 0 to 60.");
                LeaveType t = leaveTypes.findByCompanyIdAndNameIgnoreCase(companyId, name).orElseGet(LeaveType::new);
                if (t.getId() == null) { t.setId(Ids.next()); t.setCompanyId(companyId); t.setName(name); }
                t.setQuota(q);
                leaveTypes.save(t);
                displayIds.assign("leaveType", companyId, t.getId());
            });
        }
        audit.log("Settings updated", "Hours " + s.getWorkStart() + "-" + s.getWorkEnd());
        return settings();
    }

    public AppUser createUser(String companyId, String name, String email, String password, String roleId,
                              String title, String dept, String managerId, String joinDate) {
        name = name == null ? "" : name.trim();
        email = email == null ? "" : email.trim().toLowerCase();
        if (name.isBlank() || !EMAIL.matcher(email).matches()) throw ApiException.badRequest("Enter a name and a valid email.");
        if (password == null || password.length() < 8) throw ApiException.badRequest("Password needs at least 8 characters.");
        if (users.findByCompanyIdAndEmailIgnoreCase(companyId, email).isPresent()) {
            throw ApiException.conflict("That email already exists in this company.");
        }
        AppUser u = new AppUser();
        u.setId(Ids.next());
        u.setCompanyId(companyId);
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRoleId(roleId);
        u.setActive(true);
        u.setStatus("Onboarding");
        u.setTitle(blankToNull(title));
        u.setDept(blankToNull(dept));
        if (managerId != null && !managerId.isBlank()) managerId = access.user(managerId).getId();
        u.setManagerId(blankToNull(managerId));
        if (joinDate != null && !joinDate.isBlank()) u.setJoinDate(java.time.LocalDate.parse(joinDate));
        u.setEmployeeCode(nextCode(companyId));
        users.save(u);
        u.setDisplayId(displayIds.assign("user", companyId, u.getId()));
        users.save(u);
        return u;
    }

    public void assertNoLoop(String userId, String managerId) {
        String m = managerId;
        Set<String> seen = new HashSet<>();
        while (m != null && !m.isBlank()) {
            if (m.equals(userId) || !seen.add(m)) throw ApiException.badRequest("That reporting line would loop back to this person.");
            m = users.findById(m).map(AppUser::getManagerId).orElse(null);
        }
    }

    private String nextCode(String companyId) {
        long n = users.countByCompanyId(companyId) + 1;
        return "E" + String.format("%04d", n);
    }

    private Map<String, Object> roleView(Role r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("name", r.getName());
        m.put("companyId", r.getCompanyId());
        m.put("builtIn", r.isBuiltIn());
        m.put("permissions", List.copyOf(r.getPermissions()));
        return m;
    }

    static String str(Object v) { return v == null ? "" : String.valueOf(v); }
    public static String blankToNull(String v) { return v == null || v.isBlank() ? null : v; }
    static int num(Object v) {
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return 0; }
    }
}
