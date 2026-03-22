package com.example.deviceDiscovery.service;

import com.jcraft.jsch.*;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Service
public class SshDiscoveryService {

    public Map<String, String> discoverOsDetails(
            String host,
            String username,
            String password) throws Exception {

        Map<String, String> data = new HashMap<>();

        JSch jsch = new JSch();
        Session session = jsch.getSession(username, host, 22);
        session.setPassword(password);
        session.setConfig("StrictHostKeyChecking", "no");
        session.connect(5000);

        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand("systeminfo");
        channel.setInputStream(null);

        InputStream output = channel.getInputStream();
        channel.connect();

        BufferedReader reader = new BufferedReader(new InputStreamReader(output));
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.contains("OS Name")) {
                data.put("osName", line.split(":", 2)[1].trim());
            }
            if (line.contains("OS Version")) {
                data.put("osVersion", line.split(":", 2)[1].trim());
            }
        }

        channel.disconnect();
        session.disconnect();

        return data;
    }
}
