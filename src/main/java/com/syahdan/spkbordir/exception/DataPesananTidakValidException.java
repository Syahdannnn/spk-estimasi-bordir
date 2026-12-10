package com.syahdan.spkbordir.exception;

public class DataPesananTidakValidException extends BordirException {
    public DataPesananTidakValidException(String pesan) {
        super("Data Pesanan Tidak Valid: " + pesan);
    }
}