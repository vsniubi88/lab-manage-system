package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "apply")
public class Apply {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "apply_id")
  private Long applyId;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne
  @JoinColumn(name = "device_id")
  private Device device;

  @Column(name = "purpose", nullable = false, length = 255)
  private String purpose;

  @JsonProperty("borrowTime")
  @Column(name = "start_time", nullable = false)
  private LocalDateTime startTime;

  @JsonProperty("returnTime")
  @Column(name = "end_time", nullable = false)
  private LocalDateTime endTime;

  @Column(name = "status", nullable = false, length = 20)
  private String status;

  @ManyToOne
  @JoinColumn(name = "approve_user_id")
  private User approveUser;

  @Column(name = "remark", length = 255)
  private String remark;

  @Column(name = "create_time")
  private LocalDateTime createTime;

  @Column(name = "approve_time")
  private LocalDateTime approveTime;

  @JsonIgnore
  @OneToMany(mappedBy = "apply")
  private List<BorrowRecord> borrowRecords;

  @PrePersist
  protected void onCreate() {
    createTime = LocalDateTime.now();
  }

  // Getters and Setters
  public Long getApplyId() {
    return applyId;
  }

  public void setApplyId(Long applyId) {
    this.applyId = applyId;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Device getDevice() {
    return device;
  }

  public void setDevice(Device device) {
    this.device = device;
  }

  public String getPurpose() {
    return purpose;
  }

  public void setPurpose(String purpose) {
    this.purpose = purpose;
  }

  public LocalDateTime getStartTime() {
    return startTime;
  }

  public void setStartTime(LocalDateTime startTime) {
    this.startTime = startTime;
  }

  public LocalDateTime getEndTime() {
    return endTime;
  }

  public void setEndTime(LocalDateTime endTime) {
    this.endTime = endTime;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public User getApproveUser() {
    return approveUser;
  }

  public void setApproveUser(User approveUser) {
    this.approveUser = approveUser;
  }

  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }

  public LocalDateTime getCreateTime() {
    return createTime;
  }

  public void setCreateTime(LocalDateTime createTime) {
    this.createTime = createTime;
  }

  public LocalDateTime getApproveTime() {
    return approveTime;
  }

  public void setApproveTime(LocalDateTime approveTime) {
    this.approveTime = approveTime;
  }

  public List<BorrowRecord> getBorrowRecords() {
    return borrowRecords;
  }

  public void setBorrowRecords(List<BorrowRecord> borrowRecords) {
    this.borrowRecords = borrowRecords;
  }
}