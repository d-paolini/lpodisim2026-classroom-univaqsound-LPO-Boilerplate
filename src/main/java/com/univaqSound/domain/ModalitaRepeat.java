package com.univaqSound.domain;

// come si comporta la coda quando un brano finisce
public enum ModalitaRepeat {
    NESSUNA("Repeat disattivato"),
    SINGOLO_BRANO("Ripeti brano"),
    INTERA_CODA("Ripeti coda");

    private final String descrizione;

    ModalitaRepeat(String descrizione) {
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
