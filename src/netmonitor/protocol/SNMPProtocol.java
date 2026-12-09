package netmonitor.protocol;

import netmonitor.model.MetricSpec;
import java.util.Map;

/** Implementasi konkret: komunikasi lewat SNMP (simulasi). */
public class SNMPProtocol implements MonitoringProtocol {

    private static final Map<String, String> OID = Map.of(
            "uptime",      "1.3.6.1.2.1.1.3.0",
            "traffic_in",  "1.3.6.1.2.1.2.2.1.10.1",
            "traffic_out", "1.3.6.1.2.1.2.2.1.16.1",
            "clients",     "1.3.6.1.4.1.9.9.273.1.1.1",
            "signal",      "1.3.6.1.4.1.9.9.273.1.2.1",
            "cpu",         "1.3.6.1.4.1.2021.11.9.0",
            "ram",         "1.3.6.1.4.1.2021.4.6.0",
            "disk",        "1.3.6.1.4.1.2021.9.1.9.1");

    private final String community;

    public SNMPProtocol() { this("public"); }

    public SNMPProtocol(String community) { this.community = community; }

    @Override public String getName() { return "SNMP"; }

    @Override public boolean isReachable(String host) { return SimulatedData.reachable(host); }

    @Override
    public String buildRequest(String host, MetricSpec spec) {
        return "SNMP GET " + OID.getOrDefault(spec.key(), "1.3.6.1.2.1.1.1.0")
                + " @" + host + " (community=" + community + ")";
    }

    @Override
    public double read(String host, MetricSpec spec, int tick) {
        return SimulatedData.value(host, spec.key(), spec.min(), spec.max(), tick);
    }
}
