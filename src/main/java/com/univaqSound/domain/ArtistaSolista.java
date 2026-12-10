package com.univaqSound.domain;

public class ArtistaSolista extends Artista {

    private String nome;
    private String cognome;

    public ArtistaSolista() {
        super();
    }

    public ArtistaSolista(String nomeArte, String biografia, GenereMusicale genere) {
        this(nomeArte, "", "", biografia, genere);
    }

    public ArtistaSolista(String nomeArte, String nome, String cognome, String biografia, GenereMusicale genere) {
        super(nomeArte, biografia, genere);
        this.nome = (nome == null) ? "" : nome.trim();
        this.cognome = (cognome == null) ? "" : cognome.trim();
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }

    @Override
    public boolean corrisponde(String testo) {
        if (super.corrisponde(testo)) {
            return true;
        }
        String query = testo.trim().toLowerCase();
        boolean matchNome = nome != null && nome.toLowerCase().contains(query);
        boolean matchCognome = cognome != null && cognome.toLowerCase().contains(query);
        return matchNome || matchCognome;
    }
}