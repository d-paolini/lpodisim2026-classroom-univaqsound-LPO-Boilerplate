package com.univaqSound.business;

import java.util.List;
import java.util.Optional;

import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Playlist;

public interface PlaylistService {

    Playlist creaPlaylist(String nome, String descrizione) throws BusinessException;

    void eliminaPlaylist(Playlist playlist) throws BusinessException;

    List<Playlist> trovaTuttePlaylist() throws BusinessException;

    Optional<Playlist> trovaPlaylistPerNome(String nome) throws BusinessException;

    void aggiungiBranoAPlaylist(Playlist playlist, Brano brano) throws BusinessException;

    void rimuoviBranoDaPlaylist(Playlist playlist, Brano brano) throws BusinessException;

    void spostaBranoInPlaylist(Playlist playlist, int da, int a) throws BusinessException;
}