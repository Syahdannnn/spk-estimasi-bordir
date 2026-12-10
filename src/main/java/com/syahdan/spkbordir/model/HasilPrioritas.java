package com.syahdan.spkbordir.model;

public class HasilPrioritas {
    private PesananBordir pesanan;
    private double nilaiPreferensi;
    private int peringkat;

    public HasilPrioritas(PesananBordir pesanan, double nilaiPreferensi, int peringkat) {
        this.pesanan = pesanan;
        this.nilaiPreferensi = nilaiPreferensi;
        this.peringkat = peringkat;
    }

    public PesananBordir getPesanan() { return pesanan; }
    public double getNilaiPreferensi() { return nilaiPreferensi; }
    public int getPeringkat() { return peringkat; }
    public void setPeringkat(int peringkat) { this.peringkat = peringkat; }
}