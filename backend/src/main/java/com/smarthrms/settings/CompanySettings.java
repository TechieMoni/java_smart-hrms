package com.smarthrms.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "company_settings")
public class CompanySettings {
    @Id
    @Column(name = "company_id", length = 36)
    private String companyId;
    @Column(name = "work_start", length = 5)
    private String workStart = "09:00";
    @Column(name = "work_end", length = 5)
    private String workEnd = "18:00";
    @Column(name = "grace_minutes")
    private int graceMinutes = 15;
    @Column(name = "weekly_off", length = 20)
    private String weeklyOff = "0,6";
    @Column(name = "pf_ceiling")
    private int pfCeiling = 15000;
    @Column(name = "esi_limit")
    private int esiLimit = 21000;
    @Column(name = "pt_monthly")
    private int ptMonthly = 200;

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getWorkStart() { return workStart; }
    public void setWorkStart(String workStart) { this.workStart = workStart; }
    public String getWorkEnd() { return workEnd; }
    public void setWorkEnd(String workEnd) { this.workEnd = workEnd; }
    public int getGraceMinutes() { return graceMinutes; }
    public void setGraceMinutes(int graceMinutes) { this.graceMinutes = graceMinutes; }
    public String getWeeklyOff() { return weeklyOff; }
    public void setWeeklyOff(String weeklyOff) { this.weeklyOff = weeklyOff; }
    public int getPfCeiling() { return pfCeiling; }
    public void setPfCeiling(int pfCeiling) { this.pfCeiling = pfCeiling; }
    public int getEsiLimit() { return esiLimit; }
    public void setEsiLimit(int esiLimit) { this.esiLimit = esiLimit; }
    public int getPtMonthly() { return ptMonthly; }
    public void setPtMonthly(int ptMonthly) { this.ptMonthly = ptMonthly; }
}
