package netmonitor.model;

import java.util.List;

/** Laporan hasil pemeriksaan satu perangkat. */
public record MonitoringReport(String deviceType, String deviceName, String host,
                               String protocolName, Status overall, List<MetricResult> results) {
}
