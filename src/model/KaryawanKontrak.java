package model;

public class KaryawanKontrak extends Karyawan {
    private double tunjanganTransport;

    public KaryawanKontrak(String nip, String nama, String jabatan, double gajiPokok, double tunjanganTransport) {
        super(nip, nama, jabatan, gajiPokok);
        setTunjanganTransport(tunjanganTransport);
    }
    public double getTunjanganTransport() { 
        return tunjanganTransport; 
    }
    public void setTunjanganTransport(double tunjanganTransport) {
        if (tunjanganTransport < 0) 
            this.tunjanganTransport = 0;
        else this.tunjanganTransport = tunjanganTransport;
    }
    @Override
    public double hitungGajiBersih(double jamLembur, double potongan) {
        double lembur = jamLembur * 25000;
        return gajiPokok + tunjanganTransport + lembur - potongan;
    }
    @Override
    public String getStatusKaryawan() {
        return "Kontrak";
    }
}