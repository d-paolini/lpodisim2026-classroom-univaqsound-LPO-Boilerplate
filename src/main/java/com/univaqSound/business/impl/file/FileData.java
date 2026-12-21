package com.univaqSound.business.impl.file;

import java.util.List;

// Contenuto di un file letto: il contatore (prima riga) e le altre righe già divise in colonne.
// Presa dal progetto di esempio del prof.
public class FileData {

    private long contatore;
    private List<String[]> righe;

    public long getContatore() {
        return contatore;
    }

    public void setContatore(long contatore) {
        this.contatore = contatore;
    }

    public List<String[]> getRighe() {
        return righe;
    }

    public void setRighe(List<String[]> righe) {
        this.righe = righe;
    }
}
