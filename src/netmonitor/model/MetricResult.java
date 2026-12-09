package netmonitor.model;

/** Hasil pembacaan satu metrik. */
public record MetricResult(MetricSpec spec, double value, Status status, String request) {
}
