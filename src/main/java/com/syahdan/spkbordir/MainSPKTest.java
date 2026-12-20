package com.syahdan.spkbordir;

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
import java.util.ArrayList;
import java.util.List;

public class MainSPKTest {
    public static void main(String[] args) {
        System.out.println("=== UJI COBA ESTIMASI & SPK PRIORITAS PRODUKSI BORDIR ===");

        MesinBordir mesin1Head = new MesinBordir("MSN-01", "Mesin 1-Head", 1, 500);
        MesinBordir mesin8Head = new MesinBordir("MSN-02", "Mesin 8-Head", 8, 400);

        List<PesananBordir> daftarPesanan = new ArrayList<>();
        List<KriteriaSPK> daftarKriteria = new ArrayList<>();

        try {
            // 1. Minimal 5 Alternatif Pesanan (dengan namaBordir)
            daftarPesanan.add(new PesananReguler("ORD-01", "SMA Negeri 1", "Logo Sekolah", 12000, 30, 5, 4, mesin8Head));
            daftarPesanan.add(new PesananExpress("ORD-02", "Konveksi Maju", "Topi Komunitas", 8500, 15, 2, 3, mesin1Head));
            daftarPesanan.add(new PesananReguler("ORD-03", "Toko Seragam Jaya", "Badge Seragam", 20000, 60, 7, 6, mesin8Head));
            daftarPesanan.add(new PesananExpress("ORD-04", "Komunitas Motor", "Emblem Punggung", 15000, 12, 1, 5, mesin1Head));
            daftarPesanan.add(new PesananReguler("ORD-05", "Koperasi Karyawan", "Logo Kemeja", 10000, 40, 4, 2, mesin8Head));

            // 2. Minimal 4 Kriteria Berbobot (Total bobot = 1.0)
            daftarKriteria.add(new KriteriaSPK("C1", "Estimasi Waktu Produksi", 0.30, "Cost"));
            daftarKriteria.add(new KriteriaSPK("C2", "Tenggat Waktu (Deadline)", 0.35, "Cost"));
            daftarKriteria.add(new KriteriaSPK("C3", "Jumlah Pesanan (Pcs)", 0.20, "Benefit"));
            daftarKriteria.add(new KriteriaSPK("C4", "Jumlah Warna Benang", 0.15, "Cost"));

            // 3. Uji Strategy Pattern 1: Metode SAW
            MetodePerhitunganSPK strategi = new MetodeSAW();
            tampilkanHasilSPK(strategi, daftarPesanan, daftarKriteria);

            // 4. Uji Strategy Pattern 2: Ganti dinamis ke Metode TOPSIS
            strategi = new MetodeTOPSIS();
            tampilkanHasilSPK(strategi, daftarPesanan, daftarKriteria);

        } catch (BordirException e) {
            System.out.println("Error Terdeteksi: " + e.getMessage());
        }
    }

    private static void tampilkanHasilSPK(MetodePerhitunganSPK metode,
                                          List<PesananBordir> pesanan,
                                          List<KriteriaSPK> kriteria) throws BordirException {
        System.out.println("\n--- HASIL PERANGKINGAN METODE: " + metode.getNamaMetode() + " ---");
        List<HasilPrioritas> hasil = metode.hitungPrioritas(pesanan, kriteria);
        for (HasilPrioritas h : hasil) {
            PesananBordir p = h.getPesanan();
            System.out.printf("Peringkat #%d | [%s - %s] %s (%s) | Mesin: %s | Estimasi: %s | Skor: %.4f%n",
                    h.getPeringkat(),
                    p.getKodePesanan(),
                    p.getJenisLayanan(),
                    p.getNamaPelanggan(),
                    p.getNamaBordir(),
                    p.getMesin().getNamaMesin(),
                    p.getFormatWaktuProduksi(),
                    h.getNilaiPreferensi());
        }
    }
}