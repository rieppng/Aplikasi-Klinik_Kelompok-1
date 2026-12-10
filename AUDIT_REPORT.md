# Laporan Audit Bug — AplikasiKlinik (Sinkron Terakhir)

| Field | Keterangan |
|---|---|
| **Proyek** | Sistem Informasi Klinik `com.mycompany.aplikasiklinik` |
| **Diperbarui** | 10 Desember 2026 |
| **Akuan kebenaran** | `src/`, `pom.xml`, `klinik_db (FINAL).sql`, `seed.sql`, `PRD.md` |
| **Metode** | Telaah statis kode terakhir + pencocokan skema/seed + verifikasi build |
| **Status build** | `mvn -q -DskipTests clean compile` → berhasil; `mvn -q -DskipTests clean package` → berhasil |
| **Catatan SQL** | `klinik_db (FINAL).sql` dan `seed.sql` diperiksa sebagai teks; **belum diimpor ke server MySQL lokal** dalam sesi ini |

Laporan ini memisahkan **temuan yang sudah diperbaiki di kode terakhir** dari **temuan/risiko yang masih terbuka**. ID lama (AUD-001 … AUD-020) dipertahankan agar dapat ditelusur dari versi laporan sebelumnya.

---

## 1. Ringkasan eksekutif

- Alur kritis pendaftaran → konsultasi → resep/farmasi → tagihan/kasir sudah memakai **transaksi database** dan berjalan di luar EDT untuk operasi berat.
- Autentikasi sudah memakai **PBKDF2** (`PasswordUtil`), termasuk dukungan upgrade password lama yang masih plain text.
- Seluruh DAO sudah melempar `DataAccessException` dengan pesan kontekstual; tidak lagi menelan `SQLException` dengan `printStackTrace`.
- Kontroller dibuat **sesuai role** saat login, dan timer auto-refresh dihentikan saat logout.
- UI sudah dimodernisasi melalui `UITheme` (font, warna, padding, renderer tabel, status, mata uang, tanggal).
- Skema `medical_records.consultation_fee` yang `NOT NULL` sudah diikuti oleh entity/DAO dan seeder.
- **Risiko yang masih nyata**: nomor antrean masih `MAX+1`, N+1 query belum dioptimasi, belum ada connection pool, sebagian query baca masih di EDT, dan belum ada fitur lanjutan klinik (jadwal, asuransi, laporan, audit log).

---

## 2. Temuan yang SUDAH DIPERBAIKI

| ID | Masalah lama | Bukti perbaikan di kode/SQL terakhir | Status |
|---|---|---|---|
| AUD-001 | Simpan rekam medis, resep, layanan, tagihan, status tanpa transaksi | `DoctorController.saveMedicalRecord` memakai `DatabaseConnection.beginTransaction()`, commit/rollback, dan overload DAO ber-`Connection`: `MedicalRecordDAO.addMedicalRecord(Connection, …)`, `PrescriptionItemDAO.addPrescriptionItem(Connection, …)`, `AppointmentServiceDAO.addAppointmentService(Connection, …)`, `BillDAO.createBill(Connection, …)`, `AppointmentDAO.updateStatus(Connection, …)` | **Selesai** |
| AUD-002 | Pasien lama didaftarkan ulang; gender hardcode `"L"` | `ReceptionistController.registerPatientAndAppointment` memakai `getExistingPatientId()`, fallback cek NIK, `getSelectedGender()`, validasi tanggal/berat/tinggi; transaksi pasien+appointment | **Selesai** |
| AUD-003 | Appointment tidak menjadi `COMPLETED` setelah bayar | `CashierController.processPayment` memanggil `billDAO.markAsPaid(conn, …)` lalu `appointmentDAO.updateStatus(conn, …, "COMPLETED")` dalam satu transaksi; `BillDAO.markAsPaid` idempoten (`WHERE is_paid = 0`) | **Selesai** |
| AUD-004 | Hapus item resep salah indeks saat tabel campuran obat+layanan | `DoctorController` memiliki `tempRows` yang memetakan baris tabel ke objek asli; penghapusan memakai referensi objek | **Selesai** |
| AUD-005 | Proses resep hanya baris pertama; stok/status tidak atomik | `InventoryController.processIncomingPrescriptions` memakai `getSelectedRow()`, transaksi, `MedicationDAO.updateStock(Connection, …)` atomik (`stock_quantity >= qty`), update status resep, lalu status appointment | **Selesai** |
| AUD-006 | Password plain text; field password terlihat; koneksi sulit dikonfigurasi | `PasswordUtil` (PBKDF2), `UserDAO.login/addUser/updatePassword`, `AdminPanel.txtNewPassword` & `txtDoctorPassword` = `JPasswordField`, `DatabaseConnection` mendukung env/system property, `seed.sql` menyimpan hash PBKDF2 | **Selesai (dengan catatan)** |
| AUD-007 | DAO menelan `SQLException` | `model/db/DataAccessException.java`; semua DAO melempar exception berpesan; `Main` memasang uncaught handler; controller menampilkan dialog error | **Selesai** |
| AUD-008 | Timer tidak dihentikan saat logout | `LoginController.stopAllAutoRefresh()` memanggil `stopAutoRefresh()` dari controller yang dibuat; daftar `stopTasks` dikosongkan saat logout | **Selesai** |
| AUD-009 | Semua controller dibuat untuk semua role | `LoginController.initializeSubControllers` membuat controller hanya untuk role aktif (`SUPERADMIN`, `RECEPTIONIST`, `DOCTOR`, `PHARMACIST`, `CASHIER`) | **Selesai (sebagian)** |
| AUD-010 | `consultation_service_fee_id` tidak diisi / risiko FK | `AppointmentDAO.addAppointment` mengirim `NULL` saat nilai 0; skema `klinik_db (FINAL).sql` mendefinisikan kolom `NULL` dan **tidak** memiliki FK ke `service_fees`; `seed.sql` mengisi ID layanan konsultasi | **Selesai** |
| AUD-011 | NPE saat daftar obat kosong di dialog resep | `DoctorController.showAddMedicationDialog` mengecek `meds.isEmpty()` dan `med != null` sebelum memakai obat | **Selesai** |
| AUD-012 | Harga/biaya negatif saat update layanan/dokter | `AdminController.updateServiceFee`, `addDoctor`, `updateDoctor` menolak nilai negatif | **Selesai** |
| AUD-013 | `UserRole.valueOf` dapat meng-crash login | `UserDAO.parseRole` menangani null/nilai invalid dengan `DataAccessException`; `LoginController` menangkapnya | **Selesai** |
| AUD-015 | Query DB dan PDF di EDT | `SwingWorker` dipakai di `DoctorController` (load antrean & simpan), `ReceptionistController` (load antrean & daftar), `InventoryController` (load resep & proses), `CashierController` (load tagihan, bayar, PDF) | **Selesai (sebagian)** |
| AUD-017 | Window listener rapuh/berpotensi NPE | `DoctorController.setupWindowClosingListener` melakukan null-check `getWindowAncestor` | **Selesai** |
| AUD-018 | `removeIf` menghapus semua item layanan yang mirip | Penghapusan resep/layanan memakai `tempRows` + referensi objek | **Selesai** |
| AUD-019 | `PatientDAO.getAllPatients` placeholder kosong | Implementasi query nyata `SELECT * FROM patients ORDER BY name ASC` | **Selesai** |
| AUD-020 | `System.exit` tanpa konfirmasi, koneksi minim opsi, sesi tidak thread-safe | `LoginView` konfirmasi keluar; `DatabaseConnection` memuat URL/user/password dari system property/env + parameter SSL/timezone; `SessionManager` thread-safe | **Selesai (sebagian)** |
| SKEMA | `medical_records.consultation_fee NOT NULL` tidak dikirim DAO | `MedicalRecord` memiliki field `consultationFee`; `MedicalRecordDAO.addMedicalRecord` menyertakan kolom; `seed.sql` mengisi nilai | **Selesai** |
| UI | Tampilan/view tidak konsisten dan berpotensi freeze | `util/UITheme.java`, pembaruan seluruh `view/*.java`, `Main.installDefaults()`, renderer status/mata uang/tanggal, `JSplitPane` responsif | **Selesai** |

Catatan untuk AUD-006/AUD-020: nilai **fallback** koneksi masih `root` dengan password kosong di `DatabaseConnection`, tetapi sekarang dapat dioverride via `KLINIK_DB_URL`/`KLINIK_DB_USER`/`KLINIK_DB_PASSWORD` atau system property. Risiko tetap ada jika override tidak digunakan.

---

## 3. Temuan yang MASIH TERBUKA / Risiko Teknis

| ID | Lokasi / komponen | Risiko | Dampak | Rekomendasi |
|---|---|---|---|---|
| AUD-014 | `AppointmentDAO.getNextQueueNumber(Connection, …)` | Memakai `SELECT MAX(queue_number) + 1` | Dua pendaftaran bersamaan dapat mendapat nomor sama; unique key `(doctor_id, date, queue_number)` akan menolak salah satu | Gunakan sequence/counter ter lock, atau retry transaksi saat duplicate key |
| AUD-016 | `CashierController.loadAllBills`, `ReceptionistController.loadQueueList`, `DoctorController.loadWaitingList`, `InventoryController.loadIncomingPrescriptionTable` | N+1 query per baris | Melambat saat data bertambah; semua sudah async, tetapi beban DB tetap tinggi | Query JOIN/batch di DAO |
| OPEN-01 | `Main` / `DatabaseConnection` | Tiap DAO membuka koneksi baru; belum ada connection pool | Overhead koneksi saat refresh berkala | Tambahkan pool (mis. HikariCP) bila dipakai multi-user |
| OPEN-02 | `CashierController.tableSelectionChanged`, `AdminController` load methods | Sebagian query baca masih di EDT | UI dapat tersendat pada data besar | Pindahkan ke `SwingWorker` juga |
| OPEN-03 | `LoginController.initializeSubControllers`, `MainDashboard.showPanel` | Kontroller sesuai role, tetapi belum ada guard otorisasi per aksi | Role masih dapat memanggil method publik controller/view jika direkayasa | Tambahkan pengecekan `SessionManager` di aksi sensitif |
| OPEN-04 | `users.is_active` | Dipakai sebagai status online dokter, bukan status akun | Tidak ada flag aktif/nonaktif akun terpisah | Tambahkan kolom `account_enabled` |
| OPEN-05 | `seed.sql` | Memakai ID tetap | Jika dijalankan pada DB yang sudah berisi data berbeda, `INSERT IGNORE` melewati baris dan child bisa merujuk ID yang tidak sesuai | Jalankan pada DB baru/standar hasil skema FINAL |
| OPEN-06 | `pom.xml` | Tidak ada plugin exec/shade/test | CLI `java -jar` tidak mandiri; belum ada automated test | Tambahkan plugin bila diperlukan |
| GAP-01 | Modul pendaftaran | Belum ada edit/hapus pasien & riwayat kunjungan per pasien | Master data pasien belum lengkap | Fitur lanjutan |
| GAP-02 | Modul antrean | Belum ada appointment terjadwal, batal, reschedule | Hanya walk-in hari ini | Fitur lanjutan |
| GAP-03 | Farmasi | Belum ada batch, expired date, stok minimum/alert | Manajemen stok belum operasional penuh | Fitur lanjutan |
| GAP-04 | Kasir | Hanya tunai; belum asuransi, diskon, pajak, void/refund, nomor kwitansi | Kebutuhan klinik nyata belum terpenuhi | Fitur lanjutan |
| GAP-05 | Administrasi | Belum laporan KPI, audit log, backup | Tidak ada jejak perubahan & analitik | Fitur lanjutan |
| GAP-06 | Keamanan | Fallback kredensial DB masih `root`/kosong; tanpa audit log | Risiko jika dipakai produksi | Wajib override kredensial & tambah audit |

---

## 4. Status per modul (kode terakhir)

| Modul | Status | Ringkasan |
|---|---|---|
| Login & sesi | Stabil | Hash PBKDF2, upgrade password lama, sesi thread-safe, logout membersihkan sesi & timer |
| Pendaftaran & antrean | Stabil | Pasien lama dipakai ulang, gender valid, transaksi pasien+appointment, nomor antrean rawan race |
| Konsultasi & rekam medis | Stabil | Satu transaksi untuk MR+resep+layanan+tagihan+status; item resep berbasis referensi |
| Farmasi & inventori | Stabil | Resep terpilih, stok atomik, status atomik; UI daftar resep async |
| Tagihan & kasir | Stabil | Tagihan idempoten, status `COMPLETED`, PDF async; sebagian baca masih EDT |
| Administrasi | Stabil sebagian | CRUD poli/layanan, tambah/update dokter, arsip MR; belum edit user & laporan |
| UI/UX | Stabil | Tema terpusat, layout responsif, renderer tabel, feedback konsisten |
| Database | Stabil | 10 tabel, FK sesuai urutan, seed idempoten; belum diverifikasi import lokal |

---

## 5. Verifikasi yang sudah dilakukan

- `mvn -q -DskipTests clean compile` → berhasil.
- `mvn -q -DskipTests clean package` → berhasil, menghasilkan `target/AplikasiKlinik-1.0-SNAPSHOT.jar`.
- Pencarian statis: tidak ada lagi pola lama `getValueAt(0, 5)`, gender hardcode `"L"`, `tempPrescriptionList.remove(selectedRow)`, atau `printStackTrace` di `model/dao`.
- Pencocokan manual: `MedicalRecordDAO` mengirim `consultation_fee` sesuai skema; `seed.sql` mengisi kolom tersebut.

**Belum dilakukan**: import SQL ke MySQL/XAMPP dan uji fungsional end-to-end di GUI. Lihat `README.md` untuk langkah setup dan uji manual.

---

## 6. Checklist audit

- [x] Sumber kebenaran diperbarui ke kode/SQL terakhir
- [x] Temuan lama dibedakan menjadi **Selesai** dan **Terbuka**
- [x] Tidak ada klaim selesai tanpa bukti file/kode
- [x] Risiko teknis dan gap operasional dicatat terpisah
- [x] Status build diverifikasi
