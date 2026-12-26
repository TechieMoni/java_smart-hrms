package com.smarthrms.payroll;

import jakarta.persistence.*;

@Entity
@Table(name = "payroll_lines")
public class PayrollLine {
    @Id @Column(length = 36) private String id;
    @Column(name = "run_id", nullable = false, length = 36) private String runId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    private String name; private String title; private String dept;
    private int basic; private int hra; private int other; private int gross;
    private int bonus; private int otherDed; @Column(length = 300) private String adjNote;
    private int reimb; private int lopDays; private int lopAmt;
    private int pf; private int esi; private int pt; private int tds; private int net;
    private int erPf; private int erEsi;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getRunId() { return runId; } public void setRunId(String runId) { this.runId = runId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getDept() { return dept; } public void setDept(String dept) { this.dept = dept; }
    public int getBasic() { return basic; } public void setBasic(int basic) { this.basic = basic; }
    public int getHra() { return hra; } public void setHra(int hra) { this.hra = hra; }
    public int getOther() { return other; } public void setOther(int other) { this.other = other; }
    public int getGross() { return gross; } public void setGross(int gross) { this.gross = gross; }
    public int getBonus() { return bonus; } public void setBonus(int bonus) { this.bonus = bonus; }
    public int getOtherDed() { return otherDed; } public void setOtherDed(int otherDed) { this.otherDed = otherDed; }
    public String getAdjNote() { return adjNote; } public void setAdjNote(String adjNote) { this.adjNote = adjNote; }
    public int getReimb() { return reimb; } public void setReimb(int reimb) { this.reimb = reimb; }
    public int getLopDays() { return lopDays; } public void setLopDays(int lopDays) { this.lopDays = lopDays; }
    public int getLopAmt() { return lopAmt; } public void setLopAmt(int lopAmt) { this.lopAmt = lopAmt; }
    public int getPf() { return pf; } public void setPf(int pf) { this.pf = pf; }
    public int getEsi() { return esi; } public void setEsi(int esi) { this.esi = esi; }
    public int getPt() { return pt; } public void setPt(int pt) { this.pt = pt; }
    public int getTds() { return tds; } public void setTds(int tds) { this.tds = tds; }
    public int getNet() { return net; } public void setNet(int net) { this.net = net; }
    public int getErPf() { return erPf; } public void setErPf(int erPf) { this.erPf = erPf; }
    public int getErEsi() { return erEsi; } public void setErEsi(int erEsi) { this.erEsi = erEsi; }
}
