package netmonitor.monitor;

import netmonitor.model.MetricSpec;
import netmonitor.protocol.MonitoringProtocol;
import java.util.List;

/** Refined Abstraction: memantau router (trafik masuk/keluar dan uptime). */
public class RouterMonitor extends DeviceMonitor {

    public RouterMonitor(String name, String host, MonitoringProtocol protocol) {
        super(name, host, protocol);
    }

    @Override public String getDeviceType() { return "Router"; }

    @Override
    protected List<MetricSpec> getMetricSpecs() {
        return List.of(
                new MetricSpec("traffic_in",  "Trafik masuk",  "Mbps", 5, 98, 70, 90, true),
                new MetricSpec("traffic_out", "Trafik keluar", "Mbps", 5, 98, 70, 90, true),
                new MetricSpec("uptime",      "Uptime",        "jam",  1, 2000, Double.MAX_VALUE, Double.MAX_VALUE, true));
    }
}
