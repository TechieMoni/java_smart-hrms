package com.smarthrms.recruitment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateEventRepository extends JpaRepository<CandidateEvent, String> {
    java.util.List<CandidateEvent> findByCandidateIdOrderByAtAsc(String candidateId);
}
