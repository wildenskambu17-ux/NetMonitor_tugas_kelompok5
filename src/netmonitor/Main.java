package netmonitor;

import netmonitor.extension.TelnetProtocol;
import netmonitor.model.*;
import netmonitor.monitor.*;
import netmonitor.protocol.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * NetMonitor - Sistem Monitoring Perangkat Jaringan Multi-Protokol (Bridge Pattern).
 *
 * Cara menjalankan:
 *   java -cp out netmonitor.Main          -> menu interaktif
 *   java -cp out netmonitor.Main demo     -> demo otomatis (semua kombinasi 3 x 3 + ekstensi Telnet)
 */
public class Main {

    private static int tick = 1;
    private static final List<String> LOG = new ArrayList<>();

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            runDemo();
        } else {
            runMenu();
        }
    }

    // ---------------------------------------------------------------- DEMO

    private static void runDemo() {
        banner("DEMO 1: SEMUA KOMBINASI PERANGKAT x PROTOKOL (3 x 3 = 9 kombinasi, hanya 6 kelas)");
        MonitoringProtocol[] protocols = { new SNMPProtocol(), new SSHProtocol(), new HttpRestProtocol() };
        for (MonitoringProtocol p : protocols) {
            printReport(new RouterMonitor("Router-Gedung-A", "192.168.1.1", p).check(tick), false);
            printReport(new AccessPointMonitor("AP-Perpustakaan", "192.168.1.20", p).check(tick), false);
            printReport(new ServerMonitor("Server-SIAKAD", "192.168.1.10", p).check(tick), false);
        }

        banner("DEMO 2: DETAIL PERMINTAAN KHAS TIAP PROTOKOL (perangkat sama, protokol beda)");
        for (MonitoringProtocol p : protocols) {
            printReport(new ServerMonitor("Server-SIAKAD", "192.168.1.10", p).check(tick), true);
        }

        banner("DEMO 3: PERANGKAT MATI (DOWN)");
        printReport(new ServerMonitor("Server-Backup", "192.168.1.99", new SNMPProtocol()).check(tick), false);

        banner("DEMO 4: GANTI PROTOKOL SAAT PROGRAM BERJALAN (objek monitor yang sama)");
        DeviceMonitor router = new RouterMonitor("Router-Gedung-A", "192.168.1.1", new SNMPProtocol());
        printReport(router.check(tick), false);
        router.setProtocol(new SSHProtocol());
        printReport(router.check(tick), false);

        banner("DEMO 5: BUKTI EKSTENSIBILITAS, PROTOKOL BARU TELNET TANPA MENGUBAH KELAS PERANGKAT");
        printReport(new RouterMonitor("Router-Gedung-A", "192.168.1.1", new TelnetProtocol()).check(tick), false);
        printReport(new ServerMonitor("Server-SIAKAD", "192.168.1.10", new TelnetProtocol()).check(tick), false);

        banner("LOG PERINGATAN");
        LOG.forEach(System.out::println);
    }

    // ---------------------------------------------------------------- MENU

    private static void runMenu() {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== NetMonitor: Monitoring Perangkat Jaringan UNAMIN ===");
            System.out.println("1. Router");
            System.out.println("2. Access Point");
            System.out.println("3. Server");
            System.out.println("4. Pantau semua perangkat (1 siklus)");
            System.out.println("5. Lihat log peringatan");
            System.out.println("0. Keluar");
            System.out.print("Pilih jenis perangkat: ");
            String pick = in.nextLine().trim();

            if (pick.equals("0")) { System.out.println("Sampai jumpa."); return; }
            if (pick.equals("5")) { showLog(); continue; }
            if (pick.equals("4")) { monitorAll(); continue; }
            if (!pick.matches("[123]")) { System.out.println("Pilihan tidak valid."); continue; }

            MonitoringProtocol protocol = chooseProtocol(in);
            if (protocol == null) { System.out.println("Pilihan protokol tidak valid."); continue; }

            System.out.print("Nama perangkat (kosongkan untuk default): ");
            String name = in.nextLine().trim();
            System.out.print("Alamat IP (kosongkan untuk default): ");
            String host = in.nextLine().trim();

            DeviceMonitor monitor;
            switch (pick) {
                case "1" -> monitor = new RouterMonitor(name.isEmpty() ? "Router-Utama" : name,
                        host.isEmpty() ? "192.168.1.1" : host, protocol);
                case "2" -> monitor = new AccessPointMonitor(name.isEmpty() ? "AP-Lantai-1" : name,
                        host.isEmpty() ? "192.168.1.20" : host, protocol);
                default -> monitor = new ServerMonitor(name.isEmpty() ? "Server-Utama" : name,
                        host.isEmpty() ? "192.168.1.10" : host, protocol);
            }
            tick++;
            printReport(monitor.check(tick), true);
        }
    }

    private static MonitoringProtocol chooseProtocol(Scanner in) {
        System.out.println("Metode komunikasi: 1. SNMP   2. SSH   3. HTTP REST API");
        System.out.print("Pilih protokol: ");
        return switch (in.nextLine().trim()) {
            case "1" -> new SNMPProtocol();
            case "2" -> new SSHProtocol();
            case "3" -> new HttpRestProtocol();
            default -> null;
        };
    }

    private static void monitorAll() {
        tick++;
        List<DeviceMonitor> devices = List.of(
                new RouterMonitor("Router-Gedung-A", "192.168.1.1", new SNMPProtocol()),
                new AccessPointMonitor("AP-Perpustakaan", "192.168.1.20", new HttpRestProtocol()),
                new ServerMonitor("Server-SIAKAD", "192.168.1.10", new SSHProtocol()),
                new ServerMonitor("Server-Backup", "192.168.1.99", new SNMPProtocol()));
        for (DeviceMonitor d : devices) printReport(d.check(tick), false);
    }

    private static void showLog() {
        banner("LOG PERINGATAN");
        if (LOG.isEmpty()) System.out.println("(belum ada peringatan)");
        LOG.forEach(System.out::println);
    }

    // ---------------------------------------------------------------- OUTPUT

    private static void printReport(MonitoringReport r, boolean showRequest) {
        System.out.printf("%n[%s] %s (%s) via %s -> STATUS: %s%n",
                r.deviceType(), r.deviceName(), r.host(), r.protocolName(), r.overall());

        if (r.overall() == Status.DOWN) {
            System.out.println("   Perangkat tidak dapat dijangkau.");
            addLog(String.format("[tick %d] DOWN     %s (%s) via %s", tick, r.deviceName(), r.host(), r.protocolName()));
            return;
        }
        for (MetricResult m : r.results()) {
            System.out.printf("   %-17s : %8.1f %-5s [%s]%n",
                    m.spec().label(), m.value(), m.spec().unit(), m.status());
            if (showRequest) System.out.println("      permintaan: " + m.request());
            if (m.status() == Status.WARNING || m.status() == Status.CRITICAL) {
                addLog(String.format("[tick %d] %-8s %s (%s) %s = %.1f %s",
                        tick, m.status(), r.deviceName(), r.host(), m.spec().label(), m.value(), m.spec().unit()));
            }
        }
    }

    /** Mencatat peringatan; entri yang sama tidak dicatat dua kali. */
    private static void addLog(String entry) {
        if (!LOG.contains(entry)) LOG.add(entry);
    }

    private static void banner(String title) {
        System.out.println("\n" + "=".repeat(78));
        System.out.println(title);
        System.out.println("=".repeat(78));
    }
}
