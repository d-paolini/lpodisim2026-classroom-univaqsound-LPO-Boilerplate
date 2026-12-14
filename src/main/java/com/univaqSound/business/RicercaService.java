package com.univaqSound.business;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.univaqSound.domain.Album;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Ricercabile;

public interface RicercaService {

    List<Artista> cercaArtisti(String testo) throws BusinessException;

    List<Album> cercaAlbum(String testo) throws BusinessException;

    List<Brano> cercaBrani(String testo, Predicate<Brano> filtro) throws BusinessException;

    List<Brano> ordinaBrani(List<Brano> brani, Comparator<Brano> criterio) throws BusinessException;

    List<Ricercabile> cercaTutto(String testo) throws BusinessException;
}