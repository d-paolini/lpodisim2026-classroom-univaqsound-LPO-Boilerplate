package com.univaqSound.domain;

import java.util.List;

public interface Riproducibile {

    List<Brano> getBrani();

    int getDurataTotale();
}