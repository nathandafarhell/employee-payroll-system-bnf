package model;

import exception.InputTidakValidException;

public class TransaksiGaji implements CetakSlip {
    public static final double TARIF_BPJS = 0.03;        // 3% dari Gaji Pokok
    public static final double PTKP_BULANAN = 4_500_000; // Batas bebas PPh 21 per bulan
    public static final double TARIF_PPH21 = 0.05;       // 5% dari kelebihan di atas PTKP

    private Karyawan karyawan;
    private double jamLembur;
    private double potonganBpjs;
    private double potonganPph21;
    private double potonganLain;
    private double potongan;
    private double totalGaji;
    private String statusBayar;
    private String tanggalBayar;

    public TransaksiGaji(Karyawan karyawan, double jamLembur, double potongan, String statusBayar, String tanggalBayar)
            throws InputTidakValidException {
        this(karyawan, jamLembur, 0, 0, potongan, statusBayar, tanggalBayar);
    }

    public TransaksiGaji(Karyawan karyawan, double jamLembur,
            double potonganBpjs, double potonganPph21, double potonganLain,
            String statusBayar, String tanggalBayar) throws InputTidakValidException {
        if (jamLembur < 0) {
            throw new InputTidakValidException("Jam lembur tidak boleh kurang dari 0!");
        }
        if (potonganBpjs < 0 || potonganPph21 < 0 || potonganLain < 0) {
            throw new InputTidakValidException("Nominal potongan tidak boleh kurang dari 0!");
        }
        this.karyawan = karyawan;
        this.jamLembur = jamLembur;
        this.potonganBpjs = potonganBpjs;
        this.potonganPph21 = potonganPph21;
        this.potonganLain = potonganLain;
        this.potongan = potonganBpjs + potonganPph21 + potonganLain;
        this.statusBayar = statusBayar;
        this.tanggalBayar = tanggalBayar;
        this.totalGaji = hitungTotal();
    }

    public static double hitungBpjsOtomatis(String status, double gajiPokok) {
        if (gajiPokok <= 0 || "Magang".equalsIgnoreCase(status)) {
            return 0;
        }
        return Math.round(gajiPokok * TARIF_BPJS);
    }

    public static double hitungBpjsOtomatis(Karyawan k) {
        if (k == null) return 0;
        return hitungBpjsOtomatis(k.getStatusKaryawan(), k.getGajiPokok());
    }

    public static double hitungPph21Otomatis(String status, double gajiPokok, double tunjangan, double jamLembur) {
        if (gajiPokok <= 0 || "Magang".equalsIgnoreCase(status)) {
            return 0;
        }
        double tarifLembur = "Tetap".equalsIgnoreCase(status) ? 35000
                : ("Kontrak".equalsIgnoreCase(status) ? 25000 : 15000);
        double bruto = gajiPokok + Math.max(0, tunjangan) + (Math.max(0, jamLembur) * tarifLembur);
        if (bruto <= PTKP_BULANAN) {
            return 0;
        }
        return Math.round((bruto - PTKP_BULANAN) * TARIF_PPH21);
    }

    public static double hitungPph21Otomatis(Karyawan k, double jamLembur) {
        if (k == null) return 0;
        double tunjangan = 0;
        if (k instanceof KaryawanTetap) {
            tunjangan = ((KaryawanTetap) k).getTunjanganJabatan();
        } else if (k instanceof KaryawanKontrak) {
            tunjangan = ((KaryawanKontrak) k).getTunjanganTransport();
        }
        return hitungPph21Otomatis(k.getStatusKaryawan(), k.getGajiPokok(), tunjangan, jamLembur);
    }

    public double hitungTotal() {
        return karyawan.hitungGajiBersih(jamLembur, potongan);
    }

    public double hitungTotal(double bonusTambahan) {
        return hitungTotal() + bonusTambahan;
    }

    public Karyawan getKaryawan() { return karyawan; }
    public double getJamLembur() { return jamLembur; }
    public double getPotonganBpjs() { return potonganBpjs; }
    public double getPotonganPph21() { return potonganPph21; }
    public double getPotonganLain() { return potonganLain; }
    public double getPotongan() { return potongan; }
    public double getTotalGaji() { return totalGaji; }
    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }
    public String getTanggalBayar() { return tanggalBayar; }

    @Override
    public String generateSlipText() {
        double lemburRate = karyawan instanceof KaryawanTetap ? 35000 : (karyawan instanceof KaryawanKontrak ? 25000 : 15000);
        double nilaiLembur = jamLembur * lemburRate;
        double tunjangan = 0;
        if (karyawan instanceof KaryawanTetap) {
            tunjangan = ((KaryawanTetap) karyawan).getTunjanganJabatan();
        } else if (karyawan instanceof KaryawanKontrak) {
            tunjangan = ((KaryawanKontrak) karyawan).getTunjanganTransport();
        }
        return "==================================================\n"
             + "          SLIP GAJI KARYAWAN - PT BNF             \n"
             + "==================================================\n"
             + "Tanggal        : " + tanggalBayar + "\n"
             + "NIP            : " + karyawan.getNip() + "\n"
             + "Nama           : " + karyawan.getNama() + "\n"
             + "Jabatan        : " + karyawan.getJabatan() + "\n"
             + "Status Kerja   : " + karyawan.getStatusKaryawan() + "\n"
             + "--------------------------------------------------\n"
             + "Gaji Pokok     : Rp " + String.format("%,.0f", karyawan.getGajiPokok()) + "\n"
             + "Tunjangan      : Rp " + String.format("%,.0f", tunjangan) + "\n"
             + "Lembur (" + jamLembur + " jam): Rp " + String.format("%,.0f", nilaiLembur) + "\n"
             + "BPJS (3%)      : Rp " + String.format("%,.0f", potonganBpjs) + "\n"
             + "PPh 21 (5%)    : Rp " + String.format("%,.0f", potonganPph21) + "\n"
             + "Potongan Lain  : Rp " + String.format("%,.0f", potonganLain) + "\n"
             + "Total Potongan : Rp " + String.format("%,.0f", potongan) + "\n"
             + "--------------------------------------------------\n"
             + "TOTAL GAJI     : Rp " + String.format("%,.0f", totalGaji) + "\n"
             + "Status Bayar   : " + statusBayar + "\n"
             + "==================================================\n"
             + "      Gaji telah ditransfer ke rekening ybs.      \n"
             + "==================================================";
    }
}