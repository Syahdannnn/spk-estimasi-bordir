package com.syahdan.spkbordir.service;

import com.syahdan.spkbordir.exception.BordirException;
import com.syahdan.spkbordir.model.HasilPrioritas;
import com.syahdan.spkbordir.model.KriteriaSPK;
import com.syahdan.spkbordir.model.PesananBordir;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MetodeSAW implements MetodePerhitunganSPK {

    @Override
    public String getNamaMetode() {
        return "SAW (Simple Additive Weighting)";
    }

    @Override
    public List<HasilPrioritas> hitungPrioritas(List<PesananBordir> daftarPesanan, List<KriteriaSPK> daftarKriteria)
            throws BordirException {
        validasiInput(daftarPesanan, daftarKriteria);

        int n = daftarPesanan.size();
        int m = daftarKriteria.size();
        double[][] matriks = new double[n][m];

        // 1. Bentuk matriks keputusan (C1: Estimasi Waktu, C2: Deadline, C3: Jumlah Pcs, C4: Jumlah Warna)
        for (int i = 0; i < n; i++) {
            PesananBordir p = daftarPesanan.get(i);
            matriks[i][0] = p.hitungEstimasiMenit();
            matriks[i][1] = p.getDeadlineHari();
            matriks[i][2] = p.getJumlahPcs();
            matriks[i][3] = p.getJumlahWarna();
        }

        // 2. Cari nilai Max (Benefit) dan Min (Cost) tiap kolom
        double[] maxKolom = new double[m];
        double[] minKolom = new double[m];
        for (int j = 0; j < m; j++) {
            maxKolom[j] = Double.MIN_VALUE;
            minKolom[j] = Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                if (matriks[i][j] > maxKolom[j]) maxKolom[j] = matriks[i][j];
                if (matriks[i][j] < minKolom[j]) minKolom[j] = matriks[i][j];
            }
        }

        // 3. Normalisasi & hitung nilai preferensi (V)
        List<HasilPrioritas> hasilList = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double skorV = 0;
            for (int j = 0; j < m; j++) {
                KriteriaSPK k = daftarKriteria.get(j);
                double r;
                if (k.getTipe().equalsIgnoreCase("Benefit")) {
                    r = matriks[i][j] / maxKolom[j];
                } else {
                    r = minKolom[j] / matriks[i][j];
                }
                skorV += k.getBobot() * r;
            }
            hasilList.add(new HasilPrioritas(daftarPesanan.get(i), skorV, 0));
        }

        // 4. Urutkan dari skor tertinggi ke terendah & beri peringkat
        hasilList.sort(Comparator.comparingDouble(HasilPrioritas::getNilaiPreferensi).reversed());
        for (int i = 0; i < hasilList.size(); i++) {
            hasilList.get(i).setPeringkat(i + 1);
        }

        return hasilList;
    }
}