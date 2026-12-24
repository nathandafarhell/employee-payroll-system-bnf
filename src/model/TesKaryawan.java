package model;

public class TesKaryawan {
    public static void main(String[] args) {
        try {
            new KaryawanTetap("", "Budi", "Staff", 5000000, 1000000);
        } catch (IllegalArgumentException e) {
            System.out.println("Tertangkap 1: " + e.getMessage());
        }

        try {
            new KaryawanTetap("BNF-099", "   ", "Staff", 5000000, 1000000);
        } catch (IllegalArgumentException e) {
            System.out.println("Tertangkap 2: " + e.getMessage());
        }

        try {
            new KaryawanTetap("BNF-099", "Budi", "Staff", -500000, 1000000);
        } catch (IllegalArgumentException e) {
            System.out.println("Tertangkap 3: " + e.getMessage());
        }

        System.out.println("Program tetap lanjut sampai selesai!");
    }
}