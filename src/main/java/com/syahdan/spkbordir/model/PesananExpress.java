package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.DataPesananTidakValidException;
import com.syahdan.spkbordir.exception.KapasitasMesinException;

public class PesananExpress extends PesananBordir {

    public PesananExpress(String kodePesanan, String namaPelanggan, int jumlahStitch,
                          int jumlahPcs, int deadlineHari, int jumlahWarna, MesinBordir mesin)
            throws DataPesananTidakValidException {
        super(kodePesanan, namaPelanggan, jumlahStitch, jumlahPcs, deadlineHari, jumlahWarna, mesin);
    }

    @Override
    public double hitungEstimasiMenit() throws KapasitasMesinException {
        if (getMesin() == null || getMesin().getJumlahHead() <= 0 || getMesin().getRpmStandar() <= 0) {
            throw new KapasitasMesinException("Spesifikasi mesin bordir belum dipilih atau tidak valid.");
        }
        double jumlahBatch = Math.ceil((double) getJumlahPcs() / getMesin().getJumlahHead());
        // Mode express menaikkan efisiensi RPM 10% dan persiapan benang lebih cepat
        double rpmExpress = getMesin().getRpmStandar() * 1.10;
        double waktuJahitMenit = (jumlahBatch * getJumlahStitch()) / rpmExpress;
        double waktuGantiBenang = getJumlahWarna() * 1.0;
        return Math.round((waktuJahitMenit + waktuGantiBenang) * 100.0) / 100.0;
    }

    @Override
    public String getJenisLayanan() {
        return "Express";
    }
}