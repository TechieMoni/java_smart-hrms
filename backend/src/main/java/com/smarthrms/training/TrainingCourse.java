package com.smarthrms.training;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "training_courses")
public class TrainingCourse {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 2000) private String description;
    @Column(name = "due_date") private LocalDate dueDate;
    @Column(nullable = false) private boolean mandatory;
    @Column(length = 120) private String dept;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public boolean isMandatory() { return mandatory; } public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public String getDept() { return dept; } public void setDept(String dept) { this.dept = dept; }
}
