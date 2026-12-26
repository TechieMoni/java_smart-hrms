package com.smarthrms.common;

import java.util.List;
import java.util.Set;

public final class PermissionCatalog {
    private PermissionCatalog() {}

    public static final List<String> ALWAYS = List.of("dashboard", "profile", "notifications");

    public static final List<String> MENU = List.of(
            "dashboard", "chat", "meetings", "announcements", "notifications",
            "attendance", "timesheets", "leave", "performance", "documents", "training", "surveys", "helpdesk",
            "payroll", "expenses", "declarations",
            "employees", "organization", "shifts", "approvals", "recruitment", "assets", "analytics", "reports",
            "companies", "users", "roles", "settings", "audit", "profile"
    );

    public static final List<String> ACTIONS = List.of(
            "leave.approve", "employees.all", "employees.manage",
            "payroll.manage", "payroll.approve", "announcements.publish"
    );

    public static List<String> all() {
        return java.util.stream.Stream.concat(MENU.stream(), ACTIONS.stream()).distinct().toList();
    }

    public static Set<String> employee() {
        return Set.of("dashboard", "profile", "notifications", "chat", "meetings", "announcements",
                "attendance", "timesheets", "leave", "payroll", "performance", "documents", "helpdesk",
                "training", "surveys", "expenses", "declarations", "organization", "assets");
    }

    public static Set<String> manager() {
        var set = new java.util.LinkedHashSet<>(employee());
        set.addAll(List.of("employees", "shifts", "approvals", "leave.approve"));
        return set;
    }

    public static Set<String> hr() {
        var set = new java.util.LinkedHashSet<>(manager());
        set.addAll(List.of("recruitment", "analytics", "reports", "users", "employees.all",
                "employees.manage", "payroll.manage", "announcements.publish"));
        return set;
    }

    public static Set<String> companyAdmin() {
        var set = new java.util.LinkedHashSet<>(all());
        set.remove("companies");
        return set;
    }

    public static Set<String> superAdmin() {
        return Set.copyOf(all());
    }
}
