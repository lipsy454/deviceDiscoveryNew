package com.example.deviceDiscovery.service;

import org.snmp4j.*;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.mp.SnmpConstants;
import org.snmp4j.smi.*;
import org.snmp4j.transport.DefaultUdpTransportMapping;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SnmpDiscoveryService {

    public Map<String, String> discoverSystemAndInterfaces(String ip, String community)
            throws Exception {

        Map<String, String> result = new HashMap<>();

        TransportMapping<UdpAddress> transport =
                new DefaultUdpTransportMapping();
        transport.listen();

        CommunityTarget<UdpAddress> target = new CommunityTarget<>();
        target.setCommunity(new OctetString(community));
        target.setAddress(new UdpAddress(ip + "/161"));
        target.setVersion(SnmpConstants.version2c);
        target.setTimeout(3000);
        target.setRetries(1);

        Snmp snmp = new Snmp(transport);

        // 🔹 SYSTEM OIDS
        String[] systemOids = {
                "1.3.6.1.2.1.1.1.0",
                "1.3.6.1.2.1.1.3.0",
                "1.3.6.1.2.1.1.5.0",
                "1.3.6.1.2.1.1.6.0"
        };

        PDU sysPdu = new PDU();
        for (String oid : systemOids) {
            sysPdu.add(new VariableBinding(new OID(oid)));
        }
        sysPdu.setType(PDU.GET);

        ResponseEvent<?> sysResponse = snmp.send(sysPdu, target);

        if (sysResponse.getResponse() != null) {
            for (VariableBinding vb : sysResponse.getResponse().getVariableBindings()) {
                result.put(vb.getOid().toString(), vb.getVariable().toString());
            }
        }

        // 🔹 INTERFACES (IF-MIB::ifDescr)
        OID ifDescrOid = new OID("1.3.6.1.2.1.2.2.1.2");
        PDU pdu = new PDU();
        pdu.add(new VariableBinding(ifDescrOid));
        pdu.setType(PDU.GETNEXT);

        boolean finished = false;
        while (!finished) {
            ResponseEvent<?> response = snmp.send(pdu, target);
            if (response.getResponse() == null) break;

            VariableBinding vb = response.getResponse().get(0);
            if (!vb.getOid().startsWith(ifDescrOid)) {
                finished = true;
            } else {
                result.put(vb.getOid().toString(), vb.getVariable().toString());
                pdu.set(0, vb);
            }
        }

        snmp.close();
        transport.close();

        return result;
    }
}
