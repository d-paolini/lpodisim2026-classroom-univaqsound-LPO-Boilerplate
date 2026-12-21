package com.univaqSound.domain;

import java.time.LocalDateTime;

// Rappresenta un singolo ascolto effettuato dall'utente.
    public class VoceCronologia {

    private  Brano brano; // non final perche devo poter puntare a null per eliminare il brano
    private final LocalDateTime istante;
    private final int durataEffettivaSecondi;

    // Registra un ascolto associato a un brano esistente.
    public VoceCronologia(Brano brano, LocalDateTime istante,
                        int durataEffettivaSecondi) {

        this(istante, durataEffettivaSecondi);

        if (brano == null) {
            throw new IllegalArgumentException(
                "Brano obbligatorio.");
        }

        this.brano = brano;
    }

    // Permette di ripristinare un ascolto relativo
    // a un brano precedentemente eliminato.
    VoceCronologia(LocalDateTime istante,
                int durataEffettivaSecondi) {

    if (istante == null) {
        throw new IllegalArgumentException(
            "Istante di ascolto obbligatorio.");
    }

    if (durataEffettivaSecondi <= 0) {
        throw new IllegalArgumentException(
            "La durata deve essere positiva.");
    }

    this.brano = null;
    this.istante = istante;
    this.durataEffettivaSecondi = durataEffettivaSecondi;
    }
    // Rimuove il riferimento al brano eliminato,
    // conservando le informazioni relative all'ascolto.
    void scollegaBrano() {
    this.brano = null;
    }

    public Brano getBrano() {
        return brano;
    }

    public LocalDateTime getIstante() {
        return istante;
    }

    public int getDurataEffettivaSecondi() {
        return durataEffettivaSecondi;
    }
}