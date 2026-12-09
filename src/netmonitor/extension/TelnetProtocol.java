package netmonitor.extension;

import netmonitor.model.MetricSpec;
import netmonitor.protocol.MonitoringProtocol;
import netmonitor.protocol.SimulatedData;

/**
 * BUKTI EKSTENSIBILITAS: protokol baru (Telnet) cukup 1 kelas ini.
 * Kelas RouterMonitor, AccessPointMonitor, dan ServerMonitor TIDAK diubah sama sekali.
 */
public class TelnetProtocol implements MonitoringProtocol {

    @Override public String getName() { return "Telnet"; }

    @Override public boolean isReachable(String host) { return SimulatedData.reachable(host); }

    @Override
    public String buildRequest(String host, MetricSpec spec) {
        return "telnet " + host + " 23 -> show " + spec.key();
    }

    @Override
    public double read(String host, MetricSpec spec, int tick) {
        return SimulatedData.value(host, spec.key(), spec.min(), spec.max(), tick);
    }
}
