package com.smarthrms.expense;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "expense_claims")
public class ExpenseClaim {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 40) private String cat;
    @Column(nullable = false) private double amount;
    @Column(name = "expense_date", nullable = false) private LocalDate date;
    @Column(nullable = false, length = 500) private String description;
    @Column(nullable = false, length = 20) private String status = "Pending";
    @Column(nullable = false) private Instant at;
    @Column(name = "decided_by", length = 36) private String decidedBy;
    @Column(name = "paid_month", length = 7) private String paidMonth;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCat() { return cat; } public void setCat(String cat) { this.cat = cat; }
    public double getAmount() { return amount; } public void setAmount(double amount) { this.amount = amount; }
    public LocalDate getDate() { return date; } public void setDate(LocalDate date) { this.date = date; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
    public String getDecidedBy() { return decidedBy; } public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
    public String getPaidMonth() { return paidMonth; } public void setPaidMonth(String paidMonth) { this.paidMonth = paidMonth; }
}
