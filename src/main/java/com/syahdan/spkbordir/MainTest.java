package com.syahdan.spkbordir;

import com.syahdan.spkbordir.exception.BordirException;
import com.syahdan.spkbordir.model.MesinBordir;
import com.syahdan.spkbordir.model.PesananBordir;
import com.syahdan.spkbordir.model.PesananExpress;
import com.syahdan.spkbordir.model.PesananReguler;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MainTest {
    public static void main(String[] args) {
        System.out.println("=== UJI COBA MODEL & ESTIMASI PRODUKSI BORDIR ===");

        // 1. Mesin 1 head (500 RPM) dan 8 head (400 RPM)
        MesinBordir mesin1Head = new MesinBordir("MSN-01", "Mesin 1-Head", 1, 500);
        MesinBordir mesin8Head = new MesinBordir("MSN-02", "Mesin 8-Head", 8, 400);
        List<PesananBordir> daftarPesanan = new ArrayList<>();

        try {
            // 2. Tambah data pesanan (Polimorfisme: Reguler & Express dalam satu List)
            daftarPesanan.add(new PesananReguler("ORD-01", "SMA Negeri 1", "Logo Sekolah", 12000, 30, 5, 4, mesin1Head));
            daftarPesanan.add(new PesananExpress("ORD-02", "Konveksi Maju", "Topi Komunitas", 8500, 15, 2, 3, mesin8Head));
            daftarPesanan.add(new PesananReguler("ORD-03", "Toko Seragam Jaya", "Badge Seragam", 20000, 60, 7, 6, mesin1Head));
            daftarPesanan.add(new PesananExpress("ORD-04", "Komunitas Motor", "Emblem Punggung", 15000, 12, 1, 5, mesin8Head));

            // 3. Urutkan dari estimasi waktu tercepat (Lambda + Comparator, tanpa instanceof)
            daftarPesanan.sort(Comparator.comparingDouble(p -> {
                try {
                    return p.hitungEstimasiMenit();
                } catch (BordirException e) {
                    return Double.MAX_VALUE;
                }
            }));

            // 4. Tampilkan hasil perhitungan
            for (PesananBordir p : daftarPesanan) {
                System.out.printf("[%s - %s] %s (%s) | %d pcs | %d stitch | Mesin: %s -> Estimasi: %s%n",
                        p.getKodePesanan(),
                        p.getJenisLayanan(),
                        p.getNamaPelanggan(),
                        p.getNamaBordir(),
                        p.getJumlahPcs(),
                        p.getJumlahStitch(),
                        p.getMesin().getNamaMesin(),
                        p.getFormatWaktuProduksi());
            }

            // 5. Uji coba Custom Exception (input salah: stitch 0)
            System.out.println("\n=== UJI VALIDASI EXCEPTION ===");
            PesananBordir pesananSalah = new PesananReguler("ORD-99", "Test Error", "Topi Error", 0, 10, 3, 2, mesin1Head);
            daftarPesanan.add(pesananSalah);

        } catch (BordirException e) {
            System.out.println("Berhasil menangkap error: " + e.getMessage());
        }
    }
}