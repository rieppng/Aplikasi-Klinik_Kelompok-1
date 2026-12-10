-- =====================================================================
-- seed.sql — Data awal AplikasiKlinik
-- ---------------------------------------------------------------------
-- Aman dijalankan berulang kali (INSERT IGNORE / ON DUPLICATE KEY UPDATE).
-- Urutan mengikuti foreign key:
--   medical_specialties -> users -> service_fees -> medications
--   -> patients -> appointments -> medical_records
--   -> prescription_items / appointment_services -> bills
--
-- Prasyarat: jalankan "klinik_db (FINAL).sql" terlebih dahulu.
-- Cara pakai XAMPP: buka phpMyAdmin -> Import -> pilih seed.sql -> Go.
--
-- Akun default (password sudah di-hash PBKDF2):
--   superadmin   / admin123        (Super Admin)
--   resepsionis  / resepsionis123  (Resepsionis)
--   kasir        / kasir123        (Kasir)
--   apoteker     / apoteker123     (Apoteker)
--   dokter_umum  / dokter123       (Dokter Umum)
--   dokter_gigi  / dokter123       (Dokter Gigi)
--   dokter_anak  / dokter123       (Dokter Anak)
--
-- Catatan:
-- - Seeder memakai ID tetap agar relasi konsisten. Cocok untuk database
--   baru/standar hasil "klinik_db (FINAL).sql".
-- - Antrean demo memakai CURDATE() saat seed pertama dijalankan.
--   Jika dijalankan ulang pada hari lain, baris demo tidak berubah (IGNORE).
-- - dr. Andi (dokter_umum) di-seed aktif agar resepsionis dapat langsung
--   memilih dokter saat demo. Dokter lain aktif setelah login.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `klinik_db`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `klinik_db`;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

START TRANSACTION;

-- ---------------------------------------------------------------------
-- 1. Poli / spesialisasi
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `medical_specialties` (`id`, `name`) VALUES
(1, 'Umum'),
(2, 'Gigi'),
(3, 'Anak'),
(4, 'Penyakit Dalam'),
(5, 'Mata');

-- ---------------------------------------------------------------------
-- 2. Pengguna (password hash PBKDF2; lihat daftar akun di header)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `users`
  (`id`, `username`, `password`, `full_name`, `role`, `is_active`, `medical_specialty_id`, `consultation_fee`)
VALUES
(1, 'superadmin',
 'pbkdf2$120000$1YPgxuXRkrgYM66ZNr+Rug==$uxQO32Edu+aw5KDCzDNXbzh0FqXE8cbxm4sk3J7dm3w=',
 'Super Admin', 'SUPERADMIN', 0, 0, 0.00),
(2, 'resepsionis',
 'pbkdf2$120000$REzi9ppv7ySXWj2ZuUk9gg==$gvqIvHIoNtqOzLrh/3aVTm+FBdRYPEyj4stW/DTp75A=',
 'Rina Resepsionis', 'RECEPTIONIST', 0, 0, 0.00),
(3, 'kasir',
 'pbkdf2$120000$7npVHm+SN0q59GQKiLR2iA==$ccGjN4tMPsWKLUAf7/itpeo+KPXSDC7HzCwFoCwI5sw=',
 'Budi Kasir', 'CASHIER', 0, 0, 0.00),
(4, 'apoteker',
 'pbkdf2$120000$/dAr9HuxO6V6IN9MrJB7iA==$v02Nmpo0Y0MUe8JJGVjCrav4V/u04AJ+hfCpwaA56bM=',
 'Siti Apoteker', 'PHARMACIST', 0, 0, 0.00),
(5, 'dokter_umum',
 'pbkdf2$120000$8qqO7krRWuO2qKB1gOylLw==$6HKVQ6RUBpTB5NGg2uPQOvFQ+7NQQ7YuxkyncXRMVOE=',
 'dr. Andi Pratama', 'DOCTOR', 1, 1, 50000.00),
(6, 'dokter_gigi',
 'pbkdf2$120000$8qqO7krRWuO2qKB1gOylLw==$6HKVQ6RUBpTB5NGg2uPQOvFQ+7NQQ7YuxkyncXRMVOE=',
 'drg. Maya Sari', 'DOCTOR', 0, 2, 75000.00),
(7, 'dokter_anak',
 'pbkdf2$120000$8qqO7krRWuO2qKB1gOylLw==$6HKVQ6RUBpTB5NGg2uPQOvFQ+7NQQ7YuxkyncXRMVOE=',
 'dr. Rina Sp.A', 'DOCTOR', 0, 3, 90000.00);

-- ---------------------------------------------------------------------
-- 3. Biaya layanan / tindakan
-- ---------------------------------------------------------------------
INSERT INTO `service_fees` (`id`, `name`, `price`) VALUES
(1, 'Konsultasi Umum', 50000.00),
(2, 'Konsultasi Gigi', 75000.00),
(3, 'Konsultasi Anak', 90000.00),
(4, 'Pemeriksaan Tekanan Darah', 15000.00),
(5, 'Tes Gula Darah', 35000.00),
(6, 'Perawatan Gigi Dasar', 150000.00),
(7, 'Vaksinasi Dasar', 120000.00),
(8, 'Pembersihan Karang Gigi', 200000.00)
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `price` = VALUES(`price`);

-- ---------------------------------------------------------------------
-- 4. Obat / inventori
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `medications`
  (`id`, `name`, `category`, `stock_quantity`, `price`)
VALUES
(1, 'Paracetamol 500mg', 'Tablet', 200, 1000.00),
(2, 'Amoxicillin 500mg', 'Kapsul', 150, 2500.00),
(3, 'Ibuprofen 400mg', 'Tablet', 120, 1500.00),
(4, 'Cetirizine 10mg', 'Tablet', 100, 2000.00),
(5, 'Omeprazole 20mg', 'Kapsul', 80, 3500.00),
(6, 'OBH Combi', 'Sirup', 60, 25000.00),
(7, 'Salep Hydrocortisone', 'Salep', 40, 18000.00),
(8, 'Vitamin C 500mg', 'Tablet', 300, 800.00),
(9, 'Antasida', 'Tablet', 200, 1200.00),
(10, 'Salep Betadine', 'Salep', 50, 22000.00);

-- ---------------------------------------------------------------------
-- 5. Pasien
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `patients`
  (`id`, `name`, `nik`, `birth_date`, `gender`, `address`, `phone_number`)
VALUES
(1, 'Ahmad Fauzi', '3171010101900001', '1990-01-01', 'L',
 'Jl. Melati No. 10, Jakarta', '081234567801'),
(2, 'Siti Aminah', '3171010202920002', '1992-02-02', 'P',
 'Jl. Mawar No. 5, Jakarta', '081234567802'),
(3, 'Budi Santoso', '3171010303850003', '1985-03-03', 'L',
 'Jl. Kenanga No. 8, Jakarta', '081234567803'),
(4, 'Dewi Lestari', '3171010404950004', '1995-04-04', 'P',
 'Jl. Anggrek No. 12, Jakarta', '081234567804'),
(5, 'Rizky Maulana', '3171010505100005', '2010-05-05', 'L',
 'Jl. Dahlia No. 3, Jakarta', '081234567805');

-- ---------------------------------------------------------------------
-- 6. Antrean / appointment demo (tanggal hari ini)
--    Status: WAITING, IN_PHARMACY, IN_CASHIER, COMPLETED
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `appointments`
  (`id`, `patient_id`, `doctor_id`, `date`, `queue_number`,
   `weight`, `height`, `blood_pressure`, `status`, `consultation_service_fee_id`)
VALUES
(1, 1, 5, CURDATE(), 1, 70.0, 170.0, '120/80', 'WAITING', 1),
(2, 2, 6, CURDATE(), 1, 60.0, 160.0, '110/70', 'WAITING', 2),
(3, 3, 5, CURDATE(), 2, 80.0, 175.0, '130/85', 'IN_PHARMACY', 1),
(4, 4, 7, CURDATE(), 1, 50.0, 155.0, '115/75', 'IN_CASHIER', 3),
(5, 5, 7, CURDATE(), 2, 40.0, 145.0, '100/70', 'COMPLETED', 3);

-- ---------------------------------------------------------------------
-- 7. Rekam medis (untuk appointment IN_PHARMACY, IN_CASHIER, COMPLETED)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `medical_records`
  (`id`, `appointment_id`, `symptoms`, `diagnosis`, `treatment`, `consultation_fee`)
VALUES
(1, 3, 'Demam dan batuk sejak 3 hari.', 'ISPA ringan.',
 'Istirahat cukup, obat simptomatik, kontrol bila memburuk.', 50000.00),
(2, 4, 'Nyeri gigi berlubang sejak 1 minggu.', 'Karies dentis.',
 'Pembersihan sementara dan resep analgesik.', 90000.00),
(3, 5, 'Kontrol demam setelah pengobatan.', 'Observasi demam, perbaikan.',
 'Kontrol ulang jika demam kembali.', 90000.00);

-- ---------------------------------------------------------------------
-- 8. Item resep
--    MR 1 -> PENDING (akan diproses apoteker)
--    MR 2 & 3 -> PROCESSED
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `prescription_items`
  (`id`, `medical_record_id`, `medication_id`, `quantity`,
   `price_at_time`, `instructions`, `status`)
VALUES
(1, 1, 1, 10, 1000.00, '3x1 sesudah makan', 'PENDING'),
(2, 1, 2, 10, 2500.00, '3x1 habiskan', 'PENDING'),
(3, 1, 6, 1, 25000.00, '3x1 sendok teh', 'PENDING'),
(4, 2, 3, 6, 1500.00, '2x1 sesudah makan', 'PROCESSED'),
(5, 2, 9, 6, 1200.00, '3x1 sebelum makan', 'PROCESSED'),
(6, 3, 1, 5, 1000.00, '3x1 sesudah makan', 'PROCESSED');

-- ---------------------------------------------------------------------
-- 9. Layanan tambahan pada appointment
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `appointment_services`
  (`id`, `appointment_id`, `service_fee_id`, `quantity`, `price_at_time`)
VALUES
(1, 3, 4, 1, 15000.00),
(2, 4, 6, 1, 150000.00),
(3, 5, 7, 1, 120000.00);

-- ---------------------------------------------------------------------
-- 10. Tagihan
--     Appointment 3: obat 60.000 + tindakan 15.000 + konsultasi 50.000 = 125.000 (belum bayar)
--     Appointment 4: obat 16.200 + tindakan 150.000 + konsultasi 90.000 = 256.200 (belum bayar)
--     Appointment 5: obat 5.000 + tindakan 120.000 + konsultasi 90.000 = 215.000 (lunas)
-- ---------------------------------------------------------------------
INSERT IGNORE INTO `bills`
  (`id`, `appointment_id`, `total_medication_cost`, `consultation_fee`,
   `total_amount`, `is_paid`, `payment_date`, `total_service_cost`)
VALUES
(1, 3, 60000.00, 50000.00, 125000.00, 0, NULL, 15000.00),
(2, 4, 16200.00, 90000.00, 256200.00, 0, NULL, 150000.00),
(3, 5, 5000.00, 90000.00, 215000.00, 1, NOW(), 120000.00);

COMMIT;

-- Ringkasan data demo:
-- - 5 poli, 7 pengguna, 8 layanan, 10 obat, 5 pasien, 5 antrean.
-- - 1 antrean menunggu dokter umum (Ahmad Fauzi).
-- - 1 antrean di farmasi dengan resep PENDING (Budi Santoso).
-- - 1 antrean di kasir dengan tagihan belum dibayar (Dewi Lestari).
-- - 1 antrean selesai dengan tagihan lunas (Rizky Maulana).
