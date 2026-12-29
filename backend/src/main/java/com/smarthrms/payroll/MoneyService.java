package com.smarthrms.payroll;

import com.smarthrms.attendance.TimeService;
import com.smarthrms.audit.AuditService;
import com.smarthrms.common.ApiException;
import com.smarthrms.common.Ids;
import com.smarthrms.display.DisplayIdService;
import com.smarthrms.declaration.TaxDeclaration;
import com.smarthrms.declaration.TaxDeclarationRepository;
import com.smarthrms.expense.ExpenseClaim;
import com.smarthrms.expense.ExpenseClaimRepository;
import com.smarthrms.notification.NotifyService;
import com.smarthrms.security.Access;
import com.smarthrms.settings.CompanySettings;
import com.smarthrms.settings.CompanySettingsRepository;
import com.smarthrms.user.AppUser;
import com.smarthrms.user.AppUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class MoneyService {
    private final SalaryStructureRepository salaries;
    private final PayrollRunRepository runs;
    private final PayrollLineRepository lines;
    private final PayrollAdjustmentRepository adjustments;
    private final ExpenseClaimRepository expenses;
    private final TaxDeclarationRepository declarations;
    private final CompanySettingsRepository settings;
    private final AppUserRepository users;
    private final Access access;
    private final TimeService time;
    private final NotifyService notes;
    private final AuditService audit;
    private final DisplayIdService displayIds;

    public MoneyService(SalaryStructureRepository salaries, PayrollRunRepository runs, PayrollLineRepository lines,
                        PayrollAdjustmentRepository adjustments, ExpenseClaimRepository expenses,
                        TaxDeclarationRepository declarations, CompanySettingsRepository settings, AppUserRepository users,
                        Access access, TimeService time, NotifyService notes, AuditService audit, DisplayIdService displayIds) {
        this.salaries = salaries;
        this.runs = runs;
        this.lines = lines;
        this.adjustments = adjustments;
        this.expenses = expenses;
        this.declarations = declarations;
        this.settings = settings;
        this.users = users;
        this.access = access;
        this.time = time;
        this.notes = notes;
        this.audit = audit;
        this.displayIds = displayIds;
    }

    public List<SalaryStructure> salaryList() {
        access.need("payroll.manage");
        return salaries.findByCompanyId(access.companyId());
    }

    @Transactional
    public SalaryStructure saveSalary(String userId, Map<String, Object> body) {
        access.need("payroll.manage");
        userId = access.sameCompany(userId).getId();
        int basic = num(body.get("basic"));
        if (basic <= 0) throw ApiException.badRequest("Basic pay must be more than 0.");
        SalaryStructure s = salaries.findById(userId).orElseGet(SalaryStructure::new);
        s.setUserId(userId);
        s.setCompanyId(access.companyId());
        s.setBasic(basic);
        s.setHra(num(body.get("hra")));
        s.setOther(num(body.get("other")));
        s.setTds(num(body.get("tds")));
        if (s.getHra() < 0 || s.getOther() < 0 || s.getTds() < 0) throw ApiException.badRequest("Amounts cannot be negative or blank.");
        salaries.save(s);
        audit.log("Salary structure changed", access.user(userId).getName());
        return s;
    }

    public Map<String, Object> run(String month) {
        access.need("payroll.manage");
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), month).orElse(null);
        if (run == null) return Map.of("month", month, "status", "Not run", "lines", List.of());
        return runView(run);
    }

    public List<Map<String, Object>> history() {
        access.need("payroll.manage");
        return runs.findByCompanyIdOrderByMonthDesc(access.companyId()).stream().map(r -> {
            List<PayrollLine> ls = lines.findByRunId(r.getId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("month", r.getMonth());
            m.put("status", r.getStatus());
            m.put("count", ls.size());
            m.put("net", ls.stream().mapToInt(PayrollLine::getNet).sum());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> prepare(String month) {
        access.need("payroll.manage");
        if (month.compareTo(YearMonth.now().toString()) > 0) throw ApiException.badRequest("You cannot run payroll for a future month.");
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), month).orElseGet(() -> {
            PayrollRun n = new PayrollRun();
            n.setId(Ids.next());
            n.setCompanyId(access.companyId());
            n.setMonth(month);
            PayrollRun saved = runs.save(n);
            displayIds.assign("payroll", access.companyId(), saved.getId());
            return saved;
        });
        if (!"Draft".equals(run.getStatus()) && run.getStatus() != null && !"Not run".equals(run.getStatus())) {
            if (!"Draft".equals(run.getStatus())) throw ApiException.badRequest(month + " is " + run.getStatus().toLowerCase() + " and locked.");
        }
        List<AppUser> people = users.findByCompanyId(access.companyId()).stream().filter(AppUser::isActive)
                .filter(u -> salaries.findById(u.getId()).isPresent()).toList();
        if (people.isEmpty()) throw ApiException.badRequest("Set salary structures first (Salaries tab).");
        CompanySettings cfg = settings.findById(access.companyId()).orElseGet(CompanySettings::new);
        YearMonth ym = YearMonth.parse(month);
        int work = 0;
        Map<String, Integer> absent = new HashMap<>();
        Set<Integer> off = new HashSet<>();
        for (String p : cfg.getWeeklyOff().split(",")) if (!p.isBlank()) off.add(Integer.parseInt(p.trim()));
        LocalDate today = LocalDate.now();
        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            LocalDate date = ym.atDay(d);
            if (off.contains(date.getDayOfWeek().getValue() % 7)) continue;
            work++;
            if (date.isBefore(today)) {
                for (AppUser u : people) {
                    if ("Absent".equals(time.dayStatus(u.getId(), date))) absent.merge(u.getId(), 1, Integer::sum);
                }
            }
        }
        run.setStatus("Draft");
        run.setPreparedBy(access.me().userId());
        run.setApprovedBy(null);
        runs.save(run);
        lines.deleteByRunId(run.getId());
        int workDays = Math.max(1, work);
        for (AppUser u : people) {
            SalaryStructure s = salaries.findById(u.getId()).orElseThrow();
            int gross = s.getBasic() + s.getHra() + s.getOther();
            int pf = (int) Math.round(Math.min(s.getBasic(), cfg.getPfCeiling()) * 0.12);
            int esi = gross <= cfg.getEsiLimit() ? (int) Math.round(gross * 0.0075) : 0;
            int pt = gross > cfg.getEsiLimit() ? cfg.getPtMonthly() : 0;
            PayrollAdjustment adj = adjustments.findByCompanyIdAndMonthAndUserId(access.companyId(), month, u.getId()).orElse(null);
            int bonus = adj == null ? 0 : adj.getBonus();
            int ded = adj == null ? 0 : adj.getDed();
            String note = adj == null ? "" : adj.getNote();
            int lopDays = absent.getOrDefault(u.getId(), 0);
            int lopAmt = (int) Math.round(gross * lopDays / (double) workDays);
            int reimb = (int) Math.round(expenses.findByCompanyIdAndUserIdOrderByAtDesc(access.companyId(), u.getId()).stream()
                    .filter(e -> "Approved".equals(e.getStatus())).mapToDouble(ExpenseClaim::getAmount).sum());
            PayrollLine line = new PayrollLine();
            line.setId(Ids.next());
            line.setRunId(run.getId());
            line.setCompanyId(access.companyId());
            line.setUserId(u.getId());
            line.setName(u.getName());
            line.setTitle(u.getTitle());
            line.setDept(u.getDept());
            line.setBasic(s.getBasic());
            line.setHra(s.getHra());
            line.setOther(s.getOther());
            line.setGross(gross);
            line.setBonus(bonus);
            line.setOtherDed(ded);
            line.setAdjNote(note);
            line.setReimb(reimb);
            line.setLopDays(lopDays);
            line.setLopAmt(lopAmt);
            line.setPf(pf);
            line.setEsi(esi);
            line.setPt(pt);
            line.setTds(s.getTds());
            line.setNet(gross + bonus - lopAmt - pf - esi - pt - s.getTds() - ded + reimb);
            line.setErPf(pf);
            line.setErEsi(gross <= cfg.getEsiLimit() ? (int) Math.round(gross * 0.0325) : 0);
            lines.save(line);
        }
        audit.log("Payroll prepared", month);
        return runView(run);
    }

    @Transactional
    public PayrollAdjustment setAdjustment(String month, String userId, Map<String, Object> body) {
        access.need("payroll.manage");
        userId = access.sameCompany(userId).getId();
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), month).orElse(null);
        if (run != null && !"Draft".equals(run.getStatus())) throw ApiException.badRequest("This month is locked.");
        int bonus = num(body.get("bonus"));
        int ded = num(body.get("ded"));
        String note = str(body.get("note"));
        if (bonus < 0 || ded < 0) throw ApiException.badRequest("Amounts cannot be negative.");
        if ((bonus > 0 || ded > 0) && note.isBlank()) throw ApiException.badRequest("Add a note explaining the adjustment.");
        PayrollAdjustment a = adjustments.findByCompanyIdAndMonthAndUserId(access.companyId(), month, userId).orElseGet(PayrollAdjustment::new);
        if (a.getId() == null) a.setId(Ids.next());
        a.setCompanyId(access.companyId());
        a.setMonth(month);
        a.setUserId(userId);
        a.setBonus(bonus);
        a.setDed(ded);
        a.setNote(note);
        adjustments.save(a);
        audit.log("Payroll adjustment", access.user(userId).getName());
        return a;
    }

    @Transactional
    public Map<String, Object> approve(String month) {
        access.need("payroll.approve");
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), month).orElseThrow(() -> ApiException.badRequest("Prepare payroll first."));
        if (!"Draft".equals(run.getStatus())) throw ApiException.badRequest("Only a draft run can be approved.");
        if (access.me().userId().equals(run.getPreparedBy())) throw ApiException.badRequest("Someone else must approve a run you prepared.");
        run.setStatus("Approved");
        run.setApprovedBy(access.me().userId());
        runs.save(run);
        audit.log("Payroll approved", month);
        return runView(run);
    }

    @Transactional
    public Map<String, Object> pay(String month) {
        access.need("payroll.approve");
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), month).orElseThrow(() -> ApiException.badRequest("Prepare payroll first."));
        if (!"Approved".equals(run.getStatus())) throw ApiException.badRequest("Approve the run before marking it paid.");
        run.setStatus("Paid");
        runs.save(run);
        for (PayrollLine line : lines.findByRunId(run.getId())) {
            if (line.getReimb() > 0) {
                expenses.findByCompanyIdAndUserIdOrderByAtDesc(access.companyId(), line.getUserId()).stream()
                        .filter(e -> "Approved".equals(e.getStatus()))
                        .forEach(e -> { e.setStatus("Reimbursed"); e.setPaidMonth(month); expenses.save(e); });
            }
            notes.push(access.companyId(), line.getUserId(), "Your " + month + " payslip is ready.", "/payroll");
        }
        audit.log("Payroll paid", month);
        return runView(run);
    }

    public List<Map<String, Object>> myPayslips() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (PayrollRun run : runs.findByCompanyIdOrderByMonthDesc(access.companyId())) {
            if (!"Paid".equals(run.getStatus())) continue;
            lines.findByRunId(run.getId()).stream().filter(l -> l.getUserId().equals(access.me().userId())).findFirst()
                    .ifPresent(l -> out.add(Map.of("month", run.getMonth(), "line", l)));
        }
        return out;
    }

    public Map<String, Object> ytd() {
        LocalDate t = LocalDate.now();
        int fy = t.getMonthValue() >= 4 ? t.getYear() : t.getYear() - 1;
        String from = fy + "-04";
        int gross = 0, net = 0, tax = 0, months = 0;
        for (Map<String, Object> p : myPayslips()) {
            if (String.valueOf(p.get("month")).compareTo(from) < 0) continue;
            PayrollLine l = (PayrollLine) p.get("line");
            gross += l.getGross() + l.getBonus();
            net += l.getNet();
            tax += l.getTds();
            months++;
        }
        return Map.of("fy", fy + "-" + String.valueOf(fy + 1).substring(2), "gross", gross, "net", net, "tax", tax, "months", months);
    }

    public String exportRun(String month) {
        access.need("payroll.manage");
        PayrollRun run = runs.findByCompanyIdAndMonth(access.companyId(), month).orElseThrow(() -> ApiException.notFound("Run not found."));
        StringBuilder sb = new StringBuilder("name,gross,net,lopDays\n");
        for (PayrollLine l : lines.findByRunId(run.getId())) {
            sb.append(l.getName()).append(',').append(l.getGross()).append(',').append(l.getNet()).append(',').append(l.getLopDays()).append('\n');
        }
        return sb.toString();
    }

    public List<ExpenseClaim> myExpenses() {
        return expenses.findByCompanyIdAndUserIdOrderByAtDesc(access.companyId(), access.me().userId());
    }

    public List<ExpenseClaim> allExpenses() {
        access.need("employees.all");
        return expenses.findByCompanyIdOrderByAtDesc(access.companyId());
    }

    @Transactional
    public ExpenseClaim addExpense(Map<String, Object> body) {
        access.notSuperEmployee();
        double amount = body.get("amount") instanceof Number n ? n.doubleValue() : Double.parseDouble(str(body.get("amount")));
        LocalDate date = LocalDate.parse(str(body.get("date")));
        String description = str(body.get("description"));
        if (amount < 1 || amount > 500000) throw ApiException.badRequest("Amount must be between 1 and 5,00,000.");
        if (date.isAfter(LocalDate.now())) throw ApiException.badRequest("Expense date cannot be in the future.");
        if (date.isBefore(LocalDate.now().minusDays(90))) throw ApiException.badRequest("Claims older than 90 days are not accepted.");
        if (description.trim().length() < 5) throw ApiException.badRequest("Describe the expense in at least 5 characters.");
        ExpenseClaim e = new ExpenseClaim();
        e.setId(Ids.next());
        e.setCompanyId(access.companyId());
        e.setUserId(access.me().userId());
        e.setCat(str(body.get("cat")));
        e.setAmount(amount);
        e.setDate(date);
        e.setDescription(description.trim());
        e.setStatus("Pending");
        e.setAt(java.time.Instant.now());
        expenses.save(e);
        displayIds.assign("expense", access.companyId(), e.getId());
        audit.log("Expense claimed", e.getCat());
        return e;
    }

    @Transactional
    public ExpenseClaim withdraw(String id) {
        id = displayIds.resolve("expense", access.companyId(), id);
        ExpenseClaim e = expenses.findById(id).orElseThrow(() -> ApiException.notFound("Claim not found."));
        if (!e.getUserId().equals(access.me().userId()) || !"Pending".equals(e.getStatus())) throw ApiException.badRequest("Only a pending claim can be withdrawn.");
        e.setStatus("Withdrawn");
        return expenses.save(e);
    }

    @Transactional
    public ExpenseClaim decideExpense(String id, boolean approve) {
        access.needAny("approvals", "employees.all");
        id = displayIds.resolve("expense", access.companyId(), id);
        ExpenseClaim e = expenses.findById(id).orElseThrow(() -> ApiException.notFound("Claim not found."));
        if (!access.companyId().equals(e.getCompanyId()) || !"Pending".equals(e.getStatus())) throw ApiException.badRequest("That claim cannot be decided.");
        e.setStatus(approve ? "Approved" : "Rejected");
        e.setDecidedBy(access.me().userId());
        expenses.save(e);
        notes.push(e.getCompanyId(), e.getUserId(), "Your expense was " + e.getStatus().toLowerCase() + ".", "/expenses");
        return e;
    }

    public TaxDeclaration myDeclaration() {
        String fy = fy();
        return declarations.findByUserIdAndFy(access.me().userId(), fy).orElseGet(() -> {
            TaxDeclaration d = new TaxDeclaration();
            d.setId(Ids.next());
            d.setCompanyId(access.companyId());
            d.setUserId(access.me().userId());
            d.setFy(fy);
            d.setRegime("New");
            d.setStatus("Draft");
            return d;
        });
    }

    @Transactional
    public TaxDeclaration saveDeclaration(Map<String, Object> body) {
        access.notSuperEmployee();
        TaxDeclaration d = myDeclaration();
        if ("Approved".equals(d.getStatus()) || "Submitted".equals(d.getStatus())) throw ApiException.badRequest("This declaration is locked.");
        d.setRegime(str(body.getOrDefault("regime", "New")));
        d.setC80(num(body.get("c80")));
        d.setRent(num(body.get("rent")));
        d.setLoan(num(body.get("loan")));
        d.setNps(num(body.get("nps")));
        d.setMed(num(body.get("med")));
        if ("Old".equals(d.getRegime())) {
            if (d.getC80() > 150000 || d.getLoan() > 200000 || d.getNps() > 50000 || d.getMed() > 100000) {
                throw ApiException.badRequest("One or more amounts exceed the Old regime cap.");
            }
        }
        d.setStatus("Draft");
        return declarations.save(d);
    }

    @Transactional
    public TaxDeclaration submitDeclaration() {
        TaxDeclaration d = saveDeclaration(Map.of(
                "regime", myDeclaration().getRegime(),
                "c80", myDeclaration().getC80(),
                "rent", myDeclaration().getRent(),
                "loan", myDeclaration().getLoan(),
                "nps", myDeclaration().getNps(),
                "med", myDeclaration().getMed()
        ));
        d.setStatus("Submitted");
        audit.log("Declaration submitted", d.getFy());
        return declarations.save(d);
    }

    public List<TaxDeclaration> reviewDeclarations() {
        access.need("payroll.manage");
        return declarations.findByCompanyId(access.companyId());
    }

    @Transactional
    public TaxDeclaration decideDeclaration(String userId, boolean approve, String note) {
        access.need("payroll.manage");
        userId = access.sameCompany(userId).getId();
        TaxDeclaration d = declarations.findByUserIdAndFy(userId, fy()).orElseThrow(() -> ApiException.notFound("Declaration not found."));
        if (!approve && (note == null || note.isBlank())) throw ApiException.badRequest("Add a note when returning a declaration.");
        d.setStatus(approve ? "Approved" : "Returned");
        d.setNote(note);
        return declarations.save(d);
    }

    private Map<String, Object> runView(PayrollRun run) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", run.getId());
        m.put("month", run.getMonth());
        m.put("status", run.getStatus());
        m.put("preparedBy", run.getPreparedBy());
        m.put("approvedBy", run.getApprovedBy());
        m.put("lines", lines.findByRunId(run.getId()));
        return m;
    }

    private String fy() {
        LocalDate t = LocalDate.now();
        int y = t.getMonthValue() >= 4 ? t.getYear() : t.getYear() - 1;
        return y + "-" + String.valueOf(y + 1).substring(2);
    }

    private int num(Object v) {
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return 0; }
    }
    private String str(Object v) { return v == null ? "" : String.valueOf(v); }
}
