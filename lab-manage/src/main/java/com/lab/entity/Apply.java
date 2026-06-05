package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import jakarta.persistence.Transient;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "apply", indexes = {
    @Index(name = "idx_apply_user_id", columnList = "user_id"),
    @Index(name = "idx_apply_device_id", columnList = "device_id"),
    @Index(name = "idx_apply_status", columnList = "status"),
    @Index(name = "idx_apply_create_time", columnList = "create_time"),
    @Index(name = "idx_apply_deleted", columnList = "deleted")
})
@Where(clause = "deleted = 0")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "applyId")
public class Apply {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "apply_id")
  private Long applyId;

  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @Transient
  private String userName;

  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  @ManyToOne
  @JoinColumn(name = "device_id")
  private Device device;

  @Column(name = "device_id", insertable = false, updatable = false)
  private Long deviceId;

  @Transient
  private String deviceName;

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

  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "approve_user_id")
  private User approveUser;

  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "first_approve_user_id")
  private User firstApproveUser;

  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "second_approve_user_id")
  private User secondApproveUser;

  @Transient
  private String firstApproveUserName;

  @Transient
  private String secondApproveUserName;

  @Column(name = "remark", length = 255)
  private String remark;

  @Column(name = "first_approve_remark", length = 255)
  private String firstApproveRemark;

  @Column(name = "second_approve_remark", length = 255)
  private String secondApproveRemark;

  @Column(name = "create_time")
  private LocalDateTime createTime;

  @Column(name = "update_time")
  private LocalDateTime updateTime;

  @Column(name = "approve_time")
  private LocalDateTime approveTime;

  @Column(name = "first_approve_time")
  private LocalDateTime firstApproveTime;

  @Column(name = "second_approve_time")
  private LocalDateTime secondApproveTime;

  @Column(name = "approve_level", length = 20, columnDefinition = "varchar(20) DEFAULT 'ONE' COMMENT '审核级别：ONE一级审核|TWO二级审核'")
  private String approveLevel;

  @Column(name = "need_return", columnDefinition = "tinyint(1) DEFAULT 1 COMMENT '是否需要归还：1需要 0不需要'")
  private Boolean needReturn;

  @Column(name = "create_by")
  private Long createBy;

  @Column(name = "update_by")
  private Long updateBy;

  @Column(name = "deleted", columnDefinition = "tinyint(1) DEFAULT 0 COMMENT '软删除标记：0未删除|1已删除'")
  private Boolean deleted = false;

  @JsonIgnore
  @OneToMany(mappedBy = "apply")
  private List<BorrowRecord> borrowRecords;

  @PrePersist
  protected void onCreate() {
    createTime = LocalDateTime.now();
    updateTime = LocalDateTime.now();
    if (deleted == null) {
      deleted = false;
    }
  }

  @PreUpdate
  protected void onUpdate() {
    updateTime = LocalDateTime.now();
  }

  public Long getApplyId() {
    return applyId;
  }

  public void setApplyId(Long applyId) {
    this.applyId = applyId;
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

  public LocalDateTime getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(LocalDateTime updateTime) {
    this.updateTime = updateTime;
  }

  public LocalDateTime getApproveTime() {
    return approveTime;
  }

  public void setApproveTime(LocalDateTime approveTime) {
    this.approveTime = approveTime;
  }

  public String getApproveLevel() {
    return approveLevel;
  }

  public void setApproveLevel(String approveLevel) {
    this.approveLevel = approveLevel;
  }

  public Boolean getNeedReturn() {
    return needReturn;
  }

  public void setNeedReturn(Boolean needReturn) {
    this.needReturn = needReturn;
  }

  public Long getCreateBy() {
    return createBy;
  }

  public void setCreateBy(Long createBy) {
    this.createBy = createBy;
  }

  public Long getUpdateBy() {
    return updateBy;
  }

  public void setUpdateBy(Long updateBy) {
    this.updateBy = updateBy;
  }

  public Boolean getDeleted() {
    return deleted;
  }

  public void setDeleted(Boolean deleted) {
    this.deleted = deleted;
  }

  public List<BorrowRecord> getBorrowRecords() {
    return borrowRecords;
  }

  public void setBorrowRecords(List<BorrowRecord> borrowRecords) {
    this.borrowRecords = borrowRecords;
  }

  public User getFirstApproveUser() {
    return firstApproveUser;
  }

  public void setFirstApproveUser(User firstApproveUser) {
    this.firstApproveUser = firstApproveUser;
    if (firstApproveUser != null) {
      this.firstApproveUserName = firstApproveUser.getRealName();
    } else {
      this.firstApproveUserName = null;
    }
  }

  public User getSecondApproveUser() {
    return secondApproveUser;
  }

  public void setSecondApproveUser(User secondApproveUser) {
    this.secondApproveUser = secondApproveUser;
    if (secondApproveUser != null) {
      this.secondApproveUserName = secondApproveUser.getRealName();
    } else {
      this.secondApproveUserName = null;
    }
  }

  public String getFirstApproveUserName() {
    if (firstApproveUser != null) {
      return firstApproveUser.getRealName();
    }
    return firstApproveUserName;
  }

  public void setFirstApproveUserName(String firstApproveUserName) {
    this.firstApproveUserName = firstApproveUserName;
  }

  public String getSecondApproveUserName() {
    if (secondApproveUser != null) {
      return secondApproveUser.getRealName();
    }
    return secondApproveUserName;
  }

  public void setSecondApproveUserName(String secondApproveUserName) {
    this.secondApproveUserName = secondApproveUserName;
  }

  public String getFirstApproveRemark() {
    return firstApproveRemark;
  }

  public void setFirstApproveRemark(String firstApproveRemark) {
    this.firstApproveRemark = firstApproveRemark;
  }

  public String getSecondApproveRemark() {
    return secondApproveRemark;
  }

  public void setSecondApproveRemark(String secondApproveRemark) {
    this.secondApproveRemark = secondApproveRemark;
  }

  public Long getDeviceId() {
    return deviceId;
  }

  public void setDeviceId(Long deviceId) {
    this.deviceId = deviceId;
  }

  public LocalDateTime getFirstApproveTime() {
    return firstApproveTime;
  }

  public void setFirstApproveTime(LocalDateTime firstApproveTime) {
    this.firstApproveTime = firstApproveTime;
  }

  public LocalDateTime getSecondApproveTime() {
    return secondApproveTime;
  }

  public void setSecondApproveTime(LocalDateTime secondApproveTime) {
    this.secondApproveTime = secondApproveTime;
  }

  public String getUserName() {
    if (user != null) {
      return user.getRealName();
    }
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public String getDeviceName() {
    if (device != null) {
      return device.getDeviceName();
    }
    return deviceName;
  }

  public void setDeviceName(String deviceName) {
    this.deviceName = deviceName;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
    if (user != null) {
      this.userName = user.getRealName();
    }
  }

  public Device getDevice() {
    return device;
  }

  public void setDevice(Device device) {
    this.device = device;
    if (device != null) {
      this.deviceName = device.getDeviceName();
    }
  }
}