package com.univaqSound.domain;

import java.time.LocalDate;
import java.util.*;

public class Utente {

    private String nome;
    private String cognome;
    private String email;
    private LocalDate dataNascita;
    private final Set<GenereMusicale> preferenze;
    private final List<Playlist> playlist;

    public Utente(String nome, String cognome,
                  String email, LocalDate dataNascita) {

        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.dataNascita = dataNascita;

        this.preferenze = new HashSet<>();
        this.playlist = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public Set<GenereMusicale> getPreferenze() {
        return new HashSet<>(preferenze);
    }

    public void aggiungiPreferenza(GenereMusicale genere) {
        if (genere == null) {
            throw new IllegalArgumentException(
                "Il genere non può essere null.");
        }

        preferenze.add(genere);
    }

    public void rimuoviPreferenza(GenereMusicale genere) {
        preferenze.remove(genere);
    }

    public List<Playlist> getPlaylist() {
        return new ArrayList<>(playlist);
    }

    public void aggiungiPlaylist(Playlist p) {
        if (p == null) {
            throw new IllegalArgumentException(
                "La playlist non può essere null.");
        }

        if (!playlist.contains(p)) {
            playlist.add(p);
        }
    }

    public void rimuoviPlaylist(Playlist p) {
        playlist.remove(p);
    }
}