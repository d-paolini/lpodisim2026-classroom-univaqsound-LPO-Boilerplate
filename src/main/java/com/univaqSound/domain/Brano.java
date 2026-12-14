package com.univaqSound.domain;
import java.util.*;
public class Brano implements Ricercabile, Riproducibile {

    private String titolo;
    private int durataSecondi;
    private String testo;
    private GenereMusicale genere;
    private Album album;

    public Brano() {
    }

    public Brano(String titolo, int durataSecondi, GenereMusicale genere, Album album) {
        this(titolo, durataSecondi, null, genere, album);
    }

    public Brano(String titolo, int durataSecondi, String testo, GenereMusicale genere) {
        this(titolo, durataSecondi, testo, genere, null);
    }

    public Brano(String titolo, int durataSecondi, String testo, GenereMusicale genere, Album album) {
        setTitolo(titolo);
        setDurataSecondi(durataSecondi);
        setTesto(testo);
        setGenere(genere);
        if (album != null) {
            setAlbum(album);
        }
    }

     @Override
    public boolean corrisponde(String testoRicerca) {
        if (testoRicerca == null || testoRicerca.isBlank()) {
            return true;
        }
         if (titolo == null) {
        return false;
        }
        String ricerca = testoRicerca.trim().toLowerCase();
            return titolo.toLowerCase().contains(ricerca);
    }
     @Override
        public List<Brano> getBrani() {
            List<Brano> brani = new ArrayList<>();
            brani.add(this);
            return brani;
        }

    @Override
        public int getDurataTotale() {
            return getDurataSecondi();
        }
            public String getTitolo() {
                return titolo;
            }

    public void setTitolo(String titolo) {
        if (titolo == null || titolo.isBlank()) {
            throw new IllegalArgumentException("Il titolo del brano non può essere vuoto.");
        }
        this.titolo = titolo.trim();
    }

    public int getDurataSecondi() {
        return durataSecondi;
    }

    public void setDurataSecondi(int durataSecondi) {
        if (durataSecondi <= 0) {
            throw new IllegalArgumentException("La durata del brano deve essere positiva.");
        }
        this.durataSecondi = durataSecondi;
    }

    public String getTesto() {
        return testo;
    }

    public void setTesto(String testo) {
          if (testo == null || testo.isBlank()) {
        this.testo = null;
    } else {
        this.testo = testo.trim();
    }
    }

    public GenereMusicale getGenere() {
        return genere;
    }

    public void setGenere(GenereMusicale genere) {
        if (genere == null) {
            throw new IllegalArgumentException("Il genere musicale del brano è obbligatorio.");
        }
        this.genere = genere;
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        if (this.album == album) {
            return;
        }
        Album precedente = this.album;
        this.album = album;
        if (precedente != null) {
            precedente.rimuoviBrano(this);
        }
        if (album != null && !album.getBrani().contains(this)) {
            album.aggiungiBrano(this);
        }
    }

    @Override
    public String toString() {
        return titolo;
    }
}