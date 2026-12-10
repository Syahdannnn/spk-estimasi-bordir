package com.syahdan.spkbordir.model;

public class MesinBordir {
    private String kodeMesin;
    private String namaMesin;
    private int jumlahHead;
    private int rpmStandar;

    public MesinBordir(String kodeMesin, String namaMesin, int jumlahHead, int rpmStandar) {
        this.kodeMesin = kodeMesin;
        this.namaMesin = namaMesin;
        this.jumlahHead = jumlahHead;
        this.rpmStandar = rpmStandar;
    }

    public String getKodeMesin() { return kodeMesin; }
    public String getNamaMesin() { return namaMesin; }
    public int getJumlahHead() { return jumlahHead; }
    public int getRpmStandar() { return rpmStandar; }

    @Override
    public String toString() {
        return namaMesin + " (" + jumlahHead + " Head, " + rpmStandar + " RPM)";
    }
}