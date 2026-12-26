package com.smarthrms.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, String> {
    java.util.List<Role> findByCompanyIdIsNull(); java.util.List<Role> findByCompanyId(String companyId); java.util.Optional<Role> findByCompanyIdAndNameIgnoreCase(String companyId, String name);
}
