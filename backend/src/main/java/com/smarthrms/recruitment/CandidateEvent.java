package com.smarthrms.recruitment;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "candidate_events")
public class CandidateEvent {
    @Id @Column(length = 36) private String id;
    @Column(name = "candidate_id", nullable = false, length = 36) private String candidateId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 40) private String stage;
    @Column(length = 500) private String note;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCandidateId() { return candidateId; } public void setCandidateId(String candidateId) { this.candidateId = candidateId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getStage() { return stage; } public void setStage(String stage) { this.stage = stage; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
