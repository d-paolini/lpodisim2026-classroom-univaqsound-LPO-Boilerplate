package com.univaqSound.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArtistaGruppo extends Artista {

    private List<Artista> componenti;

    public ArtistaGruppo() {
        super();
        this.componenti = new ArrayList<>();
    }

    public ArtistaGruppo(String nomeArte, String biografia, GenereMusicale genere) {
        super(nomeArte, biografia, genere);
        this.componenti = new ArrayList<>();
    }

    public void aggiungiComponente(Artista a) {
        if (a == null) {
            throw new IllegalArgumentException("Il componente non può essere null.");
        }
        if (a == this) {
            throw new IllegalArgumentException("Un gruppo non può contenere sé stesso.");
        }
        if (this.componenti.contains(a)) {
            throw new IllegalArgumentException("Il componente è già presente nel gruppo.");
        }
        if (contieneNelSottoalbero(a, this)) {
            throw new IllegalArgumentException("Riferimento circolare rilevato tra gruppi.");
        }
        this.componenti.add(a);
    }

    public void rimuoviComponente(Artista a) {
        if (a != null) {
            this.componenti.remove(a);
        }
    }

    public List<Artista> getComponenti() {
        return Collections.unmodifiableList(componenti);
    }

    private boolean contieneNelSottoalbero(Artista candidato, Artista target) {
        if (candidato instanceof ArtistaGruppo gruppo) {
            for (Artista membro : gruppo.getComponenti()) {
                if (membro == target || contieneNelSottoalbero(membro, target)) {
                    return true;
                }
            }
        }
        return false;
    }
}