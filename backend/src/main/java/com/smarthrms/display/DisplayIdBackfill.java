package com.smarthrms.display;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Component
@Order(100)
public class DisplayIdBackfill implements CommandLineRunner {
    private final JdbcTemplate jdbc;
    private final DisplayIdService displayIds;

    public DisplayIdBackfill(JdbcTemplate jdbc, DisplayIdService displayIds) {
        this.jdbc = jdbc;
        this.displayIds = displayIds;
    }

    @Override
    @Transactional
    public void run(String... args) {
        displayIds.ensureColumns();
        assign("company", "select id as entity_id, '_' as scope_id from companies order by name, id");
        assign("user", "select id as entity_id, nvl(company_id, '_') as scope_id from users order by name, id");
        assign("leave", "select id as entity_id, company_id as scope_id from leave_requests order by from_date, id");
        assign("regularization", "select id as entity_id, company_id as scope_id from attendance_regularizations order by work_date, id");
        assign("expense", "select id as entity_id, company_id as scope_id from expense_claims order by at, id");
        assign("ticket", "select id as entity_id, company_id as scope_id from helpdesk_tickets order by at, id");
        assign("asset", "select id as entity_id, company_id as scope_id from assets order by name, id");
        assign("meeting", "select id as entity_id, company_id as scope_id from meetings order by starts_at, id");
        assign("announcement", "select id as entity_id, company_id as scope_id from announcements order by at, id");
        assign("document", "select id as entity_id, company_id as scope_id from documents order by at, id");
        assign("department", "select id as entity_id, company_id as scope_id from departments order by name, id");
        assign("designation", "select id as entity_id, company_id as scope_id from designations order by name, id");
        assign("shift", "select id as entity_id, company_id as scope_id from shifts order by name, id");
        assign("project", "select id as entity_id, company_id as scope_id from projects order by name, id");
        assign("job", "select id as entity_id, company_id as scope_id from job_openings order by id");
        assign("candidate", "select id as entity_id, company_id as scope_id from candidates order by id");
        assign("training", "select id as entity_id, company_id as scope_id from training_courses order by id");
        assign("survey", "select id as entity_id, company_id as scope_id from surveys order by id");
        assign("goal", "select id as entity_id, company_id as scope_id from performance_goals order by id");
        assign("timesheet", "select id as entity_id, company_id as scope_id from timesheets order by id");
        assign("audit", "select id as entity_id, nvl(company_id, '_') as scope_id from audit_logs order by id");
        assign("conversation", "select id as entity_id, company_id as scope_id from chat_conversations order by at, id");
        assign("message", "select id as entity_id, company_id as scope_id from chat_messages order by at, id");
        assign("notification", "select id as entity_id, nvl(company_id, '_') as scope_id from notifications order by at, id");
        assign("role", "select id as entity_id, nvl(company_id, '_') as scope_id from roles where nvl(built_in, 0) = 0 order by name, id");
        assign("payroll", "select id as entity_id, company_id as scope_id from payroll_runs order by pay_month, id");
        assign("schedule", "select id as entity_id, company_id as scope_id from report_schedules order by id");
        assign("leaveType", "select id as entity_id, company_id as scope_id from leave_types order by name, id");
        assign("attachment", "select id as entity_id, company_id as scope_id from chat_attachments order by id");
        displayIds.syncStoredDisplayIds();
    }

    private void assign(String type, String sql) {
        List<Map<String, Object>> rows;
        try {
            rows = jdbc.queryForList(sql);
        } catch (Exception ignored) {
            return;
        }
        for (Map<String, Object> row : rows) {
            Object id = first(row, "ENTITY_ID", "entity_id");
            Object scope = first(row, "SCOPE_ID", "scope_id");
            if (id == null) continue;
            displayIds.assign(type, scope == null ? DisplayIdService.GLOBAL : String.valueOf(scope), String.valueOf(id));
        }
    }

    private Object first(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            if (row.containsKey(key) && row.get(key) != null) return row.get(key);
        }
        return null;
    }
}
