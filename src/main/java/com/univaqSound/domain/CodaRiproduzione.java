package com.univaqSound.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// la coda dei brani in ascolto.
// si occupa solo dell'ordine dei brani, dello shuffle e del repeat.
// il tempo e lo stato del player (play, pausa, stop) li gestisce il PlayerService.
public class CodaRiproduzione implements Riproducibile {

    // i brani nell'ordine in cui sono stati caricati (serve per togliere lo shuffle)
    private List<Brano> braniOriginali = new ArrayList<>();

    // i brani nell'ordine in cui vengono ascoltati (mescolati se lo shuffle e' attivo)
    private List<Brano> ordine = new ArrayList<>();

    // posizione del brano corrente dentro "ordine", -1 se la coda e' vuota
    private int indiceCorrente = -1;
    private boolean shuffle = false;
    private ModalitaRepeat repeat = ModalitaRepeat.NESSUNA;

    // carica una playlist, un brano o qualsiasi cosa sia Riproducibile.
    // La lista viene copiata: se poi la playlist cambia, la coda resta uguale.
    public void carica(Riproducibile r) {
        if (r == null) {
            throw new IllegalArgumentException("Non c'è niente da caricare nella coda.");
        }
        braniOriginali = new ArrayList<>(r.getBrani());
        ordine = new ArrayList<>(braniOriginali);
        if (shuffle) {
            Collections.shuffle(ordine);
        }
        // si parte dal primo brano se c'e'
        if (ordine.isEmpty()) {
            indiceCorrente = -1;
        } else {
            indiceCorrente = 0;
        }
    }

    // il brano che si sta ascoltando, null se la coda e' vuota
    public Brano getBranoCorrente() {
        if (indiceCorrente < 0) {
            return null;
        }
        return ordine.get(indiceCorrente);
    }

    // pulsante Avanti: passa sempre al brano dopo, anche con il repeat del singolo brano.
    // se siamo all'ultimo brano: con INTERA_CODA si riparte dal primo,
    // altrimenti restituisce null e il brano corrente non cambia.
    public Brano successivo() {
        if (ordine.isEmpty()) {
            return null;
        }
        if (indiceCorrente < ordine.size() - 1) {
            indiceCorrente++;
        } else if (repeat == ModalitaRepeat.INTERA_CODA) {
            indiceCorrente = 0;
        } else {
            return null;
        }
        return getBranoCorrente();
    }

    // pulsante Indietro: torna al brano prima.
    // Se siamo al primo brano: con INTERA_CODA si va all'ultimo,
    // altrimenti restituisce null e il brano corrente non cambia.
    public Brano precedente() {
        if (ordine.isEmpty()) {
            return null;
        }
        if (indiceCorrente > 0) {
            indiceCorrente--;
        } else if (repeat == ModalitaRepeat.INTERA_CODA) {
            indiceCorrente = ordine.size() - 1;
        } else {
            return null;
        }
        return getBranoCorrente();
    }

    // il brano e' finito da solo: con SINGOLO_BRANO si riascolta lo stesso brano,
    // negli altri casi si fa come il pulsante Avanti.
    public Brano fineBrano() {
        if (ordine.isEmpty()) {
            return null;
        }
        if (repeat == ModalitaRepeat.SINGOLO_BRANO) {
            return getBranoCorrente();
        }
        return successivo();
    }

    // accende o spegne lo shuffle. Il brano che si sta ascoltando non cambia.
    public void impostaShuffle(boolean attivo) {
        if (attivo == shuffle) {
            return; // niente da cambiare
        }
        shuffle = attivo;
        if (ordine.isEmpty()) {
            return;
        }
        Brano corrente = getBranoCorrente();
        ordine = new ArrayList<>(braniOriginali);
        if (shuffle) {
            // mescolo gli altri brani e metto quello corrente in testa
            ordine.remove(corrente);
            Collections.shuffle(ordine);
            ordine.add(0, corrente);
            indiceCorrente = 0;
        } else {
            // torno all'ordine originale, ripartendo dal brano corrente
            indiceCorrente = ordine.indexOf(corrente);
        }
    }

    public boolean isShuffle() {
        return shuffle;
    }

    public void impostaRepeat(ModalitaRepeat m) {
        if (m == null) {
            throw new IllegalArgumentException("La modalità di repeat è obbligatoria.");
        }
        repeat = m;
    }

    public ModalitaRepeat getModalitaRepeat() {
        return repeat;
    }

    // i brani nell'ordine in cui verranno ascoltati (copia, per la vista della coda)
    @Override
    public List<Brano> getBrani() {
        return new ArrayList<>(ordine);
    }

    @Override
    public int getDurataTotale() {
        int totale = 0;
        for (Brano brano : ordine) {
            totale += brano.getDurataSecondi();
        }
        return totale;
    }
}
