package com.univaqSound.business;

public class DuplicatoException extends BusinessException {

    public DuplicatoException(String messaggio) {
        super(messaggio);
    }

    public DuplicatoException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}