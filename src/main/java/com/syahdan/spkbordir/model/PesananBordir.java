package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.DataPesananTidakValidException;
import com.syahdan.spkbordir.exception.KapasitasMesinException;

public abstract class PesananBordir implements EstimasiProduksi {
    private String kodePesanan;
    private String namaPelanggan;
    private int jumlahStitch;
    private int jumlahPcs;
    private int deadlineHari;
    private int jumlahWarna;
    private MesinBordir mesin;

    public PesananBordir(String kodePesanan, String namaPelanggan, int jumlahStitch,
                         int jumlahPcs, int deadlineHari, int jumlahWarna, MesinBordir mesin)
            throws DataPesananTidakValidException {
        if (jumlahStitch <= 0 || jumlahPcs <= 0) {
            throw new DataPesananTidakValidException("Jumlah stitch dan jumlah pcs harus lebih dari 0.");
        }
        if (deadlineHari <= 0) {
            throw new DataPesananTidakValidException("Sisa deadline minimal 1 hari.");
        }
        if (jumlahWarna < 1 || jumlahWarna > 12) {
            throw new DataPesananTidakValidException("Jumlah warna benang harus antara 1 sampai 12.");
        }
        this.kodePesanan = kodePesanan;
        this.namaPelanggan = namaPelanggan;
        this.jumlahStitch = jumlahStitch;
        this.jumlahPcs = jumlahPcs;
        this.deadlineHari = deadlineHari;
        this.jumlahWarna = jumlahWarna;
        this.mesin = mesin;
    }

    @Override
    public abstract double hitungEstimasiMenit() throws KapasitasMesinException;

    // Method baru untuk format lengkap Jam dan Menit
    public String getFormatWaktuProduksi() throws KapasitasMesinException {
        double totalMenit = hitungEstimasiMenit();
        int jam = (int) (totalMenit / 60);
        int sisaMenit = (int) Math.round(totalMenit % 60);

        if (sisaMenit == 60) {
            jam += 1;
            sisaMenit = 0;
        }

        if (jam > 0) {
            return String.format("%d jam %d menit (%.2f mnt)", jam, sisaMenit, totalMenit);
        } else {
            return String.format("%d menit (%.2f mnt)", sisaMenit, totalMenit);
        }
    }

    public String getKodePesanan() { return kodePesanan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public int getJumlahStitch() { return jumlahStitch; }
    public int getJumlahPcs() { return jumlahPcs; }
    public int getDeadlineHari() { return deadlineHari; }
    public int getJumlahWarna() { return jumlahWarna; }
    public MesinBordir getMesin() { return mesin; }
}