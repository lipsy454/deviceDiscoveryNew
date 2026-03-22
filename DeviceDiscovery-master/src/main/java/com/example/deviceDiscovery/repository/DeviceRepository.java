package com.example.deviceDiscovery.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deviceDiscovery.model.Device;

public interface DeviceRepository extends JpaRepository<Device, Long> {
}
