package com.syahdan.spkbordir.dao;

import com.syahdan.spkbordir.exception.BordirException;
import com.syahdan.spkbordir.model.MesinBordir;
import com.syahdan.spkbordir.model.PesananBordir;
import com.syahdan.spkbordir.model.PesananExpress;
import com.syahdan.spkbordir.model.PesananReguler;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PesananDao {

    public List<PesananBordir> getAllPesanan(List<MesinBordir> daftarMesin) throws SQLException, BordirException {
        List<PesananBordir> hasil = new ArrayList<>();
        String sql = "SELECT * FROM pesanan_bordir ORDER BY kode_pesanan ASC";

        try (Connection conn = KoneksiDb.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String kode = rs.getString("kode_pesanan");
                String pelanggan = rs.getString("nama_pelanggan");
                String namaBordir = rs.getString("nama_bordir");
                String layanan = rs.getString("jenis_layanan");
                int stitch = rs.getInt("jumlah_stitch");
                int pcs = rs.getInt("jumlah_pcs");
                int deadline = rs.getInt("deadline_hari");
                int warna = rs.getInt("jumlah_warna");
                String kodeMesin = rs.getString("kode_mesin");

                MesinBordir mesin = cariMesin(daftarMesin, kodeMesin);
                if ("Express".equalsIgnoreCase(layanan)) {
                    hasil.add(new PesananExpress(kode, pelanggan, namaBordir, stitch, pcs, deadline, warna, mesin));
                } else {
                    hasil.add(new PesananReguler(kode, pelanggan, namaBordir, stitch, pcs, deadline, warna, mesin));
                }
            }
        }
        return hasil;
    }

    public void insertPesanan(PesananBordir p) throws SQLException {
        String sql = "INSERT INTO pesanan_bordir (kode_pesanan, nama_pelanggan, nama_bordir, jenis_layanan, "
                   + "jumlah_stitch, jumlah_pcs, deadline_hari, jumlah_warna, kode_mesin) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDb.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKodePesanan());
            ps.setString(2, p.getNamaPelanggan());
            ps.setString(3, p.getNamaBordir());
            ps.setString(4, p.getJenisLayanan());
            ps.setInt(5, p.getJumlahStitch());
            ps.setInt(6, p.getJumlahPcs());
            ps.setInt(7, p.getDeadlineHari());
            ps.setInt(8, p.getJumlahWarna());
            ps.setString(9, p.getMesin().getNamaMesin().contains("8") ? "MSN-02" : "MSN-01");
            ps.executeUpdate();
        }
    }

    public void updatePesanan(PesananBordir p) throws SQLException {
        String sql = "UPDATE pesanan_bordir SET nama_pelanggan=?, nama_bordir=?, jenis_layanan=?, "
                   + "jumlah_stitch=?, jumlah_pcs=?, deadline_hari=?, jumlah_warna=?, kode_mesin=? "
                   + "WHERE kode_pesanan=?";

        try (Connection conn = KoneksiDb.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNamaPelanggan());
            ps.setString(2, p.getNamaBordir());
            ps.setString(3, p.getJenisLayanan());
            ps.setInt(4, p.getJumlahStitch());
            ps.setInt(5, p.getJumlahPcs());
            ps.setInt(6, p.getDeadlineHari());
            ps.setInt(7, p.getJumlahWarna());
            ps.setString(8, p.getMesin().getNamaMesin().contains("8") ? "MSN-02" : "MSN-01");
            ps.setString(9, p.getKodePesanan());
            ps.executeUpdate();
        }
    }

    public void deletePesanan(String kodePesanan) throws SQLException {
        String sql = "DELETE FROM pesanan_bordir WHERE kode_pesanan=?";
        try (Connection conn = KoneksiDb.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePesanan);
            ps.executeUpdate();
        }
    }

    private MesinBordir cariMesin(List<MesinBordir> daftarMesin, String kodeMesin) {
        if ("MSN-02".equals(kodeMesin)) {
            return daftarMesin.get(1); // Mesin 8-Head
        }
        return daftarMesin.get(0); // Mesin 1-Head
    }
}