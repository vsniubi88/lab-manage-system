package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "userId")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "username", nullable = false, length = 50)
    private String username;
    
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false, length = 100)
    private String password;
    
    @Column(name = "real_name", nullable = false, length = 20)
    private String realName;
    
    @Column(name = "role", nullable = false, length = 10)
    private String role;
    
    @Column(name = "phone", length = 11)
    private String phone;
    
    @Column(name = "email", length = 50)
    private String email;

    @Column(name = "student_no", length = 20)
    private String studentNo;

    @Column(name = "class_name", length = 50)
    private String className;

    @Column(name = "status")
    private Integer status = 1;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @JsonIgnore
    @ManyToMany(mappedBy = "managers")
    private List<Lab> managedLabs;

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<Apply> applications;
    
    @JsonIgnore
    @OneToMany(mappedBy = "approveUser")
    private List<Apply> approvedApplications;
    
    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<BorrowRecord> borrowRecords;
    
    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<Repair> repairs;
    
    @JsonIgnore
    @OneToMany(mappedBy = "handleUser")
    private List<Repair> handledRepairs;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public List<Lab> getManagedLabs() {
        return managedLabs;
    }
    
    public void setManagedLabs(List<Lab> managedLabs) {
        this.managedLabs = managedLabs;
    }
    
    public List<Apply> getApplications() {
        return applications;
    }
    
    public void setApplications(List<Apply> applications) {
        this.applications = applications;
    }
    
    public List<Apply> getApprovedApplications() {
        return approvedApplications;
    }
    
    public void setApprovedApplications(List<Apply> approvedApplications) {
        this.approvedApplications = approvedApplications;
    }
    
    public List<BorrowRecord> getBorrowRecords() {
        return borrowRecords;
    }
    
    public void setBorrowRecords(List<BorrowRecord> borrowRecords) {
        this.borrowRecords = borrowRecords;
    }
    
    public List<Repair> getRepairs() {
        return repairs;
    }
    
    public void setRepairs(List<Repair> repairs) {
        this.repairs = repairs;
    }
    
    public List<Repair> getHandledRepairs() {
        return handledRepairs;
    }
    
    public void setHandledRepairs(List<Repair> handledRepairs) {
        this.handledRepairs = handledRepairs;
    }
}