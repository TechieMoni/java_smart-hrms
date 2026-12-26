package com.smarthrms.shift;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ShiftRosterRepository extends JpaRepository<ShiftRoster, String> {
    java.util.List<ShiftRoster> findByCompanyIdAndWorkDateBetween(String companyId, java.time.LocalDate from, java.time.LocalDate to); java.util.Optional<ShiftRoster> findByCompanyIdAndUserIdAndWorkDate(String companyId, String userId, java.time.LocalDate workDate); long countByShiftId(String shiftId);
}
