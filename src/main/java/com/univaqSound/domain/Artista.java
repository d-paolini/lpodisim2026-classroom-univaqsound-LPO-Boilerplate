package com.univaqSound.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Artista implements Ricercabile {
        // Identificativo univoco assegnato dal servizio.
    // Il valore 0 indica che l'ID deve ancora essere assegnato.
    private int id = 0;
    private String nomeArte;
    private String biografia;
    private GenereMusicale genere;
    private final List<Album> album; // piu corretto per la composizione  dichiarando la variabile final andiamo a proteggerla dalle modifiche del riferimento mentre ovviamente il contenuto puo essere omdificato 

    protected Artista() {
        this.album = new ArrayList<>();
    }

    protected Artista(String nomeArte, String biografia, GenereMusicale genere) {
        this.album = new ArrayList<>();
        setNomeArte(nomeArte);
        setBiografia(biografia);
        setGenere(genere);
    }

    public void aggiungiAlbum(Album a) {
        if (a == null) {
            throw new IllegalArgumentException("L'album non può essere null.");
        }
        if (!this.album.contains(a)) {
            this.album.add(a);
        }
        if (a.getArtista() != this) {
            a.setArtista(this);
        }
    }

    public void rimuoviAlbum(Album a) {
        if (a != null && this.album.remove(a) && a.getArtista() == this) {
            a.setArtista(null);
        }
    }

    public List<Album> getAlbum() {
        return Collections.unmodifiableList(album);
    }

    @Override
    public boolean corrisponde(String testo) {
        if (testo == null || testo.isBlank()) {
            return true;
        }
        String query = testo.trim().toLowerCase();
        return nomeArte != null && nomeArte.toLowerCase().contains(query);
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



    public String getNomeArte() {
        return nomeArte;
    }

    public void setNomeArte(String nomeArte) {
        if (nomeArte == null || nomeArte.isBlank()) {
            throw new IllegalArgumentException("Il nome d'arte non può essere vuoto.");
        }
        this.nomeArte = nomeArte.trim();
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = (biografia == null) ? "" : biografia.trim();
    }

    public GenereMusicale getGenere() {
        return genere;
    }

    public void setGenere(GenereMusicale genere) {
        if (genere == null) {
            throw new IllegalArgumentException("Il genere musicale è obbligatorio.");
        }
        this.genere = genere;
    }

    @Override
    public String toString() {
        return nomeArte;
    }
    // aggiungo un override del metodo equals perché
    // mi serve nella classe RAMLibreriaServiceImpl
    // nel metodo di aggiunta di un artista devo poterlo confrontare 
    // il metodo contains() vedrebbe solamente se sono esattamente lo stesso oggetto 
    @Override
public boolean equals(Object obj) {
    if (this == obj) {
        return true;
    }

    if (!(obj instanceof Artista)) {
        return false;
    }

    Artista altro = (Artista) obj;

    return Objects.equals(nomeArte, altro.nomeArte)
        && Objects.equals(biografia, altro.biografia)
        && Objects.equals(genere, altro.genere)
        && Objects.equals(album, altro.album);
}
}