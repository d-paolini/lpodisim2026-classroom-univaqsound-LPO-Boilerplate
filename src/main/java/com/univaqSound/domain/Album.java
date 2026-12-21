package com.univaqSound.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Album implements Ricercabile {
    // Identificativo univoco assegnato dal servizio.
// Il valore 0 indica che l'ID deve ancora essere assegnato.
    private int id = 0;
    private String titolo;
    private int annoPubblicazione;
    private GenereMusicale genere;
    private String copertina;
    private Artista artista;
    private final  List<Brano> brani; //final per correttezza ( studiando la teoria mi sono accorto che per le composizioni sarebbe meglio utilizzare l attributo final il conteniuto puo cambiare ma il riferimento no , ed è proprio cio che vogliamo noi)

    public Album() {
        this.brani = new ArrayList<>();
    }

    public Album(String titolo, int annoPubblicazione, GenereMusicale genere, String copertina) {
        this(titolo, annoPubblicazione, genere, copertina, null);
    }

    public Album(String titolo, int annoPubblicazione, GenereMusicale genere, String copertina, Artista artista) {
        this.brani = new ArrayList<>();
        setTitolo(titolo);
        setAnnoPubblicazione(annoPubblicazione);
        setGenere(genere);
        setCopertina(copertina);
        if (artista != null) {
            setArtista(artista);
        }
    }

    public void aggiungiBrano(Brano b) {
        if (b == null) {
            throw new IllegalArgumentException("Il brano non può essere null.");
        }
        if (!this.brani.contains(b)) {
            this.brani.add(b);
        }
        if (b.getAlbum() != this) {
            b.setAlbum(this);
        }
    }

    public void rimuoviBrano(Brano b) {
        if (b != null && this.brani.remove(b) && b.getAlbum() == this) {
            b.setAlbum(null);
        }
    }
 @Override
    public boolean corrisponde(String testo) {
        if (testo == null || testo.isBlank()) {
            return true;
        }
        String query = testo.trim().toLowerCase();
        return titolo != null && titolo.toLowerCase().contains(query);
    }
    public int getId() {
        return id;
    }

    // L'identificativo deve essere positivo e può essere
    // assegnato una sola volta.
    public void setId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "L'identificativo deve essere positivo.");
        }

        if (this.id != 0) {
            throw new IllegalStateException(
                "L'identificativo è già stato assegnato.");
        }

        this.id = id;
    }




    public int getDurataTotale() {
        return brani.stream()
                .mapToInt(Brano::getDurataSecondi)
                .sum();
    }

   
    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        if (titolo == null || titolo.isBlank()) {
            throw new IllegalArgumentException("Il titolo dell'album non può essere vuoto.");
        }
        this.titolo = titolo.trim();
    }

    public int getAnnoPubblicazione() {
        return annoPubblicazione;
    }

    public void setAnnoPubblicazione(int annoPubblicazione) {
        int annoCorrente = LocalDate.now().getYear();
        if (annoPubblicazione < 1900 || annoPubblicazione > annoCorrente) {
            throw new IllegalArgumentException("Anno di pubblicazione non valido: " + annoPubblicazione);
        }
        this.annoPubblicazione = annoPubblicazione;
    }

    public GenereMusicale getGenere() {
        return genere;
    }

    public void setGenere(GenereMusicale genere) {
        if (genere == null) {
            throw new IllegalArgumentException("Il genere musicale dell'album è obbligatorio.");
        }
        this.genere = genere;
    }

    public String getCopertina() {
        return copertina;
    }

    public void setCopertina(String copertina) {
        this.copertina = (copertina == null) ? "" : copertina.trim();
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
        if (this.artista == artista) {
            return;
        }
        Artista precedente = this.artista;
        this.artista = artista;
        if (precedente != null) {
            precedente.rimuoviAlbum(this);
        }
        if (artista != null && !artista.getAlbum().contains(this)) {
            artista.aggiungiAlbum(this);
        }
    }

    public List<Brano> getBrani() {
        return Collections.unmodifiableList(brani);
    }

    @Override
    public String toString() {
        return titolo;
    }
}