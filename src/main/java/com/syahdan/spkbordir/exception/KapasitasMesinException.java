package com.syahdan.spkbordir.exception;

public class KapasitasMesinException extends BordirException {
    public KapasitasMesinException(String pesan) {
        super("Kendala Mesin Bordir: " + pesan);
    }
}