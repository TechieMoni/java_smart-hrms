package com.smarthrms.recruitment;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "candidates")
public class Candidate {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "job_id", nullable = false, length = 36) private String jobId;
    @Column(nullable = false, length = 160) private String name;
    @Column(nullable = false, length = 160) private String email;
    @Column(length = 40) private String phone;
    @Column(length = 40) private String source;
    @Column(nullable = false, length = 20) private String stage = "Applied";
    @Column(name = "interview_date") private LocalDate interviewDate;
    private Integer ctc;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getJobId() { return jobId; } public void setJobId(String jobId) { this.jobId = jobId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
    public String getSource() { return source; } public void setSource(String source) { this.source = source; }
    public String getStage() { return stage; } public void setStage(String stage) { this.stage = stage; }
    public LocalDate getInterviewDate() { return interviewDate; } public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }
    public Integer getCtc() { return ctc; } public void setCtc(Integer ctc) { this.ctc = ctc; }
}
