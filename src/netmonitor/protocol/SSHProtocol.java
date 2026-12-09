package netmonitor.protocol;

import netmonitor.model.MetricSpec;
import java.util.Map;

/** Implementasi konkret: komunikasi lewat SSH dengan menjalankan perintah di perangkat (simulasi). */
public class SSHProtocol implements MonitoringProtocol {

    private static final Map<String, String> CMD = Map.of(
            "uptime",      "cat /proc/uptime",
            "traffic_in",  "cat /sys/class/net/eth0/statistics/rx_bytes",
            "traffic_out", "cat /sys/class/net/eth0/statistics/tx_bytes",
            "clients",     "iw dev wlan0 station dump | grep -c Station",
            "signal",      "iw dev wlan0 link | grep signal",
            "cpu",         "top -bn1 | grep 'Cpu(s)'",
            "ram",         "free -m | grep Mem",
            "disk",        "df -h / | tail -1");

    private final String user;

    public SSHProtocol() { this("admin"); }

    public SSHProtocol(String user) { this.user = user; }

    @Override public String getName() { return "SSH"; }

    @Override public boolean isReachable(String host) { return SimulatedData.reachable(host); }

    @Override
    public String buildRequest(String host, MetricSpec spec) {
        return "ssh " + user + "@" + host + " \"" + CMD.getOrDefault(spec.key(), "uname -a") + "\"";
    }

    @Override
    public double read(String host, MetricSpec spec, int tick) {
        return SimulatedData.value(host, spec.key(), spec.min(), spec.max(), tick);
    }
}
