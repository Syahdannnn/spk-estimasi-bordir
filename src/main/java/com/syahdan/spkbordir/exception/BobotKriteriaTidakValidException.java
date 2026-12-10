package com.syahdan.spkbordir.exception;

public class BobotKriteriaTidakValidException extends BordirException {
    public BobotKriteriaTidakValidException(String pesan) {
        super("Bobot Kriteria Salah: " + pesan);
    }
}