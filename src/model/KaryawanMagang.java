package model;

public class KaryawanMagang extends Karyawan {
    public KaryawanMagang(String nip, String nama, String jabatan, double gajiPokok) {
        super(nip, nama, jabatan, gajiPokok);
    }
    @Override
    public double hitungGajiBersih(double jamLembur, double potongan) {
        double lembur = jamLembur * 15000;
        return gajiPokok + lembur - potongan;
    }
    @Override
    public String getStatusKaryawan() {
        return "Magang";
    }
}