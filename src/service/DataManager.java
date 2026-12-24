package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class DataManager {
    private static final String FILE_PATH = "data_gaji.csv";

    public void simpanSemua(List<TransaksiGaji> daftar) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            writer.write("NIP,Nama,Jabatan,Status,GajiPokok,Tunjangan,JamLembur,PotonganBPJS,PPh21,PotonganLain,TotalGaji,StatusBayar,Tanggal");
            writer.newLine();

            for (TransaksiGaji t : daftar) {
                Karyawan k = t.getKaryawan();
                double tunjangan = 0;
                if (k instanceof KaryawanTetap) {
                    tunjangan = ((KaryawanTetap) k).getTunjanganJabatan();
                } else if (k instanceof KaryawanKontrak) {
                    tunjangan = ((KaryawanKontrak) k).getTunjanganTransport();
                }
                String baris = String.join(",",
                    bersihkan(k.getNip()),
                    bersihkan(k.getNama()),
                    bersihkan(k.getJabatan()),
                    k.getStatusKaryawan(),
                    String.valueOf(k.getGajiPokok()),
                    String.valueOf(tunjangan),
                    String.valueOf(t.getJamLembur()),
                    String.valueOf(t.getPotonganBpjs()),
                    String.valueOf(t.getPotonganPph21()),
                    String.valueOf(t.getPotonganLain()),
                    String.valueOf(t.getTotalGaji()),
                    t.getStatusBayar(),
                    bersihkan(t.getTanggalBayar())
                );
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public List<TransaksiGaji> muatSemua() throws IOException {
        List<TransaksiGaji> daftar = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return daftar;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty() || baris.startsWith("NIP,")) continue;

                String[] data = baris.split(",", -1);
                if (data.length < 11) continue;

                try {
                    String nip = data[0].trim();
                    String nama = data[1].trim();
                    String jabatan = data[2].trim();
                    String status = data[3].trim();
                    double gajiPokok = Double.parseDouble(data[4].trim());
                    double tunjangan = Double.parseDouble(data[5].trim());
                    double jamLembur = Double.parseDouble(data[6].trim());

                    double potonganBpjs;
                    double potonganPph21;
                    double potonganLain;
                    String statusBayar;
                    String tanggal;

                    if (data.length >= 13) {
                        potonganBpjs = Double.parseDouble(data[7].trim());
                        potonganPph21 = Double.parseDouble(data[8].trim());
                        potonganLain = Double.parseDouble(data[9].trim());
                        statusBayar = data[11].trim();
                        tanggal = data[12].trim();
                    } else {
                        potonganBpjs = 0;
                        potonganPph21 = 0;
                        potonganLain = Double.parseDouble(data[7].trim());
                        statusBayar = data[9].trim();
                        tanggal = data[10].trim();
                    }

                    Karyawan karyawan;
                    if (status.equalsIgnoreCase("Tetap")) {
                        karyawan = new KaryawanTetap(nip, nama, jabatan, gajiPokok, tunjangan);
                    } else if (status.equalsIgnoreCase("Kontrak")) {
                        karyawan = new KaryawanKontrak(nip, nama, jabatan, gajiPokok, tunjangan);
                    } else {
                        karyawan = new KaryawanMagang(nip, nama, jabatan, gajiPokok);
                    }

                    TransaksiGaji t = new TransaksiGaji(
                            karyawan, jamLembur, potonganBpjs, potonganPph21, potonganLain, statusBayar, tanggal);
                    daftar.add(t);
                } catch (Exception e) {
                    System.err.println("Gagal membaca baris: " + baris + " (" + e.getMessage() + ")");
                }
            }
        }
        return daftar;
    }

    private String bersihkan(String teks) {
        if (teks == null) return "";
        return teks.replace(",", " ").replace("\n", " ").replace("\r", " ").trim();
    }
}