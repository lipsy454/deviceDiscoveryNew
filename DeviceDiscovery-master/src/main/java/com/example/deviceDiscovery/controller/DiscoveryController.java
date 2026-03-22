package com.example.deviceDiscovery.controller;

import com.example.deviceDiscovery.cache.DiscoveryCache;
import com.example.deviceDiscovery.model.Device;
import com.example.deviceDiscovery.service.PersistenceService;
import com.example.deviceDiscovery.service.SnmpDiscoveryService;
import com.example.deviceDiscovery.service.SshDiscoveryService;
import com.example.deviceDiscovery.transform.DeviceTransformer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class DiscoveryController {

    private final SnmpDiscoveryService snmpService;
    private final SshDiscoveryService sshService;
    private final DiscoveryCache cache;
    private final DeviceTransformer transformer;
    private final PersistenceService persistenceService;

    public DiscoveryController(
            SnmpDiscoveryService snmpService,
            SshDiscoveryService sshService,
            DiscoveryCache cache,
            DeviceTransformer transformer,
            PersistenceService persistenceService) {

        this.snmpService = snmpService;
        this.sshService = sshService;
        this.cache = cache;
        this.transformer = transformer;
        this.persistenceService = persistenceService;
    }

    // 🔹 SNMP + SSH discovery
    @GetMapping("/discover")
    public String discover() throws Exception {

        // 1️⃣ SNMP system + interfaces
        Map<String, String> snmpData =
                snmpService.discoverSystemAndInterfaces(
                        "127.0.0.1",
                        "public"
                );

        // 2️⃣ SSH OS discovery
        Map<String, String> sshData =
                sshService.discoverOsDetails(
                        "localhost",
                        "lipsy",
                        "Lipsy@2005"
                );

        // 3️⃣ Merge SNMP + SSH data
        Map<String, String> combinedData = new HashMap<>();
        combinedData.putAll(snmpData);
        combinedData.putAll(sshData);

        // 4️⃣ Cache (optional but useful)
        cache.put("lastDiscovery", combinedData);

        // 5️⃣ Transform to Entity
        Device device = transformer.transform(combinedData);

        // 6️⃣ Persist (Device + Interfaces)
        persistenceService.save(device);

        return "Device and Network Interfaces discovered and saved successfully";
    }

    @GetMapping("/devices")
    public List<Device> getAllDevices() {
        return persistenceService.findAll();
    }

    @GetMapping("/devices/{id}")
    public Optional<Device> getDeviceById(@PathVariable Long id) {
        return persistenceService.findById(id);
    }
}
