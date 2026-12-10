package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.KapasitasMesinException;

public interface EstimasiProduksi {
    double hitungEstimasiMenit() throws KapasitasMesinException;
    String getJenisLayanan();
}