package com.syahdan.spkbordir.service;

import com.syahdan.spkbordir.exception.BobotKriteriaTidakValidException;
import com.syahdan.spkbordir.exception.BordirException;
import com.syahdan.spkbordir.model.HasilPrioritas;
import com.syahdan.spkbordir.model.KriteriaSPK;
import com.syahdan.spkbordir.model.PesananBordir;
import java.util.List;

/**
 * DESIGN PATTERN: STRATEGY PATTERN (Behavioral Design Pattern)
 * 
 * ALASAN PEMILIHAN PATTERN:
 * Sistem Pendukung Keputusan (SPK) estimasi dan prioritas pesanan bordir ini membutuhkan 
 * dua algoritma perangkingan yang berbeda (SAW dan TOPSIS) untuk mengevaluasi kriteria 
 * produksi yang sama. Dengan menerapkan Strategy Pattern melalui interface MetodePerhitunganSPK, 
 * algoritma perhitungan matematis dienkapsulasi ke dalam kelas-kelas terpisah sehingga 
 * terhindar dari penumpukan percabangan if-else di lapisan Controller maupun View. 
 * Pemisahan ini juga mematuhi prinsip Open/Closed (OCP) karena penambahan metode SPK baru 
 * di masa mendatang tidak akan merusak kode tampilan maupun akses database yang sudah ada.
 * 
 * DUA KEMUNGKINAN NYATA DI DOMAIN PRODUKSI BORDIR:
 * 1. Perbandingan Keputusan oleh Admin Produksi: Saat antrean mesin 1-Head dan 8-Head sedang 
 *    padat, admin atau pemilik usaha bordir dapat beralih secara dinamis dari metode SAW 
 *    (perhitungan bobot langsung) ke metode TOPSIS (jarak solusi ideal) hanya lewat satu 
 *    pilihan dropdown di GUI untuk membandingkan pesanan mana yang paling mendesak dikerjakan.
 * 2. Penambahan Metode SPK Baru di Masa Depan: Apabila bengkel bordir ingin menambahkan 
 *    metode perhitungan baru seperti Weighted Product (WP) atau AHP untuk mengevaluasi 
 *    pesanan khusus musiman (seperti seragam tahun ajaran baru), developer cukup membuat satu 
 *    class baru yang mengimplementasikan interface ini tanpa mengubah class PesananBordir, 
 *    Controller, maupun Form GUI.
 */
public interface MetodePerhitunganSPK {
    String getNamaMetode();
    List<HasilPrioritas> hitungPrioritas(List<PesananBordir> daftarPesanan, List<KriteriaSPK> daftarKriteria)
            throws BordirException;

    default void validasiInput(List<PesananBordir> daftarPesanan, List<KriteriaSPK> daftarKriteria)
            throws BordirException {
        if (daftarPesanan == null || daftarPesanan.isEmpty()) {
            throw new BordirException("Daftar pesanan bordir tidak boleh kosong!");
        }
        if (daftarKriteria == null || daftarKriteria.size() < 4) {
            throw new BobotKriteriaTidakValidException("Minimal harus ada 4 kriteria penilaian SPK!");
        }
        double totalBobot = 0;
        for (KriteriaSPK k : daftarKriteria) {
            totalBobot += k.getBobot();
        }
        if (Math.abs(totalBobot - 1.0) > 0.001) {
            throw new BobotKriteriaTidakValidException(
                    String.format("Total bobot kriteria harus sama dengan 1.0 (Saat ini: %.2f)", totalBobot));
        }
    }
}