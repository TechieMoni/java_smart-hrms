package com.smarthrms.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_company_email", columnNames = {"company_id", "email"}),
        @UniqueConstraint(name = "uk_users_company_code", columnNames = {"company_id", "employee_code"}),
        @UniqueConstraint(name = "uk_users_company_display", columnNames = {"company_id", "display_id"})
})
public class AppUser {
    @Id
    @Column(length = 36)
    private String id;
    @Column(name = "company_id", length = 36)
    private String companyId;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(nullable = false, length = 160)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 120)
    private String passwordHash;
    @Column(name = "role_id", nullable = false, length = 36)
    private String roleId;
    @Column(nullable = false)
    private boolean active = true;
    @Column(length = 40)
    private String status = "Onboarding";
    @Column(name = "manager_id", length = 36)
    private String managerId;
    @Column(length = 120)
    private String title;
    @Column(length = 120)
    private String dept;
    @Column(length = 40)
    private String phone;
    @Column(length = 120)
    private String location;
    @Column(length = 1000)
    private String bio;
    @Column(name = "join_date")
    private LocalDate joinDate;
    @Column(name = "employee_code", length = 20)
    private String employeeCode;
    @Column(name = "display_id")
    private Integer displayId;
    @Column(name = "attendance_start")
    private LocalDate attendanceStart;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    @JsonIgnore
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRoleId() { return roleId; }
    public void setRoleId(String roleId) { this.roleId = roleId; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getManagerId() { return managerId; }
    public void setManagerId(String managerId) { this.managerId = managerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDept() { return dept; }
    public void setDept(String dept) { this.dept = dept; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public Integer getDisplayId() { return displayId; }
    public void setDisplayId(Integer displayId) { this.displayId = displayId; }
    public LocalDate getAttendanceStart() { return attendanceStart; }
    public void setAttendanceStart(LocalDate attendanceStart) { this.attendanceStart = attendanceStart; }
}
