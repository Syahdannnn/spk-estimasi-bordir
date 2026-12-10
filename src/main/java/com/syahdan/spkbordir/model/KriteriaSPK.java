package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.BobotKriteriaTidakValidException;

public class KriteriaSPK {
    private String kodeKriteria;
    private String namaKriteria;
    private double bobot;
    private String tipe; // "Benefit" atau "Cost"

    public KriteriaSPK(String kodeKriteria, String namaKriteria, double bobot, String tipe)
            throws BobotKriteriaTidakValidException {
        if (bobot <= 0 || bobot > 1.0) {
            throw new BobotKriteriaTidakValidException("Bobot kriteria '" + namaKriteria + "' harus di antara 0.01 dan 1.0!");
        }
        if (!tipe.equalsIgnoreCase("Benefit") && !tipe.equalsIgnoreCase("Cost")) {
            throw new BobotKriteriaTidakValidException("Tipe kriteria harus 'Benefit' atau 'Cost'!");
        }
        this.kodeKriteria = kodeKriteria;
        this.namaKriteria = namaKriteria;
        this.bobot = bobot;
        this.tipe = tipe;
    }

    public String getKodeKriteria() { return kodeKriteria; }
    public String getNamaKriteria() { return namaKriteria; }
    public double getBobot() { return bobot; }
    public String getTipe() { return tipe; }
}