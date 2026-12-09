package netmonitor.protocol;

import java.util.Objects;
import java.util.Random;

/**
 * Pembangkit data simulasi. Prototipe ini tidak terhubung ke perangkat sungguhan,
 * sehingga semua protokol mengambil nilai dari sini. Nilai bersifat deterministik
 * (host + metrik + tick yang sama menghasilkan nilai yang sama), jadi hasil demo bisa diulang.
 */
public final class SimulatedData {

    private SimulatedData() { }

    public static double value(String host, String key, double min, double max, int tick) {
        Random r = new Random(Objects.hash(host, key, tick));
        double v = min + r.nextDouble() * (max - min);
        return Math.round(v * 10.0) / 10.0;
    }

    /** Host berakhiran ".99" disimulasikan sebagai perangkat yang mati. */
    public static boolean reachable(String host) {
        return !host.endsWith(".99");
    }
}
