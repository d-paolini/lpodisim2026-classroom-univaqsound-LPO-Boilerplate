package com.univaqSound.business;

// Errore nella lettura o nella scrittura dei file dei dati.
public class PersistenzaException extends BusinessException {

    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
