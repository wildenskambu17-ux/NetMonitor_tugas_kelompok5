package netmonitor.protocol;

import netmonitor.model.MetricSpec;

/** Implementasi konkret: komunikasi lewat HTTP REST API (simulasi). */
public class HttpRestProtocol implements MonitoringProtocol {

    @Override public String getName() { return "HTTP REST API"; }

    @Override public boolean isReachable(String host) { return SimulatedData.reachable(host); }

    @Override
    public String buildRequest(String host, MetricSpec spec) {
        return "GET http://" + host + "/api/v1/metrics/" + spec.key() + "  (Accept: application/json)";
    }

    @Override
    public double read(String host, MetricSpec spec, int tick) {
        return SimulatedData.value(host, spec.key(), spec.min(), spec.max(), tick);
    }
}
