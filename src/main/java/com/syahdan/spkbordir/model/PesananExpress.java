package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.DataPesananTidakValidException;
import com.syahdan.spkbordir.exception.KapasitasMesinException;

public class PesananExpress extends PesananBordir {

    public PesananExpress(String kodePesanan, String namaPelanggan, String namaBordir, int jumlahStitch,
                          int jumlahPcs, int deadlineHari, int jumlahWarna, MesinBordir mesin)
            throws DataPesananTidakValidException {
        super(kodePesanan, namaPelanggan, namaBordir, jumlahStitch, jumlahPcs, deadlineHari, jumlahWarna, mesin);
    }

    @Override
    public double hitungEstimasiMenit() throws KapasitasMesinException {
        // Mode express: prioritas & ritme operator lebih cepat ~10%
        double totalMenit = hitungMenitDasarRealistis() * 0.90;
        return Math.round(totalMenit * 100.0) / 100.0;
    }

    @Override
    public String getJenisLayanan() {
        return "Express";
    }
}