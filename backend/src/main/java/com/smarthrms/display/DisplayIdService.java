package com.smarthrms.display;

import com.smarthrms.common.Ids;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class DisplayIdService {
    public static final String GLOBAL = "_";
    static final Map<String, String> TABLES = Map.ofEntries(
            Map.entry("company", "companies"),
            Map.entry("user", "users"),
            Map.entry("leave", "leave_requests"),
            Map.entry("regularization", "attendance_regularizations"),
            Map.entry("expense", "expense_claims"),
            Map.entry("ticket", "helpdesk_tickets"),
            Map.entry("asset", "assets"),
            Map.entry("meeting", "meetings"),
            Map.entry("announcement", "announcements"),
            Map.entry("document", "documents"),
            Map.entry("department", "departments"),
            Map.entry("designation", "designations"),
            Map.entry("shift", "shifts"),
            Map.entry("project", "projects"),
            Map.entry("job", "job_openings"),
            Map.entry("candidate", "candidates"),
            Map.entry("training", "training_courses"),
            Map.entry("survey", "surveys"),
            Map.entry("goal", "performance_goals"),
            Map.entry("timesheet", "timesheets"),
            Map.entry("audit", "audit_logs"),
            Map.entry("conversation", "chat_conversations"),
            Map.entry("message", "chat_messages"),
            Map.entry("notification", "notifications"),
            Map.entry("role", "roles"),
            Map.entry("payroll", "payroll_runs"),
            Map.entry("schedule", "report_schedules"),
            Map.entry("leaveType", "leave_types"),
            Map.entry("attachment", "chat_attachments")
    );
    private final DisplayIdRepository repo;
    private final JdbcTemplate jdbc;
    private volatile boolean columnsReady;

    public DisplayIdService(DisplayIdRepository repo, JdbcTemplate jdbc) {
        this.repo = repo;
        this.jdbc = jdbc;
    }

    public static String scope(String companyId) {
        return companyId == null || companyId.isBlank() ? GLOBAL : companyId;
    }

    public Integer get(String entityId) {
        if (entityId == null || entityId.isBlank()) return null;
        return repo.findByEntityId(entityId).map(DisplayId::getDisplayNo).orElse(null);
    }

    public String pub(String entityId) {
        Integer n = get(entityId);
        return n == null ? entityId : String.valueOf(n);
    }

    public boolean mapped(String entityId) {
        return get(entityId) != null;
    }

    @Transactional
    public int assign(String type, String companyId, String entityId) {
        if (entityId == null || entityId.isBlank()) return 0;
        var existing = repo.findByEntityId(entityId);
        if (existing.isPresent()) {
            persist(type, entityId, existing.get().getDisplayNo());
            return existing.get().getDisplayNo();
        }
        String scope = scope(companyId);
        for (int attempt = 0; attempt < 8; attempt++) {
            try {
                DisplayId row = new DisplayId();
                row.setId(Ids.next());
                row.setEntityType(type);
                row.setScopeId(scope);
                row.setEntityId(entityId);
                row.setDisplayNo(repo.maxNo(type, scope) + 1);
                int n = repo.saveAndFlush(row).getDisplayNo();
                persist(type, entityId, n);
                return n;
            } catch (DataIntegrityViolationException ex) {
                var again = repo.findByEntityId(entityId);
                if (again.isPresent()) {
                    persist(type, entityId, again.get().getDisplayNo());
                    return again.get().getDisplayNo();
                }
            }
        }
        int n = repo.findByEntityId(entityId).map(DisplayId::getDisplayNo).orElse(0);
        persist(type, entityId, n);
        return n;
    }

    public synchronized void ensureColumns() {
        boolean ready = true;
        for (String table : TABLES.values()) {
            try {
                Integer tables = jdbc.queryForObject(
                        "select count(*) from user_tables where table_name = ?",
                        Integer.class, table.toUpperCase());
                if (tables == null || tables == 0) {
                    ready = false;
                    continue;
                }
                Integer columns = jdbc.queryForObject(
                        "select count(*) from user_tab_columns where table_name = ? and column_name = 'DISPLAY_ID'",
                        Integer.class, table.toUpperCase());
                if (columns == null || columns == 0) {
                    jdbc.execute("alter table " + table + " add display_id number(10)");
                }
            } catch (Exception ignored) {
                ready = false;
            }
        }
        columnsReady = ready;
    }

    public void syncStoredDisplayIds() {
        ensureColumns();
        for (Map.Entry<String, String> entry : TABLES.entrySet()) {
            try {
                jdbc.update("""
                        update %s t
                           set display_id = (
                                select d.display_no
                                  from display_ids d
                                 where d.entity_id = t.id
                                   and d.entity_type = ?
                           )
                         where exists (
                                select 1
                                  from display_ids d
                                 where d.entity_id = t.id
                                   and d.entity_type = ?
                           )
                        """.formatted(entry.getValue()), entry.getKey(), entry.getKey());
            } catch (Exception ignored) {
            }
        }
    }

    private void persist(String type, String entityId, int displayNo) {
        if (displayNo <= 0 || entityId == null || entityId.isBlank()) return;
        String table = TABLES.get(type);
        if (table == null) return;
        if (!columnsReady) ensureColumns();
        try {
            jdbc.update("update " + table + " set display_id = ? where id = ?", displayNo, entityId);
        } catch (Exception ignored) {
            columnsReady = false;
        }
    }

    public String resolve(String type, String companyId, String id) {
        if (id == null || id.isBlank()) return id;
        if (repo.findByEntityId(id).isPresent()) return id;
        if (id.chars().allMatch(Character::isDigit)) {
            int n = Integer.parseInt(id);
            var found = repo.findByEntityTypeAndScopeIdAndDisplayNo(type, scope(companyId), n);
            if (found.isEmpty() && companyId != null && !GLOBAL.equals(scope(companyId))) {
                found = repo.findByEntityTypeAndScopeIdAndDisplayNo(type, GLOBAL, n);
            }
            return found.map(DisplayId::getEntityId).orElse(id);
        }
        return id;
    }

    public String resolveField(String field, String companyId, String id) {
        if (id == null || id.isBlank()) return id;
        String type = typeForField(field);
        if (type == null) return id;
        String scope = "company".equals(type) ? GLOBAL : companyId;
        return resolve(type, scope, id);
    }

    public static String typeForField(String field) {
        if (field == null) return null;
        return switch (field) {
            case "userId", "managerId", "headUserId", "headId", "ownerId", "authorId", "senderId",
                    "createdBy", "decidedBy", "assignee", "assignedTo", "employeeId" -> "user";
            case "companyId" -> "company";
            case "shiftId" -> "shift";
            case "projectId" -> "project";
            case "jobId" -> "job";
            case "conversationId" -> "conversation";
            case "roleId" -> "role";
            case "memberIds", "participantIds" -> "user";
            default -> field.endsWith("Ids") && field.toLowerCase().contains("user") ? "user" : null;
        };
    }

    public static String typeForPath(String previous) {
        if (previous == null) return null;
        return switch (previous) {
            case "employees", "users", "reviews", "salaries", "adjustments", "declarations", "timesheets" -> "user";
            case "companies" -> "company";
            case "departments" -> "department";
            case "designations" -> "designation";
            case "leave" -> "leave";
            case "regularizations" -> "regularization";
            case "shifts" -> "shift";
            case "projects" -> "project";
            case "expenses" -> "expense";
            case "documents" -> "document";
            case "meetings" -> "meeting";
            case "announcements" -> "announcement";
            case "notifications" -> "notification";
            case "tickets" -> "ticket";
            case "goals" -> "goal";
            case "jobs" -> "job";
            case "candidates" -> "candidate";
            case "assets" -> "asset";
            case "training" -> "training";
            case "surveys" -> "survey";
            case "conversations" -> "conversation";
            case "roles" -> "role";
            case "schedules" -> "schedule";
            default -> null;
        };
    }
}
