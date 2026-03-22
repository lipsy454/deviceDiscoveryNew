package com.example.deviceDiscovery.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String deviceName;
    private String description;
    private String osDetails;
    private String uptime;
    private String location;

    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL)
    private List<NetworkInterface> interfaces;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOsDetails() { return osDetails; }
    public void setOsDetails(String osDetails) { this.osDetails = osDetails; }

    public String getUptime() { return uptime; }
    public void setUptime(String uptime) { this.uptime = uptime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public List<NetworkInterface> getInterfaces() { return interfaces; }
    public void setInterfaces(List<NetworkInterface> interfaces) {
        this.interfaces = interfaces;
    }
}
