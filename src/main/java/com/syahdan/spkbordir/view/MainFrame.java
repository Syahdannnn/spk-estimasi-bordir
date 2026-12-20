package com.syahdan.spkbordir.view;

import com.syahdan.spkbordir.dao.PesananDao;
import com.syahdan.spkbordir.exception.BordirException;
import com.syahdan.spkbordir.model.HasilPrioritas;
import com.syahdan.spkbordir.model.KriteriaSPK;
import com.syahdan.spkbordir.model.MesinBordir;
import com.syahdan.spkbordir.model.PesananBordir;
import com.syahdan.spkbordir.model.PesananExpress;
import com.syahdan.spkbordir.model.PesananReguler;
import com.syahdan.spkbordir.service.MetodePerhitunganSPK;
import com.syahdan.spkbordir.service.MetodeSAW;
import com.syahdan.spkbordir.service.MetodeTOPSIS;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MainFrame extends JFrame {

    private final List<MesinBordir> daftarMesin = new ArrayList<>();
    private final PesananDao pesananDao = new PesananDao();
    private final List<PesananBordir> daftarPesanan = new ArrayList<>();
    private final List<KriteriaSPK> daftarKriteria = new ArrayList<>();
    private List<HasilPrioritas> hasilSPKTerakhir = new ArrayList<>();

    // Komponen Tab 1: Data Pesanan
    private JComboBox<String> cbLayanan, cbMesin, cbFilterLayanan, cbUrutkan;
    private JTextField txtKode, txtPelanggan, txtNamaBordir, txtStitch, txtPcs, txtDeadline, txtWarna, txtCari;
    private DefaultTableModel modelTabelPesanan;
    private JTable tabelPesanan;
    private int indexTerpilih = -1;

    // Komponen Tab 2: Data Mesin
    private DefaultTableModel modelTabelMesin;

    // Komponen Tab 3: SPK Prioritas
    private JComboBox<String> cbMetodeSPK;
    private DefaultTableModel modelTabelSPK;

    // Komponen Tab 4: Laporan
    private JTextArea areaRingkasan;

    public MainFrame() {
        setTitle("SIPEBOR - Sistem Estimasi Waktu & SPK Prioritas Pesanan Bordir");
        setSize(1080, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inisialisasiDataAwal();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Data Pesanan Bordir", buatTabPesanan());
        tabbedPane.addTab("2. Data Mesin Bordir", buatTabMesin());
        tabbedPane.addTab("3. Perhitungan SPK Prioritas", buatTabSPK());
        tabbedPane.addTab("4. Laporan & Ekspor CSV", buatTabLaporan());

        add(tabbedPane, BorderLayout.CENTER);

        muatTabelPesanan(daftarPesanan);
        muatTabelMesin();
        perbaruiRingkasan();
    }

    private void inisialisasiDataAwal() {
        MesinBordir m1 = new MesinBordir("MSN-01", "Mesin 1-Head", 1, 500);
        MesinBordir m2 = new MesinBordir("MSN-02", "Mesin 8-Head", 8, 400);
        daftarMesin.add(m1);
        daftarMesin.add(m2);

        try {
            daftarPesanan.clear();
            daftarPesanan.addAll(pesananDao.getAllPesanan(daftarMesin));

            daftarKriteria.add(new KriteriaSPK("C1", "Estimasi Waktu", 0.30, "Cost"));
            daftarKriteria.add(new KriteriaSPK("C2", "Deadline (Hari)", 0.35, "Cost"));
            daftarKriteria.add(new KriteriaSPK("C3", "Jumlah Pcs", 0.20, "Benefit"));
            daftarKriteria.add(new KriteriaSPK("C4", "Jumlah Warna", 0.15, "Cost"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal koneksi database: " + e.getMessage()
                    + "\nPastikan MySQL XAMPP sudah aktif!");
        }
    }

    private JPanel buatTabPesanan() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Atas
        JPanel panelAtas = new JPanel(new BorderLayout(5, 5));
        JPanel form = new JPanel(new GridLayout(5, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Form Data Pesanan Bordir"));

        cbLayanan = new JComboBox<>(new String[]{"Reguler", "Express"});
        txtKode = new JTextField(generateKodeOtomatis());
        txtKode.setEditable(false);
        txtPelanggan = new JTextField();
        txtNamaBordir = new JTextField();
        txtStitch = new JTextField();
        txtPcs = new JTextField();
        txtDeadline = new JTextField();
        txtWarna = new JTextField();
        cbMesin = new JComboBox<>();
        for (MesinBordir m : daftarMesin) {
            cbMesin.addItem(m.getNamaMesin());
        }

        form.add(new JLabel("Jenis Layanan:")); form.add(cbLayanan);
        form.add(new JLabel("Kode Pesanan (Otomatis):")); form.add(txtKode);
        form.add(new JLabel("Nama Pelanggan:")); form.add(txtPelanggan);
        form.add(new JLabel("Nama Bordiran:")); form.add(txtNamaBordir);
        form.add(new JLabel("Mesin Bordir:")); form.add(cbMesin);
        form.add(new JLabel("Jumlah Stitch:")); form.add(txtStitch);
        form.add(new JLabel("Jumlah Pcs:")); form.add(txtPcs);
        form.add(new JLabel("Deadline (Hari):")); form.add(txtDeadline);
        form.add(new JLabel("Jumlah Warna Benang:")); form.add(txtWarna);
        form.add(new JLabel("")); form.add(new JLabel(""));

        // Tombol CRUD
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset Form");

        btnTambah.addActionListener(e -> tambahPesanan());
        btnUbah.addActionListener(e -> ubahPesanan());
        btnHapus.addActionListener(e -> hapusPesanan());
        btnReset.addActionListener(e -> resetForm());

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        // Panel Pencarian, Filter & Urutkan
        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panelFilter.setBorder(BorderFactory.createTitledBorder("Pencarian, Filter & Pengurutan"));
        txtCari = new JTextField(14);
        cbFilterLayanan = new JComboBox<>(new String[]{"SEMUA", "Reguler", "Express"});
        cbUrutkan = new JComboBox<>(new String[]{"Urutan Default", "Estimasi Tercepat", "Deadline Terdekat"});
        JButton btnCari = new JButton("Cari");
        JButton btnResetFilter = new JButton("Reset Filter");

        btnCari.addActionListener(e -> terapkanFilter());
        btnResetFilter.addActionListener(e -> {
            txtCari.setText("");
            cbFilterLayanan.setSelectedIndex(0);
            cbUrutkan.setSelectedIndex(0);
            muatTabelPesanan(daftarPesanan);
        });

        panelFilter.add(new JLabel("Cari:")); panelFilter.add(txtCari);
        panelFilter.add(new JLabel("Layanan:")); panelFilter.add(cbFilterLayanan);
        panelFilter.add(new JLabel("Urutkan:")); panelFilter.add(cbUrutkan);
        panelFilter.add(btnCari);
        panelFilter.add(btnResetFilter);

        JPanel panelGabungAtas = new JPanel(new BorderLayout());
        panelGabungAtas.add(panelTombol, BorderLayout.NORTH);
        panelGabungAtas.add(panelFilter, BorderLayout.SOUTH);

        panelAtas.add(form, BorderLayout.NORTH);
        panelAtas.add(panelGabungAtas, BorderLayout.SOUTH);

        // Tabel Bawah
        modelTabelPesanan = new DefaultTableModel(
                new String[]{"Kode", "Pelanggan", "Nama Bordiran", "Layanan", "Mesin", "Stitch", "Pcs", "Deadline", "Warna", "Estimasi Waktu"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelPesanan = new JTable(modelTabelPesanan);
        tabelPesanan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelPesanan.getSelectedRow() >= 0) {
                isiFormDariTabel(tabelPesanan.getSelectedRow());
            }
        });

        panel.add(panelAtas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelPesanan), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabMesin() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelTabelMesin = new DefaultTableModel(
                new String[]{"Kode Mesin", "Nama Mesin", "Jumlah Head", "RPM Standar"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelMesin = new JTable(modelTabelMesin);
        panel.add(new JScrollPane(tabelMesin), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabSPK() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelKontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelKontrol.setBorder(BorderFactory.createTitledBorder("Pilih Metode Perangkingan (Strategy Pattern)"));
        cbMetodeSPK = new JComboBox<>(new String[]{"SAW (Simple Additive Weighting)", "TOPSIS"});
        JButton btnHitung = new JButton("Hitung Prioritas");

        btnHitung.addActionListener(e -> hitungPrioritasSPK());
        panelKontrol.add(new JLabel("Metode SPK:"));
        panelKontrol.add(cbMetodeSPK);
        panelKontrol.add(btnHitung);

        modelTabelSPK = new DefaultTableModel(
                new String[]{"Peringkat", "Kode", "Layanan", "Pelanggan", "Nama Bordiran", "Mesin", "Estimasi Waktu", "Skor Preferensi"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelSPK = new JTable(modelTabelSPK);

        panel.add(panelKontrol, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelSPK), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabLaporan() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        areaRingkasan = new JTextArea();
        areaRingkasan.setEditable(false);
        areaRingkasan.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JButton btnEkspor = new JButton("Ekspor Hasil Prioritas ke CSV");
        btnEkspor.addActionListener(e -> eksporCSV());

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBawah.add(btnEkspor);

        panel.add(new JScrollPane(areaRingkasan), BorderLayout.CENTER);
        panel.add(panelBawah, BorderLayout.SOUTH);
        return panel;
    }

    private void muatTabelPesanan(List<PesananBordir> list) {
        modelTabelPesanan.setRowCount(0);
        for (PesananBordir p : list) {
            String estimasi = "-";
            try {
                estimasi = p.getFormatWaktuProduksi();
            } catch (BordirException ex) {
                estimasi = "Error";
            }
            modelTabelPesanan.addRow(new Object[]{
                    p.getKodePesanan(), p.getNamaPelanggan(), p.getNamaBordir(),
                    p.getJenisLayanan(), p.getMesin().getNamaMesin(), p.getJumlahStitch(),
                    p.getJumlahPcs(), p.getDeadlineHari() + " hari", p.getJumlahWarna(), estimasi
            });
        }
    }

    private void muatTabelMesin() {
        modelTabelMesin.setRowCount(0);
        for (MesinBordir m : daftarMesin) {
            modelTabelMesin.addRow(new Object[]{
                    m.getKodeMesin(),
                    m.getNamaMesin(),
                    m.getJumlahHead() + " Head",
                    m.getRpmStandar() + " RPM"
            });
        }
    }

    private PesananBordir buatPesananDariForm(String kode) throws Exception {
        String pelanggan = txtPelanggan.getText().trim();
        String namaBordir = txtNamaBordir.getText().trim();
        int stitch = Integer.parseInt(txtStitch.getText().trim());
        int pcs = Integer.parseInt(txtPcs.getText().trim());
        int deadline = Integer.parseInt(txtDeadline.getText().trim());
        int warna = Integer.parseInt(txtWarna.getText().trim());
        MesinBordir mesin = daftarMesin.get(cbMesin.getSelectedIndex());
        String layanan = (String) cbLayanan.getSelectedItem();

        if ("Express".equals(layanan)) {
            return new PesananExpress(kode, pelanggan, namaBordir, stitch, pcs, deadline, warna, mesin);
        } else {
            return new PesananReguler(kode, pelanggan, namaBordir, stitch, pcs, deadline, warna, mesin);
        }
    }

    private void tambahPesanan() {
        try {
            PesananBordir p = buatPesananDariForm(txtKode.getText());
            pesananDao.insertPesanan(p);
            daftarPesanan.add(p);
            muatTabelPesanan(daftarPesanan);
            perbaruiRingkasan();
            resetForm();
            JOptionPane.showMessageDialog(this, "Pesanan berhasil ditambahkan & disimpan ke database!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stitch, Pcs, Deadline, dan Warna harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi / DB Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahPesanan() {
        if (indexTerpilih < 0 || indexTerpilih >= daftarPesanan.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan di tabel terlebih dahulu!");
            return;
        }
        try {
            PesananBordir p = buatPesananDariForm(txtKode.getText());
            pesananDao.updatePesanan(p);
            daftarPesanan.set(indexTerpilih, p);
            muatTabelPesanan(daftarPesanan);
            perbaruiRingkasan();
            resetForm();
            JOptionPane.showMessageDialog(this, "Pesanan berhasil diubah di database!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stitch, Pcs, Deadline, dan Warna harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi / DB Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusPesanan() {
        if (indexTerpilih < 0 || indexTerpilih >= daftarPesanan.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan di tabel terlebih dahulu!");
            return;
        }
        try {
            pesananDao.deletePesanan(daftarPesanan.get(indexTerpilih).getKodePesanan());
            daftarPesanan.remove(indexTerpilih);
            muatTabelPesanan(daftarPesanan);
            perbaruiRingkasan();
            resetForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus dari database: " + ex.getMessage());
        }
    }

    private void isiFormDariTabel(int row) {
        String kode = modelTabelPesanan.getValueAt(row, 0).toString();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getKodePesanan().equals(kode)) {
                PesananBordir p = daftarPesanan.get(i);
                indexTerpilih = i;
                txtKode.setText(p.getKodePesanan());
                cbLayanan.setSelectedItem(p.getJenisLayanan());
                txtPelanggan.setText(p.getNamaPelanggan());
                txtNamaBordir.setText(p.getNamaBordir());
                cbMesin.setSelectedItem(p.getMesin().getNamaMesin());
                txtStitch.setText(String.valueOf(p.getJumlahStitch()));
                txtPcs.setText(String.valueOf(p.getJumlahPcs()));
                txtDeadline.setText(String.valueOf(p.getDeadlineHari()));
                txtWarna.setText(String.valueOf(p.getJumlahWarna()));
                break;
            }
        }
    }

    private void resetForm() {
        indexTerpilih = -1;
        txtKode.setText(generateKodeOtomatis());
        cbLayanan.setSelectedIndex(0);
        txtPelanggan.setText("");
        txtNamaBordir.setText("");
        txtStitch.setText("");
        txtPcs.setText("");
        txtDeadline.setText("");
        txtWarna.setText("");
        tabelPesanan.clearSelection();
    }

    private String generateKodeOtomatis() {
        return String.format("ORD-%02d", daftarPesanan.size() + 1);
    }

    private void terapkanFilter() {
        String keyword = txtCari.getText().trim().toLowerCase();
        String filterLayanan = (String) cbFilterLayanan.getSelectedItem();
        String urut = (String) cbUrutkan.getSelectedItem();

        List<PesananBordir> hasil = new ArrayList<>();
        for (PesananBordir p : daftarPesanan) {
            boolean cocokCari = p.getNamaPelanggan().toLowerCase().contains(keyword)
                    || p.getKodePesanan().toLowerCase().contains(keyword)
                    || p.getNamaBordir().toLowerCase().contains(keyword);
            boolean cocokLayanan = "SEMUA".equals(filterLayanan) || p.getJenisLayanan().equals(filterLayanan);
            if (cocokCari && cocokLayanan) {
                hasil.add(p);
            }
        }

        if ("Estimasi Tercepat".equals(urut)) {
            hasil.sort(Comparator.comparingDouble(p -> {
                try { return p.hitungEstimasiMenit(); } catch (BordirException e) { return Double.MAX_VALUE; }
            }));
        } else if ("Deadline Terdekat".equals(urut)) {
            hasil.sort(Comparator.comparingInt(PesananBordir::getDeadlineHari));
        }

        muatTabelPesanan(hasil);
    }

    private void hitungPrioritasSPK() {
        try {
            MetodePerhitunganSPK strategi = (cbMetodeSPK.getSelectedIndex() == 0)
                    ? new MetodeSAW() : new MetodeTOPSIS();
            hasilSPKTerakhir = strategi.hitungPrioritas(daftarPesanan, daftarKriteria);

            modelTabelSPK.setRowCount(0);
            for (HasilPrioritas h : hasilSPKTerakhir) {
                PesananBordir p = h.getPesanan();
                modelTabelSPK.addRow(new Object[]{
                        "#" + h.getPeringkat(),
                        p.getKodePesanan(),
                        p.getJenisLayanan(),
                        p.getNamaPelanggan(),
                        p.getNamaBordir(),
                        p.getMesin().getNamaMesin(),
                        p.getFormatWaktuProduksi(),
                        String.format("%.4f", h.getNilaiPreferensi())
                });
            }
            perbaruiRingkasan();
        } catch (BordirException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghitung SPK: " + ex.getMessage());
        }
    }

    private void perbaruiRingkasan() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RINGKASAN PRODUKSI BORDIR ===\n");
        sb.append("Total Pesanan Aktif : ").append(daftarPesanan.size()).append("\n");
        sb.append("Total Mesin Tersedia: ").append(daftarMesin.size()).append("\n");
        sb.append("Status SPK Terakhir : ").append(
                hasilSPKTerakhir.isEmpty() ? "Belum dihitung (silakan klik Hitung Prioritas di Tab 3)"
                        : hasilSPKTerakhir.size() + " pesanan telah dirangking").append("\n");
        areaRingkasan.setText(sb.toString());
    }

    private void eksporCSV() {
        if (hasilSPKTerakhir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hitung prioritas terlebih dahulu di Tab 3!");
            return;
        }
        String namaFile = "laporan_prioritas_bordir.csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.println("Peringkat,Kode,Layanan,Pelanggan,Nama Bordiran,Mesin,Estimasi Waktu,Skor Preferensi");
            for (HasilPrioritas h : hasilSPKTerakhir) {
                PesananBordir p = h.getPesanan();
                pw.printf("%d,%s,%s,%s,%s,%s,%s,%.4f%n",
                        h.getPeringkat(), p.getKodePesanan(), p.getJenisLayanan(),
                        p.getNamaPelanggan(), p.getNamaBordir(), p.getMesin().getNamaMesin(),
                        p.getFormatWaktuProduksi(), h.getNilaiPreferensi());
            }
            JOptionPane.showMessageDialog(this, "Berhasil diekspor ke: " + namaFile);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor CSV: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}