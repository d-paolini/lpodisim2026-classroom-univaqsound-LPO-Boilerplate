package com.univaqSound.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Playlist implements Riproducibile {
    private String nome;
    private String descrizione;
    private LocalDate dataCreazione;
    private final List<Brano> brani = new ArrayList<>();

    public Playlist(String nome, String descrizione, LocalDate dataCreazione) {
        this.nome = nome;
        this.descrizione = descrizione;
        this.dataCreazione = dataCreazione;
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public LocalDate getDataCreazione() {
        return dataCreazione;
    }

    public void aggiungiBrano(Brano b) {
        if (b == null) {
            throw new IllegalArgumentException("Il brano non può essere null");
        }
        brani.add(b);
    }

    public void rimuoviBrano(Brano b) {
        brani.remove(b);
    }

    public void spostaBrano(int da, int a) {
        if (da < 0 || da >= brani.size() || a < 0 || a >= brani.size()) {
            throw new IndexOutOfBoundsException("Posizione del brano non valida");
        }

        Brano brano = brani.remove(da);
        brani.add(a, brano);
    }
    @Override
    public List<Brano> getBrani() {
        return new ArrayList<>(brani);
    }
    @Override
    public int getDurataTotale() {
        int totale = 0;
        for (Brano brano : brani) {
            totale += brano.getDurataSecondi();
        }
        return totale;
    }
}