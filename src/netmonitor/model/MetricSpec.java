package netmonitor.model;

/**
 * Spesifikasi satu metrik yang dipantau (nama, satuan, rentang data simulasi, dan ambang batas).
 * higherIsWorse = true  -> nilai makin tinggi makin buruk (contoh: CPU).
 * higherIsWorse = false -> nilai makin rendah makin buruk (contoh: kekuatan sinyal).
 */
public record MetricSpec(String key, String label, String unit,
                         double min, double max,
                         double warn, double crit, boolean higherIsWorse) {

    public Status evaluate(double value) {
        if (higherIsWorse) {
            if (value >= crit) return Status.CRITICAL;
            if (value >= warn) return Status.WARNING;
        } else {
            if (value <= crit) return Status.CRITICAL;
            if (value <= warn) return Status.WARNING;
        }
        return Status.NORMAL;
    }
}
