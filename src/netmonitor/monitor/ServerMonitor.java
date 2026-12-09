package netmonitor.monitor;

import netmonitor.model.MetricSpec;
import netmonitor.protocol.MonitoringProtocol;
import java.util.List;

/** Refined Abstraction: memantau server (CPU, RAM, disk). */
public class ServerMonitor extends DeviceMonitor {

    public ServerMonitor(String name, String host, MonitoringProtocol protocol) {
        super(name, host, protocol);
    }

    @Override public String getDeviceType() { return "Server"; }

    @Override
    protected List<MetricSpec> getMetricSpecs() {
        return List.of(
                new MetricSpec("cpu",  "Penggunaan CPU",  "%", 5, 99, 75, 90, true),
                new MetricSpec("ram",  "Penggunaan RAM",  "%", 20, 99, 80, 92, true),
                new MetricSpec("disk", "Penggunaan disk", "%", 30, 99, 80, 92, true));
    }
}
