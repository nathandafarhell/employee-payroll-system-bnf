package model;

public abstract class Karyawan {
    private String nip;
    private String nama;
    private String jabatan;
    protected double gajiPokok;
    
    public Karyawan(String nip, String nama, String jabatan, double gajiPokok) {
        setNip(nip);
        setNama(nama);
        setJabatan(jabatan);
        setGajiPokok(gajiPokok);
    }
    public String getNip() {
        return nip;
    }
    public void setNip(String nip) {
        if (nip == null || nip.trim().isEmpty()) {
            throw new IllegalArgumentException("NIP Tidak Boleh Kosong!");
        }
        this.nip = nip.trim();
    }
    public String getNama() {
        return nama;
    }
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama Tidak Boleh Kosong!");
        }
        this.nama = nama.trim();
    }
    public String getJabatan() {
        return jabatan;
    }
    public void setJabatan(String jabatan) {
        this.jabatan = jabatan;
    }
    public double getGajiPokok() {
        return gajiPokok;
    }
    public void setGajiPokok(double gajiPokok) {
        if (gajiPokok < 0) {
            throw new IllegalArgumentException("Gaji Pokok Tidak Boleh Kurang dari 0");
        }
        this.gajiPokok = gajiPokok;
    }
    public abstract double hitungGajiBersih(double jamLembur, double potongan);
    public abstract String getStatusKaryawan();
}
