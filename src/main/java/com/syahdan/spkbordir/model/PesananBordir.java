package com.syahdan.spkbordir.model;

import com.syahdan.spkbordir.exception.DataPesananTidakValidException;
import com.syahdan.spkbordir.exception.KapasitasMesinException;

public abstract class PesananBordir implements EstimasiProduksi {
    private String kodePesanan;
    private String namaPelanggan;
    private String namaBordir;
    private int jumlahStitch;
    private int jumlahPcs;
    private int deadlineHari;
    private int jumlahWarna;
    private MesinBordir mesin;

    public PesananBordir(String kodePesanan, String namaPelanggan, String namaBordir, int jumlahStitch,
                         int jumlahPcs, int deadlineHari, int jumlahWarna, MesinBordir mesin)
            throws DataPesananTidakValidException {
        if (namaBordir == null || namaBordir.trim().isEmpty()) {
            throw new DataPesananTidakValidException("Nama bordiran wajib diisi.");
        }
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
        this.namaBordir = namaBordir;
        this.jumlahStitch = jumlahStitch;
        this.jumlahPcs = jumlahPcs;
        this.deadlineHari = deadlineHari;
        this.jumlahWarna = jumlahWarna;
        this.mesin = mesin;
    }

    @Override
    public abstract double hitungEstimasiMenit() throws KapasitasMesinException;

    // Rumus dasar realistis untuk dipanggil di PesananReguler & PesananExpress
    protected double hitungMenitDasarRealistis() throws KapasitasMesinException {
        if (mesin == null || mesin.getJumlahHead() <= 0 || mesin.getRpmStandar() <= 0) {
            throw new KapasitasMesinException("Spesifikasi mesin bordir belum dipilih atau tidak valid.");
        }

        int totalPutaran = (int) Math.ceil((double) jumlahPcs / mesin.getJumlahHead());
        double menitJahitPerPutaran = (double) jumlahStitch / mesin.getRpmStandar();
        double menitGantiWarna = jumlahWarna * 0.5;   // trim / ganti warna per putaran
        double menitPasangLepas = 8.0;                // pasang–lepas frame / hooping per putaran

        return totalPutaran * (menitJahitPerPutaran + menitGantiWarna + menitPasangLepas);
    }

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
    public String getNamaBordir() { return namaBordir; }
    public int getJumlahStitch() { return jumlahStitch; }
    public int getJumlahPcs() { return jumlahPcs; }
    public int getDeadlineHari() { return deadlineHari; }
    public int getJumlahWarna() { return jumlahWarna; }
    public MesinBordir getMesin() { return mesin; }
}