package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "device", indexes = {
    @Index(name = "idx_device_code", columnList = "device_code", unique = true),
    @Index(name = "idx_device_lab_id", columnList = "lab_id"),
    @Index(name = "idx_device_status", columnList = "status"),
    @Index(name = "idx_device_type_category", columnList = "device_type"),
    @Index(name = "idx_device_manager_id", columnList = "manager_id"),
    @Index(name = "idx_device_deleted", columnList = "deleted")
})
@Where(clause = "deleted = 0")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "deviceId")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "device_id")
    private Long deviceId;

    @Column(name = "device_code", unique = true, length = 50)
    private String deviceCode;

    @Column(name = "device_name", nullable = false, length = 100)
    private String deviceName;

    @Column(name = "model", length = 50)
    private String model;

    @ManyToOne
    @JoinColumn(name = "type_id")
    private DeviceType deviceType;

    @ManyToOne
    @JoinColumn(name = "lab_id")
    private Lab lab;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User manager;

    @Transient
    private String managerName;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "enable_date")
    private LocalDate enableDate;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "device_type", length = 30, columnDefinition = "varchar(30) COMMENT '设备类型：fixed固定设备|state国资设备|instrument仪器仪表|consumables易耗品'")
    private String deviceTypeCategory;

    @Column(name = "stock", columnDefinition = "int DEFAULT 0 COMMENT '库存数量'")
    private Integer stock;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(name = "create_by")
    private Long createBy;

    @Column(name = "update_by")
    private Long updateBy;

    @Column(name = "deleted", columnDefinition = "tinyint(1) DEFAULT 0 COMMENT '软删除标记：0未删除|1已删除'")
    private Boolean deleted = false;

    @JsonIgnore
    @OneToMany(mappedBy = "device")
    private List<Apply> applications;

    @JsonIgnore
    @OneToMany(mappedBy = "device")
    private List<BorrowRecord> borrowRecords;

    @JsonIgnore
    @OneToMany(mappedBy = "device")
    private List<Repair> repairs;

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

    // Getters and Setters
    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public Lab getLab() {
        return lab;
    }

    public void setLab(Lab lab) {
        this.lab = lab;
    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
        if (manager != null) {
            this.managerName = manager.getRealName();
        } else {
            this.managerName = null;
        }
    }

    public String getManagerName() {
        if (manager != null) {
            return manager.getRealName();
        }
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getEnableDate() {
        return enableDate;
    }

    public void setEnableDate(LocalDate enableDate) {
        this.enableDate = enableDate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDeviceTypeCategory() {
        return deviceTypeCategory;
    }

    public void setDeviceTypeCategory(String deviceTypeCategory) {
        this.deviceTypeCategory = deviceTypeCategory;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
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

    public List<Apply> getApplications() {
        return applications;
    }

    public void setApplications(List<Apply> applications) {
        this.applications = applications;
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
}