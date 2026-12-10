package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.DataPesananTidakValidException;
import com.syahdan.spkbordir.exception.KapasitasMesinException;

public class PesananReguler extends PesananBordir {

    public PesananReguler(String kodePesanan, String namaPelanggan, int jumlahStitch,
                          int jumlahPcs, int deadlineHari, int jumlahWarna, MesinBordir mesin)
            throws DataPesananTidakValidException {
        super(kodePesanan, namaPelanggan, jumlahStitch, jumlahPcs, deadlineHari, jumlahWarna, mesin);
    }

    @Override
    public double hitungEstimasiMenit() throws KapasitasMesinException {
        if (getMesin() == null || getMesin().getJumlahHead() <= 0 || getMesin().getRpmStandar() <= 0) {
            throw new KapasitasMesinException("Spesifikasi mesin bordir belum dipilih atau tidak valid.");
        }
        // Jumlah putaran batch produksi berdasarkan jumlah head mesin
        double jumlahBatch = Math.ceil((double) getJumlahPcs() / getMesin().getJumlahHead());
        double waktuJahitMenit = (jumlahBatch * getJumlahStitch()) / getMesin().getRpmStandar();
        double waktuGantiBenang = getJumlahWarna() * 2.0; // 2 menit per warna
        return Math.round((waktuJahitMenit + waktuGantiBenang) * 100.0) / 100.0;
    }

    @Override
    public String getJenisLayanan() {
        return "Reguler";
    }
}