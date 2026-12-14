package com.univaqSound.business;

import java.util.List;
import java.util.Optional;

import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Playlist;

public interface PlaylistService {

    Playlist creaPlaylist(String nome, String descrizione) throws BusinessException;

    void aggiornaPlaylist(Playlist playlist, String nuovoNome, String nuovaDescrizione) throws BusinessException;

    void eliminaPlaylist(Playlist p) throws BusinessException;

    List<Playlist> trovaTutte() throws BusinessException;

    Optional<Playlist> trovaPlaylistPerNome(String nome) throws BusinessException;

    void aggiungiBrano(Playlist p, Brano b) throws BusinessException;

    void rimuoviBrano(Playlist p, Brano b) throws BusinessException;

    void spostaBrano(Playlist p, int da, int a) throws BusinessException;
}