package model;

public class KaryawanTetap extends Karyawan{
    private double tunjanganJabatan;
    
    public KaryawanTetap(String nip, String nama, String jabatan, double gajiPokok, double tunjanganJabatan) {
        super(nip, nama, jabatan, gajiPokok);
        setTunjanganJabatan(tunjanganJabatan);
    }
    public double getTunjanganJabatan() {
        return tunjanganJabatan;
    }
    public void setTunjanganJabatan(double tunjanganJabatan) {
        if (tunjanganJabatan < 0) 
            this.tunjanganJabatan = 0;
        else 
            this.tunjanganJabatan = tunjanganJabatan;
    }
    @Override
    public double hitungGajiBersih(double jamLembur, double potongan) {
        double lembur = jamLembur * 35000;
        return gajiPokok + tunjanganJabatan +lembur - potongan;
    }
    @Override
    public String getStatusKaryawan() {
        return "Tetap";
    }
}
