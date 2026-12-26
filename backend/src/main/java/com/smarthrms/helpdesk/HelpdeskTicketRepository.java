package com.smarthrms.helpdesk;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HelpdeskTicketRepository extends JpaRepository<HelpdeskTicket, String> {
    java.util.List<HelpdeskTicket> findByCompanyIdOrderByAtDesc(String companyId); java.util.List<HelpdeskTicket> findByCompanyIdAndUserIdOrderByAtDesc(String companyId, String userId); long countByCompanyIdAndStatus(String companyId, String status);
}
