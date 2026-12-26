package com.smarthrms.declaration;

import jakarta.persistence.*;

@Entity
@Table(name = "tax_declarations", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "fy"}))
public class TaxDeclaration {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 10) private String fy;
    @Column(nullable = false, length = 10) private String regime = "New";
    private int c80; private int rent; private int loan; private int nps; private int med;
    @Column(nullable = false, length = 20) private String status = "Draft";
    @Column(length = 500) private String note;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getFy() { return fy; } public void setFy(String fy) { this.fy = fy; }
    public String getRegime() { return regime; } public void setRegime(String regime) { this.regime = regime; }
    public int getC80() { return c80; } public void setC80(int c80) { this.c80 = c80; }
    public int getRent() { return rent; } public void setRent(int rent) { this.rent = rent; }
    public int getLoan() { return loan; } public void setLoan(int loan) { this.loan = loan; }
    public int getNps() { return nps; } public void setNps(int nps) { this.nps = nps; }
    public int getMed() { return med; } public void setMed(int med) { this.med = med; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
}
