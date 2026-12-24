package view;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.Karyawan;
import model.KaryawanKontrak;
import model.KaryawanTetap;
import model.TransaksiGaji;

public class SlipGajiDialog extends JDialog {
    private final TransaksiGaji transaksi;
    private final SlipPanel slipPanel;

    public SlipGajiDialog(Frame parent, TransaksiGaji transaksi) {
        super(parent, "Slip Gaji Karyawan - " + transaksi.getKaryawan().getNama(), true);
        this.transaksi = transaksi;
        this.slipPanel = new SlipPanel(transaksi);

        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(230, 234, 240));

        // Bungkus slip dalam scroll pane supaya pas di layar laptop
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
        wrapper.setBackground(new Color(230, 234, 240));
        wrapper.add(slipPanel);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Panel tombol bawah
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlActions.setBackground(new Color(245, 247, 250));
        pnlActions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 216, 224)));

        JButton btnSavePng = new JButton("Simpan PNG");
        JButton btnPrint = new JButton("Cetak / Simpan PDF");
        JButton btnClose = new JButton("Tutup");

        btnPrint.setBackground(new Color(15, 44, 76));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFocusPainted(false);
        btnPrint.setOpaque(true);
        btnPrint.setBorderPainted(false);

        btnSavePng.addActionListener(e -> simpanSebagaiPng());
        btnPrint.addActionListener(e -> cetakSlip());
        btnClose.addActionListener(e -> dispose());

        pnlActions.add(btnSavePng);
        pnlActions.add(btnPrint);
        pnlActions.add(btnClose);
        add(pnlActions, BorderLayout.SOUTH);

        setSize(720, 740);
        setLocationRelativeTo(parent);
    }

    private void cetakSlip() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Slip Gaji - " + transaksi.getKaryawan().getNip());
        job.setPrintable(slipPanel);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mencetak slip gaji: " + ex.getMessage(),
                        "Error Cetak", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void simpanSebagaiPng() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Slip Gaji sebagai PNG");
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Image (*.png)", "png"));

        String nipAman = transaksi.getKaryawan().getNip().replaceAll("[^a-zA-Z0-9_-]", "_");
        String namaAman = transaksi.getKaryawan().getNama().replaceAll("[^a-zA-Z0-9_-]", "_");
        chooser.setSelectedFile(new File("SlipGaji_" + nipAman + "_" + namaAman + ".png"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }

            try {
                int scale = 2; // Resolusi 2x agar teks tajam
                BufferedImage image = new BufferedImage(
                        SlipPanel.SLIP_WIDTH * scale,
                        SlipPanel.SLIP_HEIGHT * scale,
                        BufferedImage.TYPE_INT_RGB
                );
                Graphics2D g2 = image.createGraphics();
                g2.scale(scale, scale);
                slipPanel.drawSlip(g2);
                g2.dispose();

                ImageIO.write(image, "png", file);
                JOptionPane.showMessageDialog(this,
                        "Slip gaji berhasil disimpan ke:\n" + file.getAbsolutePath(),
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan gambar: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // Panel kanvas desain slip gaji (Graphics2D + Printable)
    // =========================================================================
    private static class SlipPanel extends JPanel implements Printable {
        static final int SLIP_WIDTH = 650;
        static final int SLIP_HEIGHT = 780;

        // Palet warna sesuai desain
        private static final Color NAVY_DARK = new Color(13, 37, 65);
        private static final Color NAVY_LIGHT = new Color(24, 58, 96);
        private static final Color GOLD = new Color(200, 155, 60);
        private static final Color GOLD_BRIGHT = new Color(224, 180, 82);
        private static final Color GREEN_HEADER = new Color(12, 92, 56);
        private static final Color INFO_BG = new Color(243, 245, 248);
        private static final Color LINE_SOFT = new Color(220, 225, 232);
        private static final Color TEXT_DARK = new Color(32, 40, 52);
        private static final Color TEXT_MUTED = new Color(95, 105, 118);

        private final TransaksiGaji transaksi;

        SlipPanel(TransaksiGaji transaksi) {
            this.transaksi = transaksi;
            setPreferredSize(new Dimension(SLIP_WIDTH, SLIP_HEIGHT));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            drawSlip(g2);
            g2.dispose();
        }

        void drawSlip(Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Latar putih bersih
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, SLIP_WIDTH, SLIP_HEIGHT);

            int margin = 32;
            int contentW = SLIP_WIDTH - (margin * 2);

            // 1. HEADER NAVY + PATTERN + LOGO BNF + GARIS EMAS
            int headerY = 28;
            int headerH = 108;
            drawHeader(g2, margin, headerY, contentW, headerH);

            // 2. KARTU INFO KARYAWAN
            int infoY = headerY + headerH + 26;
            int infoH = 98;
            drawInfoCard(g2, margin, infoY, contentW, infoH);

            // 3. DUA KOLOM: PENGHASILAN (NAVY) & POTONGAN (HIJAU)
            int tableY = infoY + infoH + 28;
            int tableH = drawBreakdownTables(g2, margin, tableY, contentW);

            // 4. KOTAK TAKE HOME PAY (NAVY + BORDER EMAS + TERBILANG)
            int thpY = tableY + tableH + 30;
            int thpH = 112;
            drawTakeHomePayBox(g2, margin, thpY, contentW, thpH);

            // 5. FOOTER & GARIS AKSEN BAWAH
            drawFooter(g2, margin, SLIP_HEIGHT - 74, contentW);
        }

        private void drawHeader(Graphics2D g2, int x, int y, int w, int h) {
            Graphics2D hg = (Graphics2D) g2.create();
            hg.clipRect(x, y, w, h);

            // Gradasi latar navy
            GradientPaint gp = new GradientPaint(x, y, NAVY_DARK, x + w, y + h, NAVY_LIGHT);
            hg.setPaint(gp);
            hg.fillRect(x, y, w, h);

            // Pola grid halus di sisi kanan
            hg.setColor(new Color(255, 255, 255, 16));
            hg.setStroke(new BasicStroke(1f));
            for (int gx = x + w - 190; gx <= x + w; gx += 26) {
                hg.drawLine(gx, y, gx, y + h);
            }
            for (int gy = y; gy <= y + h; gy += 26) {
                hg.drawLine(x + w - 190, gy, x + w, gy);
            }

            // Pola gelombang tipis dekoratif
            hg.setColor(new Color(200, 155, 60, 38));
            for (int i = 0; i < 6; i++) {
                CubicCurve2D curve = new CubicCurve2D.Float(
                        x + w - 240, y + 60 + i * 7,
                        x + w - 150, y + 10 + i * 6,
                        x + w - 90, y + 95 - i * 4,
                        x + w + 10, y + 32 + i * 6
                );
                hg.draw(curve);
            }
            hg.dispose();

            // Logo monogram BNF di sisi kiri
            drawLogoBNF(g2, x + 24, y + 16, 70);

            // Teks perusahaan & judul slip
            int textX = x + 114;
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.drawString("PT BERKAH NUSANTARA FINANCE", textX, y + 48);

            // Garis pemisah emas tipis
            g2.setColor(GOLD);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(textX, y + 58, x + w - 26, y + 58);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("SLIP GAJI KARYAWAN", textX, y + 81);

            // Garis emas tebal di bawah header
            g2.setColor(GOLD);
            g2.fillRect(x, y + h - 6, w, 6);
        }

        private void drawLogoBNF(Graphics2D g2, int x, int y, int size) {
            int cx = x + size / 2;
            int cy = y + size / 2;
            int rx = size / 2 - 4;
            int ry = size / 2 - 2;

            // Bingkai heksagon emas
            Polygon hex = new Polygon();
            hex.addPoint(cx, cy - ry);
            hex.addPoint(cx + rx, cy - ry / 2);
            hex.addPoint(cx + rx, cy + ry / 2);
            hex.addPoint(cx, cy + ry);
            hex.addPoint(cx - rx, cy + ry / 2);
            hex.addPoint(cx - rx, cy - ry / 2);

            g2.setColor(GOLD_BRIGHT);
            g2.setStroke(new BasicStroke(2.6f));
            g2.drawPolygon(hex);

            // Band navy kecil di tengah agar tulisan BNF tegas memotong bingkai
            g2.setColor(NAVY_DARK);
            g2.fillRect(x + 2, cy - 13, size - 4, 26);

            // Monogram BNF
            g2.setColor(GOLD_BRIGHT);
            Font font = new Font("Georgia", Font.BOLD, 24);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            String logo = "BNF";
            int tx = cx - fm.stringWidth(logo) / 2;
            int ty = cy + (fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(logo, tx, ty);
        }

        private void drawInfoCard(Graphics2D g2, int x, int y, int w, int h) {
            Karyawan k = transaksi.getKaryawan();

            g2.setColor(INFO_BG);
            g2.fillRect(x, y, w, h);

            g2.setColor(LINE_SOFT);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(x, y, w, h);

            // Garis pembatas vertikal tengah
            int midX = x + w / 2;
            g2.drawLine(midX, y + 14, midX, y + h - 14);

            // Kolom kiri
            int lx = x + 18;
            int lvX = lx + 102;
            drawInfoRow(g2, lx, lvX, y + 29, "Nama Karyawan", k.getNama());
            drawInfoRow(g2, lx, lvX, y + 54, "ID Karyawan", k.getNip());
            drawInfoRow(g2, lx, lvX, y + 79, "Jabatan", k.getJabatan());

            // Kolom kanan
            int rx = midX + 20;
            int rvX = rx + 92;
            drawInfoRow(g2, rx, rvX, y + 29, "Status Kerja", "Karyawan " + k.getStatusKaryawan());
            drawInfoRow(g2, rx, rvX, y + 54, "Periode", formatPeriode(transaksi.getTanggalBayar()));
            drawInfoRow(g2, rx, rvX, y + 79, "Status Bayar", transaksi.getStatusBayar());
        }

        private void drawInfoRow(Graphics2D g2, int labelX, int valueX, int y, String label, String value) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(TEXT_MUTED);
            g2.drawString(label, labelX, y);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(TEXT_DARK);
            g2.drawString(value, valueX, y);
        }

       private int drawBreakdownTables(Graphics2D g2, int x, int y, int w) {
            Karyawan k = transaksi.getKaryawan();
            double gajiPokok = k.getGajiPokok();
            double tunjJabatan = 0;
            double tunjTransport = 0;
            double tarifLembur = 15000;

            if (k instanceof KaryawanTetap) {
                tunjJabatan = ((KaryawanTetap) k).getTunjanganJabatan();
                tarifLembur = 35000;
            } else if (k instanceof KaryawanKontrak) {
                tunjTransport = ((KaryawanKontrak) k).getTunjanganTransport();
                tarifLembur = 25000;
            }

            double uangLembur = transaksi.getJamLembur() * tarifLembur;
            double totalPenghasilan = gajiPokok + tunjJabatan + tunjTransport + uangLembur;
            double potonganBpjs = transaksi.getPotonganBpjs();
            double potonganPph21 = transaksi.getPotonganPph21();
            double potonganLain = transaksi.getPotonganLain();
            double totalPotongan = transaksi.getPotongan();

            int gap = 20;
            int colW = (w - gap) / 2;
            int leftX = x;
            int rightX = x + colW + gap;
            int headerH = 34;
            int rowH = 32;
            int bodyRows = 4;

            // Header kiri: PENGHASILAN (Navy)
            g2.setColor(NAVY_DARK);
            g2.fillRect(leftX, y, colW, headerH);
            drawCenteredHeader(g2, leftX, y, colW, headerH, "PENGHASILAN");

            // Header kanan: POTONGAN (Hijau)
            g2.setColor(GREEN_HEADER);
            g2.fillRect(rightX, y, colW, headerH);
            drawCenteredHeader(g2, rightX, y, colW, headerH, "POTONGAN");

            // Isi baris PENGHASILAN
            int rowY = y + headerH;
            Font rowFont = new Font("Segoe UI", Font.PLAIN, 12);
            Font totalFont = new Font("Segoe UI", Font.BOLD, 12);

            drawItemRow(g2, leftX + 6, rowY + 21, colW - 12, "Gaji Pokok", formatRupiah(gajiPokok), rowFont, false);
            drawRowLine(g2, leftX, rowY + rowH, colW, false);

            drawItemRow(g2, leftX + 6, rowY + rowH + 21, colW - 12, "Tunjangan Jabatan", formatRupiah(tunjJabatan), rowFont, false);
            drawRowLine(g2, leftX, rowY + rowH * 2, colW, false);

            drawItemRow(g2, leftX + 6, rowY + rowH * 2 + 21, colW - 12, "Tunjangan Transportasi", formatRupiah(tunjTransport), rowFont, false);
            drawRowLine(g2, leftX, rowY + rowH * 3, colW, false);

            String labelLembur = "Upah Lembur (" + formatJam(transaksi.getJamLembur()) + " jam)";
            drawItemRow(g2, leftX + 6, rowY + rowH * 3 + 21, colW - 12, labelLembur, formatRupiah(uangLembur), rowFont, false);

           // Isi baris POTONGAN
            drawItemRow(g2, rightX + 6, rowY + 21, colW - 12, "Potongan BPJS (3%)", formatRupiah(potonganBpjs), rowFont, false);
            drawRowLine(g2, rightX, rowY + rowH, colW, false);

            drawItemRow(g2, rightX + 6, rowY + rowH + 21, colW - 12, "PPh 21 (5%)", formatRupiah(potonganPph21), rowFont, false);
            drawRowLine(g2, rightX, rowY + rowH * 2, colW, false);

            drawItemRow(g2, rightX + 6, rowY + rowH * 2 + 21, colW - 12, "Potongan Lainnya", formatRupiah(potonganLain), rowFont, false);
            drawRowLine(g2, rightX, rowY + rowH * 3, colW, false);

            // Garis tebal di atas baris total (sejajar kiri & kanan)
            int totalLineY = rowY + rowH * bodyRows + 12;
            drawRowLine(g2, leftX, totalLineY, colW, true);
            drawRowLine(g2, rightX, totalLineY, colW, true);

            // Baris TOTAL
            int totalTextY = totalLineY + 23;
            drawItemRow(g2, leftX + 6, totalTextY, colW - 12, "Total Penghasilan", formatRupiah(totalPenghasilan), totalFont, true);
            drawItemRow(g2, rightX + 6, totalTextY, colW - 12, "Total Potongan", formatRupiah(totalPotongan), totalFont, true);
            
            // Garis bawah tipis penutup
            drawRowLine(g2, leftX, totalLineY + 34, colW, false);
            drawRowLine(g2, rightX, totalLineY + 34, colW, false);

            return (totalLineY + 34) - y;
        }

        private void drawCenteredHeader(Graphics2D g2, int x, int y, int w, int h, String text) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (w - fm.stringWidth(text)) / 2;
            int ty = y + (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, tx, ty);
        }

        private void drawRowLine(Graphics2D g2, int x, int y, int w, boolean bold) {
            g2.setColor(bold ? new Color(60, 72, 88) : LINE_SOFT);
            g2.setStroke(new BasicStroke(bold ? 1.5f : 1f));
            g2.drawLine(x, y, x + w, y);
        }

        private void drawItemRow(Graphics2D g2, int x, int y, int width,
                                 String label, String value, Font font, boolean isTotal) {
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(isTotal ? NAVY_DARK : TEXT_DARK);
            g2.drawString(label, x, y);

            int labelW = fm.stringWidth(label);
            int valW = fm.stringWidth(value);
            g2.drawString(value, x + width - valW, y);

            // Titik-titik penghubung (dotted leader)
            int dotStart = x + labelW + 6;
            int dotEnd = x + width - valW - 6;
            if (dotEnd > dotStart) {
                g2.setColor(isTotal ? new Color(110, 122, 138) : new Color(165, 175, 188));
                Stroke old = g2.getStroke();
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0, new float[]{1f, 3.2f}, 0));
                g2.drawLine(dotStart, y - 2, dotEnd, y - 2);
                g2.setStroke(old);
            }
        }

        private void drawTakeHomePayBox(Graphics2D g2, int x, int y, int w, int h) {
            // Latar navy
            g2.setColor(NAVY_DARK);
            g2.fillRect(x, y, w, h);

            // Bingkai emas tebal
            g2.setColor(GOLD);
            g2.setStroke(new BasicStroke(5f));
            g2.drawRect(x + 2, y + 2, w - 4, h - 4);

            // Label atas
            String title = "TOTAL PENERIMAAN BERSIH (TAKE HOME PAY)";
            g2.setColor(GOLD_BRIGHT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            drawCenteredText(g2, title, x, w, y + 29);

            // Nominal besar warna emas
            String nominal = formatRupiah(transaksi.getTotalGaji());
            g2.setColor(GOLD_BRIGHT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 30));
            drawCenteredText(g2, nominal, x, w, y + 68);

            // Kalimat terbilang miring
            String terbilang = "\"" + angkaKeTerbilang(transaksi.getTotalGaji()) + "\"";
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            drawCenteredText(g2, terbilang, x, w, y + 92);
        }

        private void drawFooter(Graphics2D g2, int x, int y, int w) {
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            drawCenteredText(g2, "Dokumen ini bersifat rahasia dan diterbitkan secara elektronik", x, w, y + 14);

            // Aksen garis emas + bar navy paling bawah
            int barY = y + 32;
            g2.setColor(GOLD);
            g2.fillRect(x, barY, w, 5);
            g2.setColor(NAVY_DARK);
            g2.fillRect(x, barY + 5, w, 16);
        }

        private void drawCenteredText(Graphics2D g2, String text, int x, int w, int baselineY) {
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (w - fm.stringWidth(text)) / 2;
            g2.drawString(text, tx, baselineY);
        }

        private String formatRupiah(double nominal) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
            symbols.setGroupingSeparator('.');
            DecimalFormat df = new DecimalFormat("#,##0", symbols);
            return "Rp " + df.format(Math.round(nominal));
        }

        private String formatJam(double jam) {
            if (jam == (long) jam) {
                return String.valueOf((long) jam);
            }
            return String.valueOf(jam);
        }

        private String formatPeriode(String tanggalBayar) {
            try {
                LocalDate date = LocalDate.parse(tanggalBayar, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
                YearMonth ym = YearMonth.of(date.getYear(), date.getMonth());
                String bulanTahun = date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID")));
                return "1 - " + ym.lengthOfMonth() + " " + bulanTahun;
            } catch (DateTimeParseException | NullPointerException e) {
                return tanggalBayar != null ? tanggalBayar : "-";
            }
        }

        // Konversi nominal ke kalimat terbilang Bahasa Indonesia
        private String angkaKeTerbilang(double nominal) {
            long n = Math.round(nominal);
            if (n == 0) {
                return "Nol Rupiah";
            }
            String prefix = "";
            if (n < 0) {
                prefix = "Minus ";
                n = Math.abs(n);
            }
            String hasil = konversiTerbilang(n).replaceAll("\\s+", " ").trim();
            if (hasil.isEmpty()) {
                return "Nol Rupiah";
            }
            if (prefix.isEmpty()) {
                hasil = Character.toUpperCase(hasil.charAt(0)) + hasil.substring(1);
            }
            return prefix + hasil + " Rupiah";
        }

        private String konversiTerbilang(long n) {
            String[] angka = {"", "satu", "dua", "tiga", "empat", "lima", "enam",
                    "tujuh", "delapan", "sembilan", "sepuluh", "sebelas"};

            if (n < 12) {
                return angka[(int) n];
            } else if (n < 20) {
                return konversiTerbilang(n - 10) + " belas";
            } else if (n < 100) {
                return konversiTerbilang(n / 10) + " puluh " + konversiTerbilang(n % 10);
            } else if (n < 200) {
                return "seratus " + konversiTerbilang(n - 100);
            } else if (n < 1000) {
                return konversiTerbilang(n / 100) + " ratus " + konversiTerbilang(n % 100);
            } else if (n < 2000) {
                return "seribu " + konversiTerbilang(n - 1000);
            } else if (n < 1_000_000) {
                return konversiTerbilang(n / 1000) + " ribu " + konversiTerbilang(n % 1000);
            } else if (n < 1_000_000_000) {
                return konversiTerbilang(n / 1_000_000) + " juta " + konversiTerbilang(n % 1_000_000);
            } else if (n < 1_000_000_000_000L) {
                return konversiTerbilang(n / 1_000_000_000) + " miliar " + konversiTerbilang(n % 1_000_000_000);
            }
            return konversiTerbilang(n / 1_000_000_000_000L) + " triliun " + konversiTerbilang(n % 1_000_000_000_000L);
        }

        @Override
        public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) {
            if (pageIndex > 0) {
                return NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics.create();
            double availW = pageFormat.getImageableWidth();
            double availH = pageFormat.getImageableHeight();
            double scale = Math.min(availW / SLIP_WIDTH, availH / SLIP_HEIGHT);
            double offsetX = pageFormat.getImageableX() + (availW - SLIP_WIDTH * scale) / 2.0;
            double offsetY = pageFormat.getImageableY() + (availH - SLIP_HEIGHT * scale) / 2.0;

            g2.translate(offsetX, offsetY);
            g2.scale(scale, scale);
            drawSlip(g2);
            g2.dispose();
            return PAGE_EXISTS;
        }
    }
}