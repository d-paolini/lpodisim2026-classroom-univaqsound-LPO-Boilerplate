package com.univaqSound.business;

import com.univaqSound.domain.GenereMusicale;

public class Filtri {

    private String testo;
    private GenereMusicale genere;
    private Integer anno;
    private Integer durataMassimaSecondi;

    public Filtri() {
    }

    public Filtri(String testo, GenereMusicale genere, Integer anno, Integer durataMassimaSecondi) {
        this.testo = testo;
        this.genere = genere;
        this.anno = anno;
        this.durataMassimaSecondi = durataMassimaSecondi;
    }

    public String getTesto() {
        return testo;
    }

    public void setTesto(String testo) {
        this.testo = testo;
    }

    public GenereMusicale getGenere() {
        return genere;
    }

    public void setGenere(GenereMusicale genere) {
        this.genere = genere;
    }

    public Integer getAnno() {
        return anno;
    }

    public void setAnno(Integer anno) {
        this.anno = anno;
    }

    public Integer getDurataMassimaSecondi() {
        return durataMassimaSecondi;
    }

    public void setDurataMassimaSecondi(Integer durataMassimaSecondi) {
        this.durataMassimaSecondi = durataMassimaSecondi;
    }
}