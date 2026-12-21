package com.univaqSound.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Utente {

    private String nome;
    private String cognome;
    private String email;
    private LocalDate dataNascita;
    private final Set<GenereMusicale> preferenze;
    private final List<Playlist> playlist;
    private final CronologiaAscolti cronologia;

    public Utente(String nome, String cognome,
                  String email, LocalDate dataNascita) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Il nome non può essere vuoto.");
        }
        if (cognome == null || cognome.isBlank()) {
            throw new IllegalArgumentException("Il cognome non può essere vuoto.");
        }
        // controllo semplice: qualcosa@qualcosa.qualcosa, senza spazi
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("L'email non ha un formato valido.");
        }
        if (dataNascita == null || dataNascita.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La data di nascita non è valida.");

        }


        this.nome = nome.trim();
        this.cognome = cognome.trim();
        this.email = email.trim();
        this.dataNascita = dataNascita;

        this.preferenze = new HashSet<>();
        this.playlist = new ArrayList<>();
        this.cronologia = new CronologiaAscolti();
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
    public CronologiaAscolti getCronologia() {
    return cronologia;
    }
}