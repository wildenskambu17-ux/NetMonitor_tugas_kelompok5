# NetMonitor

**Pengembangan Sistem Monitoring Perangkat Jaringan Berbasis Multi-Protokol Menggunakan Bridge Pattern (Java)**

Tugas Kelompok Pemrograman Berorientasi Objek, Pertemuan 10 (Bridge Pattern)
Program Studi Teknik Informatika, Universitas Muhammadiyah Sorong

---

## Deskripsi

NetMonitor adalah aplikasi konsol berbasis Java untuk memantau kondisi perangkat jaringan kampus, yaitu **router**, **access point**, dan **server**. Setiap perangkat dapat dipantau dengan metode komunikasi yang berbeda, yaitu **SNMP**, **SSH**, atau **HTTP REST API**, dalam satu aplikasi.

### Masalah yang diselesaikan

Setiap jenis perangkat memiliki metrik yang berbeda, dan setiap metode komunikasi memiliki cara kerja yang berbeda. Jika setiap kombinasi dibuat sebagai kelas tersendiri (pewarisan biasa), 3 perangkat x 3 protokol menghasilkan **9 kelas** dengan kode yang berulang, dan penambahan satu protokol baru memaksa pembuatan kelas baru untuk setiap perangkat.

### Solusi: Bridge Pattern

Jenis perangkat (abstraksi) dan metode komunikasi (implementasi) dipisahkan menjadi dua hierarki yang berkembang sendiri-sendiri, lalu dihubungkan lewat satu atribut (jembatan). Hasilnya hanya **6 kelas** (3 + 3), dan protokol atau perangkat baru cukup **1 kelas**.

| Skenario | Pewarisan biasa | Bridge Pattern |
|---|---|---|
| 3 perangkat x 3 protokol | 9 kelas | 6 kelas |
| Tambah protokol Telnet | +3 kelas | +1 kelas |
| Tambah perangkat Switch | +3 kelas | +1 kelas |

## Fitur

- Memilih jenis perangkat dan metode komunikasi lewat menu interaktif.
- Menampilkan nilai metrik beserta status **NORMAL**, **WARNING**, **CRITICAL**, atau **DOWN**.
- Menampilkan bentuk permintaan khas tiap protokol (OID untuk SNMP, perintah untuk SSH, endpoint untuk REST).
- Mengganti protokol saat program berjalan tanpa membuat objek monitor baru.
- Log peringatan tanpa entri ganda.
- Mode demo otomatis untuk menunjukkan seluruh kombinasi perangkat dan protokol.
- Bukti ekstensibilitas: `TelnetProtocol` ditambahkan tanpa mengubah kelas perangkat.

## Peran Kelas dalam Bridge Pattern

| Peran | Kelas |
|---|---|
| Abstraction | `DeviceMonitor` |
| Refined Abstraction | `RouterMonitor`, `AccessPointMonitor`, `ServerMonitor` |
| Implementor | `MonitoringProtocol` (interface) |
| Concrete Implementor | `SNMPProtocol`, `SSHProtocol`, `HttpRestProtocol` |
| Jembatan | atribut `protocol` di dalam `DeviceMonitor` |

Metrik yang dipantau:

| Monitor | Metrik |
|---|---|
| `RouterMonitor` | Trafik masuk, trafik keluar, uptime |
| `AccessPointMonitor` | Jumlah klien terhubung, kekuatan sinyal |
| `ServerMonitor` | Penggunaan CPU, RAM, disk |

## Diagram Kelas

![Diagram Kelas NetMonitor](diagram-kelas.png)

Garis merah adalah jembatan: atribut `protocol` di dalam `DeviceMonitor` yang menghubungkan sisi abstraksi (jenis perangkat) dengan sisi implementasi (protokol). Garis putus-putus menunjukkan kelas yang mengimplementasikan interface `MonitoringProtocol`.

## Struktur Proyek

```
NetMonitor/
  README.md
  .gitignore
  src/netmonitor/
    Main.java                  menu interaktif dan mode demo
    model/                     Status, MetricSpec, MetricResult, MonitoringReport
    monitor/                   DeviceMonitor, RouterMonitor, AccessPointMonitor, ServerMonitor
    protocol/                  MonitoringProtocol, SNMPProtocol, SSHProtocol,
                               HttpRestProtocol, SimulatedData
    extension/                 TelnetProtocol (bukti ekstensibilitas)
```

## Cara Menjalankan

**Kebutuhan:** Windows dengan JDK 17 atau lebih baru. Cek di PowerShell dengan `java -version` dan `javac -version`.

**1. Unduh proyek**

Klik tombol hijau **Code > Download ZIP**, lalu ekstrak. Atau pakai Git:

```powershell
https://github.com/wildenskambu17-ux/NetMonitor_tugas_kelompok5
```

**2. Buka PowerShell di folder `NetMonitor`**

Buka folder `NetMonitor` (yang berisi `src` dan `README.md`) di File Explorer, klik bilah alamat, ketik `powershell`, lalu tekan Enter. Atau pindah folder secara manual, misalnya:

```powershell
cd C:\Users\User\Documents\NetMonitor_tugas_kelompok5
```

**3. Kompilasi**

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

Kalau tidak ada pesan apa pun setelah `javac`, berarti kompilasi berhasil.

**4. Jalankan**

Menu interaktif:

```powershell
java -cp out netmonitor.Main
```

Demo otomatis (semua kombinasi perangkat x protokol):

```powershell
java -cp out netmonitor.Main demo
```

**Lewat VS Code:** buka folder `NetMonitor`, buka `src/netmonitor/Main.java`, lalu klik **Run** di atas method `main`.

## Contoh Keluaran

Server yang sama dibaca lewat tiga protokol. Nilainya sama, tetapi bentuk permintaannya berbeda:

```
[Server] Server-SIAKAD (192.168.1.10) via SNMP -> STATUS: WARNING
   Penggunaan CPU    :     52.5 %     [NORMAL]
      permintaan: SNMP GET 1.3.6.1.4.1.2021.11.9.0 @192.168.1.10 (community=public)

[Server] Server-SIAKAD (192.168.1.10) via SSH -> STATUS: WARNING
   Penggunaan CPU    :     52.5 %     [NORMAL]
      permintaan: ssh admin@192.168.1.10 "top -bn1 | grep 'Cpu(s)'"

[Server] Server-SIAKAD (192.168.1.10) via HTTP REST API -> STATUS: WARNING
   Penggunaan CPU    :     52.5 %     [NORMAL]
      permintaan: GET http://192.168.1.10/api/v1/metrics/cpu  (Accept: application/json)
```

## Catatan Prototipe

- Koneksi ke perangkat **disimulasikan**. Data metrik dibangkitkan oleh kelas `SimulatedData` secara deterministik, sehingga hasil demo selalu sama dan tidak memerlukan perangkat jaringan sungguhan.
- Alamat IP yang berakhiran `.99` disimulasikan sebagai perangkat yang mati (status DOWN).
- Fokus tugas ada pada penerapan Bridge Pattern, bukan pada koneksi jaringan sungguhan.

## Pengembangan Selanjutnya

- Mengganti `SimulatedData` dengan pustaka sungguhan (SNMP4J untuk SNMP, JSch untuk SSH, `java.net.http.HttpClient` untuk REST). Cukup mengubah kelas protokol, kelas perangkat tidak perlu diubah.
- Antarmuka grafis atau dasbor web.
- Notifikasi otomatis (email atau WhatsApp) dan penyimpanan riwayat ke database.
- Pemantauan terjadwal untuk beberapa perangkat sekaligus.

## Pembagian Peran

| Nama | NIM | Peran dan tanggung jawab |
|---|---|---|
| Wildens Marsel T. Kambu         | 202555202030 | Antarmuka dan demo: `Main` (menu dan mode demo), `SimulatedData`, video demo, serta pengelolaan repositori GitHub dan README |
| Rasel Renata S. Liey            | 202555202024 | Abstraksi: `DeviceMonitor`, `RouterMonitor`, `AccessPointMonitor`, `ServerMonitor`, serta slide presentasi |
| Maria Frisca Jannueth Betaubun  | 202555202172 | Implementasi protokol: `MonitoringProtocol`, `SNMPProtocol`, `SSHProtocol`, `HttpRestProtocol`, serta laporan teknis |

## Identitas

Mata kuliah     : Pemrograman Berorientasi Objek

Kelas           : 3B

Dosen pengampu  : Ermin.S.Kom., M.Kom.

Universitas Muhammadiyah Sorong, 2026
