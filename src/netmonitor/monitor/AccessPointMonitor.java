package netmonitor.monitor;

import netmonitor.model.MetricSpec;
import netmonitor.protocol.MonitoringProtocol;
import java.util.List;

/** Refined Abstraction: memantau access point (jumlah klien dan kekuatan sinyal). */
public class AccessPointMonitor extends DeviceMonitor {

    public AccessPointMonitor(String name, String host, MonitoringProtocol protocol) {
        super(name, host, protocol);
    }

    @Override public String getDeviceType() { return "Access Point"; }

    @Override
    protected List<MetricSpec> getMetricSpecs() {
        return List.of(
                new MetricSpec("clients", "Klien terhubung", "klien", 0, 60, 40, 50, true),
                new MetricSpec("signal",  "Kekuatan sinyal", "%",     10, 100, 40, 20, false));
    }
}
