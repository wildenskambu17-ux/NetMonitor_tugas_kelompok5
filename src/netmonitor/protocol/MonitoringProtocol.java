package netmonitor.protocol;

import netmonitor.model.MetricSpec;

/**
 * IMPLEMENTOR pada Bridge Pattern.
 * Mendefinisikan cara berkomunikasi dengan perangkat, tanpa peduli jenis perangkatnya.
 */
public interface MonitoringProtocol {

    /** Nama protokol, contoh: "SNMP". */
    String getName();

    /** Cek apakah perangkat dapat dijangkau lewat protokol ini. */
    boolean isReachable(String host);

    /** Bentuk permintaan khas protokol ini (hanya untuk ditampilkan/dilog). */
    String buildRequest(String host, MetricSpec spec);

    /** Membaca nilai satu metrik dari perangkat. */
    double read(String host, MetricSpec spec, int tick);
}
