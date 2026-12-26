package com.smarthrms.timesheet;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TimesheetLineRepository extends JpaRepository<TimesheetLine, String> {
    java.util.List<TimesheetLine> findByTimesheetId(String timesheetId); void deleteByTimesheetId(String timesheetId);
}
