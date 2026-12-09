package netmonitor.monitor;

import netmonitor.model.*;
import netmonitor.protocol.MonitoringProtocol;

import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRAKSI pada Bridge Pattern.
 * Menyimpan referensi ke MonitoringProtocol (inilah "jembatan"-nya).
 * Subkelas hanya menentukan metrik apa yang dipantau untuk jenis perangkatnya.
 */
public abstract class DeviceMonitor {

    protected final String deviceName;
    protected final String host;
    protected MonitoringProtocol protocol;   // jembatan ke sisi implementasi

    protected DeviceMonitor(String deviceName, String host, MonitoringProtocol protocol) {
        this.deviceName = deviceName;
        this.host = host;
        this.protocol = protocol;
    }

    public abstract String getDeviceType();

    protected abstract List<MetricSpec> getMetricSpecs();

    public String getDeviceName() { return deviceName; }

    public String getHost() { return host; }

    /** Protokol dapat diganti saat program berjalan, tanpa membuat objek monitor baru. */
    public void setProtocol(MonitoringProtocol protocol) { this.protocol = protocol; }

    public MonitoringProtocol getProtocol() { return protocol; }

    /** Memeriksa seluruh metrik perangkat lewat protokol yang sedang dipakai. */
    public MonitoringReport check(int tick) {
        List<MetricResult> results = new ArrayList<>();

        if (!protocol.isReachable(host)) {
            return new MonitoringReport(getDeviceType(), deviceName, host,
                    protocol.getName(), Status.DOWN, results);
        }

        Status overall = Status.NORMAL;
        for (MetricSpec spec : getMetricSpecs()) {
            String request = protocol.buildRequest(host, spec);
            double value = protocol.read(host, spec, tick);
            Status status = spec.evaluate(value);
            results.add(new MetricResult(spec, value, status, request));
            if (status.ordinal() > overall.ordinal()) overall = status;
        }
        return new MonitoringReport(getDeviceType(), deviceName, host,
                protocol.getName(), overall, results);
    }
}
