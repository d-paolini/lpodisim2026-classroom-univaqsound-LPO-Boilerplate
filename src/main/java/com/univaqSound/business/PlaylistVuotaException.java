package com.univaqSound.business;

/**
 * Eccezione sollevata quando si tenta di avviare
 * la riproduzione di una playlist vuota.
 */
public class PlaylistVuotaException extends BusinessException {

    public PlaylistVuotaException(String messaggio) {
        super(messaggio);
    }
}