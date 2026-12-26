package com.smarthrms.recruitment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, String> {
    java.util.List<Candidate> findByCompanyId(String companyId); java.util.List<Candidate> findByJobId(String jobId);
}
