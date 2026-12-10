package com.univaqSound.domain;

public enum GenereMusicale {
    ROCK("Rock"),
    POP("Pop"),
    JAZZ("Jazz"),
    CLASSICA("Classica"),
    HIP_HOP("Hip-Hop"),
    ELETTRONICA("Elettronica"),
    ALTRO("Altro");

    private final String descrizione;

    GenereMusicale(String descrizione) {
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