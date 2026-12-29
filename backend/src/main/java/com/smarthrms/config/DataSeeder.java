package com.smarthrms.config;

import com.smarthrms.common.Ids;
import com.smarthrms.common.PermissionCatalog;
import com.smarthrms.company.Company;
import com.smarthrms.company.CompanyRepository;
import com.smarthrms.leave.LeaveType;
import com.smarthrms.leave.LeaveTypeRepository;
import com.smarthrms.organization.Department;
import com.smarthrms.organization.DepartmentRepository;
import com.smarthrms.organization.Designation;
import com.smarthrms.organization.DesignationRepository;
import com.smarthrms.payroll.SalaryStructure;
import com.smarthrms.payroll.SalaryStructureRepository;
import com.smarthrms.settings.CompanySettings;
import com.smarthrms.settings.CompanySettingsRepository;
import com.smarthrms.shift.Shift;
import com.smarthrms.shift.ShiftRepository;
import com.smarthrms.timesheet.Project;
import com.smarthrms.timesheet.ProjectRepository;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import com.smarthrms.user.Permission;
import com.smarthrms.user.PermissionRepository;
import com.smarthrms.user.Role;
import com.smarthrms.user.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Component
@Order(50)
public class DataSeeder implements CommandLineRunner {
    private final PermissionRepository permissions;
    private final RoleRepository roles;
    private final CompanyRepository companies;
    private final AppUserRepository users;
    private final CompanySettingsRepository settings;
    private final LeaveTypeRepository leaveTypes;
    private final DepartmentRepository departments;
    private final DesignationRepository designations;
    private final ShiftRepository shifts;
    private final ProjectRepository projects;
    private final SalaryStructureRepository salaries;
    private final PasswordEncoder encoder;

    public DataSeeder(PermissionRepository permissions, RoleRepository roles, CompanyRepository companies,
                      AppUserRepository users, CompanySettingsRepository settings, LeaveTypeRepository leaveTypes,
                      DepartmentRepository departments, DesignationRepository designations, ShiftRepository shifts,
                      ProjectRepository projects, SalaryStructureRepository salaries, PasswordEncoder encoder) {
        this.permissions = permissions;
        this.roles = roles;
        this.companies = companies;
        this.users = users;
        this.settings = settings;
        this.leaveTypes = leaveTypes;
        this.departments = departments;
        this.designations = designations;
        this.shifts = shifts;
        this.projects = projects;
        this.salaries = salaries;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedPermissions();
        seedSystemRoles();
        if (users.count() > 0) return;
        seedUser(null, "u0", "Platform Owner", "super@smarthrms.com", "Super@123", "super", null, "Active", "PLT-0001");
        seedCompany("c1", "acme-india", "Acme India", "acme.com");
        seedCompany("c2", "globex", "Globex", "globex.com");
    }

    private void seedPermissions() {
        for (String key : PermissionCatalog.all()) {
            if (permissions.existsById(key)) continue;
            Permission p = new Permission();
            p.setKey(key);
            p.setLabel(key);
            p.setCategory(PermissionCatalog.ACTIONS.contains(key) ? "action" : "menu");
            permissions.save(p);
        }
    }

    private void seedSystemRoles() {
        saveRole("super", null, "Super Admin", PermissionCatalog.superAdmin());
        saveRole("admin", null, "Company Admin", PermissionCatalog.companyAdmin());
        saveRole("hr", null, "HR Manager", PermissionCatalog.hr());
        saveRole("manager", null, "Manager", PermissionCatalog.manager());
        saveRole("employee", null, "Employee", PermissionCatalog.employee());
    }

    private void saveRole(String id, String companyId, String name, java.util.Set<String> perms) {
        Role role = roles.findById(id).orElseGet(Role::new);
        role.setId(id);
        role.setCompanyId(companyId);
        role.setName(name);
        role.setBuiltIn(true);
        role.setPermissions(new LinkedHashSet<>(perms));
        roles.save(role);
    }

    private void seedCompany(String id, String code, String name, String domain) {
        Company c = new Company();
        c.setId(id);
        c.setCode(code);
        c.setName(name);
        c.setActive(true);
        companies.save(c);
        CompanySettings s = new CompanySettings();
        s.setCompanyId(id);
        settings.save(s);
        Map<String, Integer> quotas = Map.of("Casual", 12, "Sick", 10, "Earned", 18, "Comp-off", 2);
        quotas.forEach((n, q) -> {
            LeaveType t = new LeaveType();
            t.setId(Ids.next());
            t.setCompanyId(id);
            t.setName(n);
            t.setQuota(q);
            leaveTypes.save(t);
        });
        for (String dept : List.of("Engineering", "Human Resources", "Finance", "Operations")) {
            Department d = new Department();
            d.setId(Ids.next());
            d.setCompanyId(id);
            d.setName(dept);
            departments.save(d);
        }
        for (String title : List.of("Company Admin", "HR Manager", "Engineering Manager", "Software Engineer")) {
            Designation d = new Designation();
            d.setId(Ids.next());
            d.setCompanyId(id);
            d.setName(title);
            designations.save(d);
        }
        seedShift(id, "Morning", "09:00", "18:00");
        seedShift(id, "Evening", "14:00", "23:00");
        seedShift(id, "Night", "22:00", "07:00");
        Project p = new Project();
        p.setId(Ids.next());
        p.setCompanyId(id);
        p.setCode("GEN");
        p.setName("General");
        p.setBillable(true);
        p.setActive(true);
        projects.save(p);
        seedUser(id, id + "-admin", "Anita Admin", "admin@" + domain, "Admin@123", "admin", null, "Active", id.toUpperCase() + "-A");
        seedUser(id, id + "-hr", "Hari HR", "hr@" + domain, "Hr@12345", "hr", null, "Active", id.toUpperCase() + "-H");
        seedUser(id, id + "-manager", "Meena Manager", "manager@" + domain, "Manager@123", "manager", null, "Active", id.toUpperCase() + "-M");
        seedUser(id, id + "-employee", "Esha Employee", "employee@" + domain, "Employee@123", "employee", id + "-manager", "Active", id.toUpperCase() + "-E");
        salary(id + "-admin", id, 80000, 32000, 10000, 8000);
        salary(id + "-hr", id, 60000, 24000, 8000, 5000);
        salary(id + "-manager", id, 70000, 28000, 9000, 6000);
        salary(id + "-employee", id, 40000, 16000, 5000, 2000);
    }

    private void seedShift(String companyId, String name, String start, String end) {
        Shift s = new Shift();
        s.setId(Ids.next());
        s.setCompanyId(companyId);
        s.setName(name);
        s.setStartTime(start);
        s.setEndTime(end);
        shifts.save(s);
    }

    private void seedUser(String companyId, String id, String name, String email, String password, String roleId,
                          String managerId, String status, String code) {
        AppUser u = new AppUser();
        u.setId(id);
        u.setCompanyId(companyId);
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRoleId(roleId);
        u.setActive(true);
        u.setStatus(status);
        u.setManagerId(managerId);
        u.setEmployeeCode(code);
        u.setJoinDate(LocalDate.now().minusMonths(8));
        u.setAttendanceStart(LocalDate.now().minusMonths(1));
        if ("admin".equals(roleId)) { u.setTitle("Company Admin"); u.setDept("Operations"); }
        if ("hr".equals(roleId)) { u.setTitle("HR Manager"); u.setDept("Human Resources"); }
        if ("manager".equals(roleId)) { u.setTitle("Engineering Manager"); u.setDept("Engineering"); }
        if ("employee".equals(roleId)) { u.setTitle("Software Engineer"); u.setDept("Engineering"); }
        users.save(u);
    }

    private void salary(String userId, String companyId, int basic, int hra, int other, int tds) {
        SalaryStructure s = new SalaryStructure();
        s.setUserId(userId);
        s.setCompanyId(companyId);
        s.setBasic(basic);
        s.setHra(hra);
        s.setOther(other);
        s.setTds(tds);
        salaries.save(s);
    }
}
