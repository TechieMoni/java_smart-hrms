package com.smarthrms.expense;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, String> {
    java.util.List<ExpenseClaim> findByCompanyIdAndUserIdOrderByAtDesc(String companyId, String userId); java.util.List<ExpenseClaim> findByCompanyIdOrderByAtDesc(String companyId); java.util.List<ExpenseClaim> findByCompanyIdAndStatus(String companyId, String status);
}
