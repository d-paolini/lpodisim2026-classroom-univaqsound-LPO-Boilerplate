package com.univaqSound.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Gestisce la cronologia degli ascolti effettuati dall'utente.
public class CronologiaAscolti {

    private final List<VoceCronologia> voci;

    public CronologiaAscolti() {
        this.voci = new ArrayList<>();
    }
    // Scollega il brano eliminato da tutte le voci
    // della cronologia che lo contengono.
    public void scollegaBrano(Brano b) {

        if (b == null) {
            throw new IllegalArgumentException(
                "Brano obbligatorio.");
        }

        for (VoceCronologia voce : voci) {

            if (voce.getBrano() == b) {
                voce.scollegaBrano();
            }
        }
    }

    // Ripristina dalla persistenza un ascolto
    // relativo a un brano eliminato dal catalogo.
    public void ripristinaAscoltoSenzaBrano(
            LocalDateTime istante,
            int durataEffettivaSecondi) {

        voci.add(new VoceCronologia(
            istante, durataEffettivaSecondi
        ));
    }

    // Registra un nuovo ascolto nella cronologia.
    public void registra(Brano b, LocalDateTime istante,
                         int durataEffettivaSecondi) {

        // I controlli sui parametri sono effettuati
        // dal costruttore di VoceCronologia.
        VoceCronologia voce = new VoceCronologia(
            b, istante, durataEffettivaSecondi
        );

        voci.add(voce);
    }

    // Restituisce una copia della lista per proteggere
    // la struttura interna della cronologia.
    public List<VoceCronologia> getVoci() {
        return new ArrayList<>(voci);
    }
}