package com.univaqSound.business;

import java.util.List;

import com.univaqSound.domain.Album;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Ricercabile;

public interface RicercaService {

    List<Ricercabile> cercaTutto(String testo) throws BusinessException;

    List<Brano> cercaBrani(Filtri filtri) throws BusinessException;

    List<Album> cercaAlbum(Filtri filtri) throws BusinessException;

    List<Artista> cercaArtisti(Filtri filtri) throws BusinessException;
}