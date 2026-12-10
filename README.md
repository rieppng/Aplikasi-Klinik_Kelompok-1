# AplikasiKlinik — Sistem Informasi Klinik

Aplikasi desktop **Java Swing + MySQL** untuk mengelola operasional klinik secara end-to-end: pendaftaran pasien dan antrean, pemeriksaan dokter, rekam medis, resep dan inventori obat, tagihan, pembayaran tunai, serta cetak kwitansi PDF.

Fitur utama yang benar-benar ada di kode:

- Login per role (`SUPERADMIN`, `RECEPTIONIST`, `DOCTOR`, `PHARMACIST`, `CASHIER`) dengan password di-hash PBKDF2.
- Manajemen staff, poli, biaya layanan, dokter, dan arsip rekam medis (Admin).
- Pendaftaran pasien baru/lama via NIK, pemilihan poli & dokter aktif, antrean harian (Resepsionis).
- Konsultasi dokter: identitas & tanda vital pasien, gejala/diagnosa/tindakan, resep obat, layanan tindakan, pembuatan tagihan (Dokter).
- Inventori obat, daftar resep pending, proses resep dengan pengurangan stok atomik (Apoteker).
- Daftar tagihan, pembayaran tunai + kembalian, kwitansi PDF, penutupan kunjungan (Kasir).
- Transaksi database untuk alur multi-tabel, `SwingWorker` untuk operasi berat, dan tema UI terpusat.

Dokumen pendukung: [`PRD.md`](PRD.md), [`AUDIT_REPORT.md`](AUDIT_REPORT.md).

---

## Tim Pengembang

| Nama | Username GitHub |
|---|---|
| Aulia Arief | `Aulia-Arief` |
| Muhamad Radityo Pratama | `Muhamad_Radityo_Pratama` |
| Nasywa Razhan Deethia | `Nasywa_Razhan_Deethia` |
| Raja Muhammad Varel AP | `Raja-Muhammad-Varel-AP` |

---

## Tech Stack & Dependensi

Berdasarkan [`pom.xml`](pom.xml):

| Item | Nilai |
|---|---|
| GroupId | `com.mycompany` |
| ArtifactId | `AplikasiKlinik` |
| Version | `1.0-SNAPSHOT` |
| Packaging | `jar` |
| Java | `maven.compiler.release = 21` |
| Encoding | UTF-8 |
| Main class | `com.mycompany.aplikasiklinik.Main` (properti `exec.mainClass`) |

Dependensi:

| Library | Versi | Kegunaan |
|---|---|---|
| `com.mysql:mysql-connector-j` | `8.3.0` | Driver MySQL |
| `com.toedter:jcalendar` | `1.4` | Pemilih tanggal lahir (`JDateChooser`) |
| `com.itextpdf:itext7-core` | `7.2.5` (type `pom`) | Inti pembuatan PDF |
| `com.itextpdf:layout` | `7.2.5` | Layout kwitansi PDF |

`pom.xml` **tidak** mendeklarasikan `exec-maven-plugin`, `maven-shade-plugin`, `maven-assembly-plugin`, atau dependency test.

---

## Prasyarat

- JDK 21.
- Maven 3.x.
- MySQL/MariaDB lokal (mis. XAMPP) pada `localhost:3306`.
- Browser untuk phpMyAdmin (opsional, untuk import SQL).

---

## Setup Database (`klinik_db`)

### 1. Jalankan server database

Nyatakan Apache dan MySQL di XAMPP.

### 2. Impor skema

Buka phpMyAdmin → **Import** → pilih [`klinik_db (FINAL).sql`](klinik_db%20%28FINAL%29.sql) → **Go**.

File skema sudah berisi:

```sql
CREATE DATABASE IF NOT EXISTS `klinik_db`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `klinik_db`;
```

serta 10 tabel, index, dan foreign key: `medical_specialties`, `users`, `service_fees`, `medications`, `patients`, `appointments`, `medical_records`, `prescription_items`, `appointment_services`, `bills`.

### 3. Impor data awal

Masih di phpMyAdmin → **Import** → pilih [`seed.sql`](seed.sql) → **Go**.

Seeder aman dijalankan berulang (`INSERT IGNORE` / `ON DUPLICATE KEY UPDATE`), mengikuti urutan foreign key, dan berisi poli, akun, layanan, obat, pasien, antrean demo, rekam medis, resep, layanan, dan tagihan.

### 4. Konfigurasi koneksi

Nilai default di `model/db/DatabaseConnection.java`:

```text
URL      : jdbc:mysql://localhost:3306/klinik_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
Username : root
Password : (kosong)
```

Nilai dapat dioverride tanpa mengubah kode. Prioritas: **system property → environment variable → default**.

System property:

```text
-Dklinik.db.url=jdbc:mysql://localhost:3306/klinik_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
-Dklinik.db.user=root
-Dklinik.db.password=password_anda
```

Environment variable (PowerShell):

```powershell
$env:KLINIK_DB_URL      = "jdbc:mysql://localhost:3306/klinik_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
$env:KLINIK_DB_USER     = "root"
$env:KLINIK_DB_PASSWORD = "password_anda"
```

Jika DB lokal memakai user `root` tanpa password, overrides tidak diperlukan.

---

## Cara Menjalankan Aplikasi

### Kompilasi

```powershell
mvn -q -DskipTests compile
```

### Build paket

```powershell
mvn -q -DskipTests clean package
```

Hasil: `target/AplikasiKlinik-1.0-SNAPSHOT.jar` (jar biasa, belum membungkus dependency).

### Menjalankan

Karena `pom.xml` hanya memiliki properti `exec.mainClass` dan **belum** memasang plugin exec/shade, cara yang paling sesuai dengan struktur proyek saat ini adalah:

1. Buka proyek di IDE Java yang terintegrasi Maven (mis. NetBeans/IntelliJ/Eclipse).
2. Pastikan dependency Maven terunduh.
3. Jalankan class `com.mycompany.aplikasiklinik.Main` sebagai **Java Application** dengan JDK 21.

Catatan: `java -jar target/AplikasiKlinik-1.0-SNAPSHOT.jar` belum akan berjalan mandiri karena dependency (MySQL, JCalendar, iText) tidak ikut dibungkus ke dalam jar.

Jika ingin menjalankan dari CLI, tambahkan `exec-maven-plugin` atau plugin pembungkus dependency ke `pom.xml` terlebih dahulu.

---

## Akun Login Awal & Data Seed

Password pada `seed.sql` sudah disimpan sebagai hash PBKDF2. Berikut kredensial plaintext untuk pengujian:

| Username | Password | Role | Nama |
|---|---|---|---|
| `superadmin` | `admin123` | `SUPERADMIN` | Super Admin |
| `resepsionis` | `resepsionis123` | `RECEPTIONIST` | Rina Resepsionis |
| `kasir` | `kasir123` | `CASHIER` | Budi Kasir |
| `apoteker` | `apoteker123` | `PHARMACIST` | Siti Apoteker |
| `dokter_umum` | `dokter123` | `DOCTOR` | dr. Andi Pratama |
| `dokter_gigi` | `dokter123` | `DOCTOR` | drg. Maya Sari |
| `dokter_anak` | `dokter123` | `DOCTOR` | dr. Rina Sp.A |

`dokter_umum` di-seed dalam keadaan aktif agar resepsionis dapat langsung memilih dokter.

Data demo lainnya: 5 poli, 8 layanan, 10 obat, 5 pasien, 5 antrean pada tanggal seed dijalankan, 3 rekam medis, 6 item resep, 3 layanan tindakan, 3 tagihan (2 belum dibayar, 1 lunas).

Skenario cepat:

- Login `resepsionis` → cari NIK `3171010101900001` → pasien lama terdeteksi.
- Login `dokter_umum` → lihat antrean `Ahmad Fauzi` → mulai periksa → simpan rekam medis.
- Login `apoteker` → proses resep pending (Budi Santoso).
- Login `kasir` → bayar tagihan (Dewi Lestari) → cetak kwitansi.

---

## Struktur Direktori Proyek

```text
.
├── pom.xml
├── klinik_db (FINAL).sql          # skema + FK
├── seed.sql                       # data awal idempoten
├── README.md                      # dokumentasi ini
├── PRD.md                         # product requirements
├── AUDIT_REPORT.md                # hasil audit & status temuan
├── .opencode/
│   └── skills/
│       ├── clinic-code-audit/SKILL.md
│       ├── clinic-prd-generator/SKILL.md
│       └── swing-ui-modernizer/SKILL.md
└── src/main/java/com/mycompany/aplikasiklinik/
    ├── Main.java
    ├── controller/
    │   ├── LoginController.java
    │   ├── AdminController.java
    │   ├── ReceptionistController.java
    │   ├── DoctorController.java
    │   ├── InventoryController.java
    │   └── CashierController.java
    ├── model/
    │   ├── dao/                   # 10 DAO (PreparedStatement + overload transaksi)
    │   ├── db/                    # DatabaseConnection, DataAccessException
    │   └── entity/                # Patient, Appointment, MedicalRecord, Bill, dll.
    ├── util/
    │   ├── SessionManager.java
    │   ├── PasswordUtil.java
    │   └── UITheme.java
    └── view/
        ├── LoginView.java
        ├── MainDashboard.java
        ├── AdminPanel.java
        ├── ReceptionistPanel.java
        ├── DoctorPanel.java
        ├── InventoryPanel.java
        └── CashierPanel.java
```

---

## Verifikasi Build

Perintah berikut sudah dijalankan dan berhasil:

```powershell
mvn -q -DskipTests clean compile
mvn -q -DskipTests clean package
```

Untuk daftar bug yang sudah diperbaiki dan risiko yang masih terbuka, lihat [`AUDIT_REPORT.md`](AUDIT_REPORT.md).
