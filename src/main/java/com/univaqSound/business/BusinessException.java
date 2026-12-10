package com.univaqSound.business;

public class BusinessException extends Exception {

    public BusinessException(String messaggio) {
        super(messaggio);
    }

    public BusinessException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}