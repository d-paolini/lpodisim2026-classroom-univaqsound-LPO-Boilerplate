package com.univaqSound.view;

public class ViewException extends Exception {

    public ViewException(String messaggio) {
        super(messaggio);
    }

    public ViewException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}