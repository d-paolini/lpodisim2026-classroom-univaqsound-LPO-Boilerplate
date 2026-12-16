package com.univaqSound.domain;

// i tre stati in cui si puo' trovare il player
public enum StatoPlayer {
    FERMO("Fermo"),
    IN_RIPRODUZIONE("In riproduzione"),
    IN_PAUSA("In pausa");

    private final String descrizione;

    StatoPlayer(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getDescrizione() {
        return descrizione;
    }

    @Override
    public String toString() {
        return descrizione;
    }
}
