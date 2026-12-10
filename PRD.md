# PRD — Sistem Informasi Klinik (AplikasiKlinik)

| Field | Keterangan |
|---|---|
| **Nama produk** | Sistem Informasi Klinik "Klinik Sehat Sejahtera" |
| **Jenis** | Aplikasi desktop Java Swing + MySQL |
| **Versi dokumen** | 2.0 (disinkronkan dengan kode terakhir) |
| **Tanggal** | 10 Desember 2026 |
| **Basis kebenaran** | `src/`, `pom.xml`, `klinik_db (FINAL).sql`, `seed.sql`, `AUDIT_REPORT.md` |
| **Status** | Implementasi inti berjalan; sejumlah kebutuhan lanjutan masih terbuka |

> Status requirement: **T** = Terimplementasi di kode saat ini, **T (P)** = Terimplementasi dengan batasan/risiko, **P** = Parsial, **B** = Belum ada. Setiap klaim fitur mengacu ke class/method nyata, bukan asumsi.

---

## 1. Ringkasan Produk

### 1.1 Latar belakang

AplikasiKlinik mengelola operasional klinik dalam satu aplikasi desktop: pendaftaran pasien dan antrean, pemeriksaan dokter, rekam medis, resep dan inventori obat, tagihan, pembayaran, serta cetak kwitansi. Arsitektur yang dipakai: **View–Controller–DAO–Entity**, dengan sesi di `util/SessionManager` dan koneksi/transaksi di `model/db/DatabaseConnection`.

### 1.2 Tujuan

Menyediakan alur end-to-end yang konsisten dari pasien datang hingga pembayaran selesai, dengan transaksi database untuk operasi multi-tabel dan antarmuka yang tidak membekukan EDT.

### 1.3 Ruang lingkup saat ini

**In scope:** login per role, manajemen staff/poli/layanan/dokter, pendaftaran pasien baru/lama, antrean harian, konsultasi dokter, rekam medis, resep obat, layanan tindakan, inventori & proses resep, tagihan, pembayaran tunai, kwitansi PDF, arsip rekam medis, tema UI.

**Out of scope:** appointment terjadwal, asuransi/BPJS, multi-cabang, mobile/web, akuntansi lengkap, audit log, laporan KPI, backup.

---

## 2. Pengguna & Peran

Role berasal dari `model/entity/UserRole.java`: `SUPERADMIN`, `RECEPTIONIST`, `DOCTOR`, `PHARMACIST`, `CASHIER`.

| Role | Panel | Controller yang dibuat saat login | Fitur utama | Status |
|---|---|---|---|---|
| `SUPERADMIN` | `AdminPanel` | `AdminController` | Tambah staff, CRUD poli, CRUD biaya layanan, tambah/update dokter, arsip rekam medis | T |
| `RECEPTIONIST` | `ReceptionistPanel` | `ReceptionistController` | Cari NIK, daftar pasien baru/lama, pilih poli & dokter aktif, antrean harian | T |
| `DOCTOR` | `DoctorPanel` | `DoctorController` | Antrean dokter, mulai periksa, rekam medis, resep, layanan, buat tagihan | T |
| `PHARMACIST` | `InventoryPanel` | `InventoryController` | CRUD obat, resep masuk, kurangi stok, lanjut ke kasir | T |
| `CASHIER` | `CashierPanel` | `CashierController` | Daftar tagihan, bayar tunai, kwitansi PDF | T |

**Penegakan akses:** `LoginController.initializeSubControllers` hanya membuat controller sesuai role. `MainDashboard.showPanel` masih sebagai pengalih tampilan; guard otorisasi per aksi belum ada (lihat `AUDIT_REPORT.md` OPEN-03).

---

## 3. Alur Kerja End-to-End

### 3.1 Login & sesi — T

```text
LoginView → LoginController.handleLogin → UserDAO.login
→ PasswordUtil.verify (PBKDF2; upgrade password lama)
→ SessionManager.setCurrentUser
→ (DOCTOR) updateUserActiveStatus(true) + resetDoctorConsultationStatus
→ MainDashboard + initializeSubControllers(role) + showPanel(role)
→ Logout: stopAutoRefresh semua controller → session logout → dashboard dispose → LoginView baru
```

Bukti: `LoginController.java`, `UserDAO.java`, `PasswordUtil.java`, `SessionManager.java`.

### 3.2 Pendaftaran & antrean — T

```text
Cari NIK (PatientDAO.getPatientByNik) → isi form
→ handleAddToQueue (validasi di EDT)
→ SwingWorker.registerPatientAndAppointment:
     reuse existingPatientId / cek NIK
     → transaksi: addPatient (jika baru) → getNextQueueNumber → addAppointment(WAITING)
→ refresh antrean async
```

Bukti: `ReceptionistController.handleAddToQueue`, `registerPatientAndAppointment`, `AppointmentDAO.addAppointment(Connection, …)`.

### 3.3 Konsultasi & rekam medis — T

```text
loadWaitingList async → pilih pasien → updateStatus(IN_CONSULTATION)
→ tampilkan identitas & tanda vital
→ input gejala/diagnosa/tindakan + tambah obat/layanan
→ SwingWorker.saveMedicalRecord (satu transaksi):
     MedicalRecordDAO.addMedicalRecord(consultation_fee)
     → PrescriptionItemDAO.addPrescriptionItem(PENDING)
     → AppointmentServiceDAO.addAppointmentService
     → BillDAO.createBill
     → AppointmentDAO.updateStatus(IN_PHARMACY / IN_CASHIER)
```

Bukti: `DoctorController.saveMedicalRecord`, `DoctorPanel.setPatientInfo`, `MedicalRecordDAO.addMedicalRecord(Connection, …)`.

### 3.4 Farmasi & inventori — T

```text
loadIncomingPrescriptionTable async (status PENDING)
→ pilih baris resep → konfirmasi
→ SwingWorker.processIncomingPrescriptions (satu transaksi):
     MedicationDAO.updateStock(atomik, cegah negatif)
     → PrescriptionItemDAO.updateStatus(PROCESSED)
     → AppointmentDAO.updateStatus(IN_CASHIER)
```

Bukti: `InventoryController.processIncomingPrescriptions`, `MedicationDAO.updateStock(Connection, …)`.

### 3.5 Tagihan & kasir — T

```text
loadAllBills async → pilih tagihan → detail
→ processPayment: validasi uang → konfirmasi
→ SwingWorker (satu transaksi): BillDAO.markAsPaid(idempoten)
     → AppointmentDAO.updateStatus(COMPLETED)
→ printReceiptAsPdf via SwingWorker + iText7
```

Bukti: `CashierController.processPayment`, `printReceiptAsPdf`, `BillDAO.markAsPaid(Connection, …)`.

### 3.6 Administrasi — T/P

- Staff: tambah user non-dokter; edit/nonaktif/hapus **belum** ada (P).
- Poli: CRUD penuh (T).
- Biaya layanan: CRUD penuh dengan validasi harga ≥ 0 (T).
- Dokter: tambah & update (T).
- Arsip rekam medis: daftar + detail resep/layanan/vital (T).
- Laporan/audit log: **belum** ada (B).

---

## 4. Struktur Data (`klinik_db`)

Berdasarkan `klinik_db (FINAL).sql` (10 tabel, InnoDB, utf8mb4):

| Tabel | Kunci / catatan |
|---|---|
| `medical_specialties` | `id` PK, `name` UNIQUE |
| `users` | `id` PK, `username` UNIQUE; `role` enum `SUPERADMIN/RECEPTIONIST/DOCTOR/PHARMACIST/CASHIER`; `is_active` dipakai sebagai status online dokter |
| `service_fees` | `id` PK; `price` decimal(19,2) |
| `medications` | `id` PK, `name` UNIQUE; `stock_quantity`, `price`, `last_updated` |
| `patients` | `id` PK, `nik` UNIQUE; `birth_date` NOT NULL, `gender` enum `L/P` |
| `appointments` | `id` PK; FK `patient_id`, `doctor_id`; UNIQUE `(doctor_id, date, queue_number)`; `status` enum `WAITING/IN_CONSULTATION/IN_PHARMACY/IN_CASHIER/COMPLETED/CANCELLED`; `consultation_service_fee_id` nullable (tanpa FK) |
| `medical_records` | `id` PK, `appointment_id` UNIQUE + FK; `consultation_fee` NOT NULL; `record_date` default |
| `prescription_items` | `id` PK; FK `medical_record_id`, `medication_id`; `status` (`PENDING`/`PROCESSED`) |
| `appointment_services` | `id` PK; FK `appointment_id`, `service_fee_id`; `price_at_time` |
| `bills` | `id` PK, `appointment_id` UNIQUE + FK; `is_paid`, `payment_date`, `total_service_cost` |

`seed.sql` mengisi data awal dengan urutan FK yang benar dan aman diulang (`INSERT IGNORE` / `ON DUPLICATE KEY UPDATE`).

---

## 5. Functional Requirements

### 5.1 Autentikasi & akses

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-A1 | Login username/password | T | `UserDAO.login` |
| FR-A2 | Logout & sesi bersih | T | `LoginController.setupDashboardLogout`, `SessionManager.logout` |
| FR-A3 | Hash password PBKDF2 | T | `PasswordUtil`, `UserDAO.addUser/updatePassword` |
| FR-A4 | Input password tersembunyi | T | `LoginView`, `AdminPanel` memakai `JPasswordField` |
| FR-A5 | Controller sesuai role | T | `LoginController.initializeSubControllers` |
| FR-A6 | Guard otorisasi per aksi | B | belum ada pengecekan role di method aksi |
| FR-A7 | Status online dokter | T | `updateUserActiveStatus` |

### 5.2 Pasien & pendaftaran

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-P1 | Daftar pasien baru | T | `PatientDAO.addPatient` |
| FR-P2 | Cari pasien via NIK | T | `ReceptionistController.handleSearchByNik` |
| FR-P3 | Reuse pasien lama | T | `getExistingPatientId()` + fallback NIK |
| FR-P4 | Gender sesuai input | T | `getSelectedGender()` |
| FR-P5 | Validasi form dasar | P | wajib isi, tanggal masa depan, berat/tinggi > 0; format NIK belum ketat |
| FR-P6 | Riwayat kunjungan per pasien | B | belum ada UI/DAO khusus |
| FR-P7 | Edit/hapus pasien | B | belum ada |

### 5.3 Antrean & appointment

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-Q1 | Nomor antrean per dokter/tanggal | T (P) | `getNextQueueNumber`; masih `MAX+1` (AUD-014) |
| FR-Q2 | Daftar antrean hari ini | T | `getAppointmentsByDate` |
| FR-Q3 | Pilih poli & dokter aktif | T | `getActiveDoctorsBySpecialtyId` |
| FR-Q4 | Tutup antrean setelah bayar | T | status `COMPLETED` di `CashierController` |
| FR-Q5 | Appointment terjadwal/batal/reschedule | B | enum `CANCELLED` ada, belum ada aksi UI |

### 5.4 Konsultasi & rekam medis

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-M1 | Mulai konsultasi & kunci pasien | T | `DoctorController.startConsultation` |
| FR-M2 | Identitas & tanda vital | T | `DoctorPanel.setPatientInfo` |
| FR-M3 | Rekam medis + biaya konsultasi | T | `MedicalRecordDAO.addMedicalRecord(Connection, …)` |
| FR-M4 | Resep & layanan tindakan | T | `PrescriptionItemDAO`, `AppointmentServiceDAO` |
| FR-M5 | Satu transaksi penyimpanan | T | `DatabaseConnection.beginTransaction()` |
| FR-M6 | Riwayat medis per pasien (dokter) | B | arsip admin saja |
| FR-M7 | Alergi/catatan khusus | B | tidak ada field |

### 5.5 Resep, obat & inventori

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-I1 | CRUD obat | T | `MedicationDAO` |
| FR-I2 | Daftar resep pending | T | `getPendingPrescriptions` |
| FR-I3 | Proses resep terpilih + stok atomik | T | `InventoryController.processIncomingPrescriptions` |
| FR-I4 | Cegah stok negatif | T | `updateStock(... AND stock_quantity >= ?)` |
| FR-I5 | Batch/expired/stok minimum | B | tidak ada field |
| FR-I6 | Alert stok | B | belum ada |

### 5.6 Tagihan & kasir

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-C1 | Tagihan obat+tindakan+konsultasi | T | `BillDAO.createBill`, entity `Bill` |
| FR-C2 | Daftar tagihan | T | `BillDAO.getAllBills` |
| FR-C3 | Pembayaran tunai + kembalian | T | `CashierController.processPayment` |
| FR-C4 | Kwitansi PDF | T | `printReceiptAsPdf` (iText7) |
| FR-C5 | Pembayaran idempoten | T | `markAsPaid(... WHERE is_paid = 0)` |
| FR-C6 | Asuransi/diskon/pajak/void/refund | B | hanya tunai |
| FR-C7 | Nomor kwitansi | B | belum ada |

### 5.7 Administrasi & pendukung

| ID | Requirement | Status | Bukti |
|---|---|---|---|
| FR-AD1 | Tambah staff | T | `AdminController.addUser` |
| FR-AD2 | Edit/nonaktif/hapus user | B | belum ada |
| FR-AD3 | CRUD poli & layanan | T | `MedicalSpecialtyDAO`, `ServiceFeeDAO` |
| FR-AD4 | Tambah/update dokter | T | `AdminController` |
| FR-AD5 | Arsip rekam medis + detail | T | `MedicalRecordDAO` |
| FR-AD6 | Laporan KPI/ekspor | B | belum ada |
| FR-AD7 | Audit log/backup | B | belum ada |
| FR-UI1 | Tema UI konsisten | T | `util/UITheme.java` + semua view |
| FR-UI2 | Renderer status/currency/tanggal | T | `UITheme.apply*Renderer` |
| FR-UI3 | Operasi berat via SwingWorker | T (P) | sebagian query baca masih di EDT |

---

## 6. Non-Functional Requirements

| Aspek | Kondisi kode saat ini |
|---|---|
| **Keamanan** | Password di-hash PBKDF2; fallback kredensial DB masih `root`/kosong tetapi dapat dioverride; belum ada audit log |
| **Integritas data** | Transaksi dipakai pada alur pendaftaran, konsultasi, farmasi, kasir; nomor antrean masih rawan race |
| **Performa** | Operasi berat async; N+1 query masih ada; belum ada connection pool |
| **Reliabilitas** | `DataAccessException` + dialog error; global handler di `Main` |
| **Usability** | UI bertema, layout responsif, status/tanggal/mata uang terbaca jelas |
| **Portabilitas** | Java 21, Maven, MySQL; konfigurasi DB via env/system property |
| **Observability** | `printStackTrace` hanya di handler global; logger terstruktur belum ada |
| **Testing** | Tidak ada test otomatis di `pom.xml` |

---

## 7. Gap Analysis vs Operasional Klinik

1. Antrean hanya walk-in hari ini; belum ada jadwal, slot, batal, reschedule.
2. Riwayat pasien belum tersedia di sisi dokter/resepsionis; master pasien belum bisa diedit.
3. Inventori belum mengenal batch, kadaluarsa, satuan, supplier, stok minimum/alert.
4. Kasir hanya tunai; belum ada asuransi/BPJS, diskon, pajak, void/refund, nomor kwitansi.
5. SDM belum ada edit/nonaktif/reset password; `is_active` masih status online.
6. Belum ada laporan kunjungan/pendapatan/stok, dashboard KPI, ekspor.
7. Belum ada audit log, backup, enkripsi, kontrol akses per aksi.
8. Nomor antrean `MAX+1` dan N+1 query perlu penanganan untuk skala lebih besar.
9. Sebagian query baca masih berjalan di EDT.

---

## 8. Roadmap

### 8.1 Status roadmap sebelumnya

Item P0 lama (transaksi, reuse pasien, `COMPLETED`, hash password, error handling, timer, role controller, NPE, validasi) **sudah selesai** di kode terakhir — lihat `AUDIT_REPORT.md` bagian 2.

### 8.2 Rencana lanjutan

| Prioritas | Item | Acceptance criteria |
|---|---|---|
| **P0 — stabilitas** | Amankan nomor antrean dari race | Tidak ada duplikat nomor saat dua pendaftaran bersamaan |
| P0 | Pindahkan sisa query baca dari EDT | UI tidak tersendat saat seleksi tagihan/load admin |
| P0 | Guard otorisasi per aksi | Role tidak bisa memanggil aksi di luar haknya |
| P0 | Connection pool + verifikasi import SQL | Koneksi efisien; seed dapat dijalankan di XAMPP tanpa error FK |
| **P1 — operasional** | Riwayat & edit pasien | Dokter/resepsionis melihat riwayat; data pasien dapat diperbarui |
| P1 | Laporan dasar & audit log | Laporan kunjungan/pendapatan/stok; perubahan sensitif tercatat |
| P1 | Validasi lanjutan | Format NIK, rentang tekanan darah, nominal uang, harga |
| P1 | Manajemen user lengkap | Edit/nonaktif/reset password |
| **P2 — pengembangan** | Appointment terjadwal + batal/reschedule | Booking hari tertentu tersedia |
| P2 | Multi metode bayar/asuransi/void/refund | Transaksi fleksibel |
| P2 | Batch/expiry/supplier/alert stok | Inventori sesuai praktik klinik |
| P2 | Backup, enkripsi, KPI dashboard | Kesiapan produksi |

---

## 9. Asumsi & Open Questions

**Asumsi terverifikasi dari file:**
- Skema 10 tabel sesuai `klinik_db (FINAL).sql`.
- `patients.nik` UNIQUE; `appointments` UNIQUE `(doctor_id, date, queue_number)`.
- `consultation_service_fee_id` nullable dan **tanpa FK**.
- `is_active` dipakai sebagai status online dokter (`getActiveDoctorsBySpecialtyId` filter `is_active = TRUE`).

**Open questions:**
1. Apakah perlu status akun terpisah dari status online dokter?
2. Apakah klinik menginginkan jadwal appointment atau tetap walk-in?
3. Metode pembayaran selain tunai apa yang wajib didukung?
4. Apakah diperlukan batch/expired date untuk obat?
5. Format NIK yang diwajibkan (panjang/pola)?
6. Kebijakan backup & retensi data?

---

## 10. Lampiran — Peta File

```text
.
├── pom.xml
├── klinik_db (FINAL).sql
├── seed.sql
├── README.md
├── PRD.md
├── AUDIT_REPORT.md
├── .opencode/skills/                clinic-code-audit, clinic-prd-generator, swing-ui-modernizer
└── src/main/java/com/mycompany/aplikasiklinik/
    ├── Main.java
    ├── controller/                  Login, Admin, Receptionist, Doctor, Inventory, Cashier
    ├── model/dao/                   10 DAO
    ├── model/db/                    DatabaseConnection, DataAccessException
    ├── model/entity/                12 entity + enum UserRole
    ├── util/                        SessionManager, PasswordUtil, UITheme
    └── view/                        7 panel/frame Swing
```

State machine appointment aktual:

```text
WAITING → IN_CONSULTATION → IN_PHARMACY (jika ada resep) → IN_CASHIER → COMPLETED
```
