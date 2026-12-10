package com.syahdan.spkbordir.service;

import com.syahdan.spkbordir.exception.BordirException;
import com.syahdan.spkbordir.model.HasilPrioritas;
import com.syahdan.spkbordir.model.KriteriaSPK;
import com.syahdan.spkbordir.model.PesananBordir;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MetodeTOPSIS implements MetodePerhitunganSPK {

    @Override
    public String getNamaMetode() {
        return "TOPSIS (Technique for Order Preference by Similarity to Ideal Solution)";
    }

    @Override
    public List<HasilPrioritas> hitungPrioritas(List<PesananBordir> daftarPesanan, List<KriteriaSPK> daftarKriteria)
            throws BordirException {
        validasiInput(daftarPesanan, daftarKriteria);

        int n = daftarPesanan.size();
        int m = daftarKriteria.size();
        double[][] matriks = new double[n][m];

        // 1. Bentuk matriks keputusan
        for (int i = 0; i < n; i++) {
            PesananBordir p = daftarPesanan.get(i);
            matriks[i][0] = p.hitungEstimasiMenit();
            matriks[i][1] = p.getDeadlineHari();
            matriks[i][2] = p.getJumlahPcs();
            matriks[i][3] = p.getJumlahWarna();
        }

        // 2. Pembagi normalisasi Euclidean
        double[] pembagi = new double[m];
        for (int j = 0; j < m; j++) {
            double jumlahKuadrat = 0;
            for (int i = 0; i < n; i++) {
                jumlahKuadrat += Math.pow(matriks[i][j], 2);
            }
            pembagi[j] = Math.sqrt(jumlahKuadrat);
        }

        // 3. Matriks ternormalisasi terbobot (Y)
        double[][] y = new double[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                double r = matriks[i][j] / pembagi[j];
                y[i][j] = r * daftarKriteria.get(j).getBobot();
            }
        }

        // 4. Solusi ideal positif (A+) dan negatif (A-)
        double[] idealPositif = new double[m];
        double[] idealNegatif = new double[m];
        for (int j = 0; j < m; j++) {
            double max = Double.MIN_VALUE;
            double min = Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                if (y[i][j] > max) max = y[i][j];
                if (y[i][j] < min) min = y[i][j];
            }
            if (daftarKriteria.get(j).getTipe().equalsIgnoreCase("Benefit")) {
                idealPositif[j] = max;
                idealNegatif[j] = min;
            } else {
                idealPositif[j] = min;
                idealNegatif[j] = max;
            }
        }

        // 5. Hitung jarak D+, D-, dan nilai preferensi (V)
        List<HasilPrioritas> hasilList = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double dPlus = 0;
            double dMinus = 0;
            for (int j = 0; j < m; j++) {
                dPlus += Math.pow(y[i][j] - idealPositif[j], 2);
                dMinus += Math.pow(y[i][j] - idealNegatif[j], 2);
            }
            dPlus = Math.sqrt(dPlus);
            dMinus = Math.sqrt(dMinus);
            double skorV = (dPlus + dMinus == 0) ? 0 : dMinus / (dPlus + dMinus);
            hasilList.add(new HasilPrioritas(daftarPesanan.get(i), skorV, 0));
        }

        // 6. Urutkan dari skor tertinggi ke terendah & beri peringkat
        hasilList.sort(Comparator.comparingDouble(HasilPrioritas::getNilaiPreferensi).reversed());
        for (int i = 0; i < hasilList.size(); i++) {
            hasilList.get(i).setPeringkat(i + 1);
        }

        return hasilList;
    }
}