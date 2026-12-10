package com.mycompany.aplikasiklinik.model.entity;

/**
 * Entitas yang merepresentasikan rekam medis pasien setelah diperiksa oleh dokter.
 * Berisi gejala, diagnosis, dan rencana tindakan.
 * 
 * Catatan: Biaya konsultasi disimpan di sini untuk setiap rekam medis,
 * mengikuti kolom `consultation_fee` pada skema database.
 */
public class MedicalRecord {

    private int id;
    private int appointmentId; // Menghubungkan ke antrian spesifik
    private String symptoms;   // Gejala yang dikeluhkan pasien
    private String diagnosis;  // Diagnosis medis oleh dokter
    private String treatment;  // Tindakan atau terapi yang diberikan
    private double consultationFee; // Biaya konsultasi saat rekam medis dibuat

    /**
     * Konstruktor default (tanpa parameter).
     */
    public MedicalRecord() {}

    /**
     * Konstruktor utama untuk membuat rekam medis dari data inti.
     *
     * @param id ID unik rekam medis.
     * @param appointmentId ID antrian (appointment) terkait.
     * @param symptoms gejala yang dikeluhkan pasien.
     * @param diagnosis diagnosis medis oleh dokter.
     * @param treatment tindakan atau penanganan yang direkomendasikan.
     */
    public MedicalRecord(int id, int appointmentId, String symptoms, String diagnosis, String treatment) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.consultationFee = 0.0;
    }

    /**
     * Konstruktor dengan biaya konsultasi sesuai skema database.
     */
    public MedicalRecord(int id, int appointmentId, String symptoms, String diagnosis, String treatment, double consultationFee) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.consultationFee = consultationFee;
    }

    // --- Getter dan Setter ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }
}