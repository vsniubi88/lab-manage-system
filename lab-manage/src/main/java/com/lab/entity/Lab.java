package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "lab")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "labId")
public class Lab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lab_id")
    private Long labId;

    @Column(name = "lab_name", nullable = false, length = 50)
    private String labName;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "open_time", length = 100)
    private String openTime;

    @ManyToMany
    @JoinTable(
        name = "lab_manager",
        joinColumns = @JoinColumn(name = "lab_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> managers;

    @ManyToMany
    @JoinTable(
        name = "lab_supervisor",
        joinColumns = @JoinColumn(name = "lab_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> supervisors;

    @Column(name = "status")
    private Integer status = 1;

    @JsonIgnore
    @OneToMany(mappedBy = "lab")
    private List<Device> devices;

    // Getters and Setters
    public Long getLabId() {
        return labId;
    }

    public void setLabId(Long labId) {
        this.labId = labId;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOpenTime() {
        return openTime;
    }

    public void setOpenTime(String openTime) {
        this.openTime = openTime;
    }

    public List<User> getManagers() {
        return managers;
    }

    public void setManagers(List<User> managers) {
        this.managers = managers;
    }

    public List<User> getSupervisors() {
        return supervisors;
    }

    public void setSupervisors(List<User> supervisors) {
        this.supervisors = supervisors;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<Device> getDevices() {
        return devices;
    }

    public void setDevices(List<Device> devices) {
        this.devices = devices;
    }
}