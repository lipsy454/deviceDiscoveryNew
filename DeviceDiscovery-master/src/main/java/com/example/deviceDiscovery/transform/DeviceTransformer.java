package com.example.deviceDiscovery.transform;

import com.example.deviceDiscovery.model.Device;
import com.example.deviceDiscovery.model.NetworkInterface;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class DeviceTransformer {

    public Device transform(Map<String, String> data) {

        Device device = new Device();

        device.setDeviceName(data.getOrDefault("1.3.6.1.2.1.1.5.0", "UNKNOWN"));
        device.setDescription(data.getOrDefault("1.3.6.1.2.1.1.1.0", "N/A"));
        device.setUptime(data.getOrDefault("1.3.6.1.2.1.1.3.0", "0"));
        device.setLocation(data.getOrDefault("1.3.6.1.2.1.1.6.0", "UNKNOWN"));

        String osName = data.get("osName");
        String osVersion = data.get("osVersion");
        device.setOsDetails(
                (osName != null && osVersion != null)
                        ? osName + " " + osVersion
                        : device.getDescription()
        );

        // 🔹 NETWORK INTERFACES
        List<NetworkInterface> interfaces = new ArrayList<>();

        data.forEach((key, value) -> {
            if (key.startsWith("1.3.6.1.2.1.2.2.1.2")) {
                NetworkInterface ni = new NetworkInterface();
                ni.setName(value);
                ni.setStatus("UP");
                ni.setDevice(device);
                interfaces.add(ni);
            }
        });

        device.setInterfaces(interfaces);

        return device;
    }
}
