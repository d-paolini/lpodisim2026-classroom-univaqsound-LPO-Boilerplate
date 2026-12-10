package com.univaqSound.business;

public class BranoNonTrovatoException extends BusinessException {

    public BranoNonTrovatoException(String messaggio) {
        super(messaggio);
    }

    public BranoNonTrovatoException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}