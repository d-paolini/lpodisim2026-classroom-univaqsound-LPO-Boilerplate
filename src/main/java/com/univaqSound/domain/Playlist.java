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
        // passo dai setter cosi' il nome viene controllato anche qui
        setNome(nome);
        setDescrizione(descrizione);
        if (dataCreazione == null) {
            throw new IllegalArgumentException("La data di creazione è obbligatoria.");
        }
        this.dataCreazione = dataCreazione;
    }

    // secondo costruttore che serve a non dover passare ogni volta la data di creazione. Quando l'utente crea una playlist dal form
    public Playlist(String nome, String descrizione) {
        this(nome, descrizione, LocalDate.now());
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Il nome della playlist non può essere vuoto.");
        }
        this.nome = nome.trim();
    }

    public String getDescrizione() {
        return descrizione;
    }

    // la descrizione si puo' lasciare vuota
    public void setDescrizione(String descrizione) {
        this.descrizione = (descrizione == null) ? "" : descrizione.trim();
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

    // serve per far vedere il nome nelle ComboBox
    @Override
    public String toString() {
        return nome;
    }
}