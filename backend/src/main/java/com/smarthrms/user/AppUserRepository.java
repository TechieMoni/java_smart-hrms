package com.smarthrms.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, String> {
    java.util.Optional<AppUser> findByCompanyIdAndEmailIgnoreCase(String companyId, String email); java.util.Optional<AppUser> findByCompanyIdIsNullAndEmailIgnoreCase(String email); java.util.List<AppUser> findByCompanyId(String companyId); java.util.List<AppUser> findByCompanyIdAndManagerId(String companyId, String managerId); long countByCompanyId(String companyId); long countByRoleId(String roleId); java.util.Optional<AppUser> findByCompanyIdAndEmployeeCode(String companyId, String employeeCode);
}
