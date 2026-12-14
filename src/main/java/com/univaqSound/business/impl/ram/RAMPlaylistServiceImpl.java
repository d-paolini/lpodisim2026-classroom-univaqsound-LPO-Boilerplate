package com.univaqSound.business.impl.ram;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.univaqSound.business.BranoNonTrovatoException;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.DuplicatoException;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Playlist;

public class RAMPlaylistServiceImpl implements PlaylistService {

    private final List<Playlist> playlists = new ArrayList<>();

    @Override
    public Playlist creaPlaylist(String nome, String descrizione) throws BusinessException {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("Il nome della playlist non può essere vuoto.");
        }

        String nomePulito = nome.trim();

        if (trovaPlaylistPerNome(nomePulito).isPresent()) {
            throw new DuplicatoException("Esiste già una playlist con il nome: " + nomePulito);
        }

        String descrizionePulita = (descrizione == null) ? "" : descrizione.trim();
        Playlist nuovaPlaylist = new Playlist(nomePulito, descrizionePulita, LocalDate.now());
        playlists.add(nuovaPlaylist);
        return nuovaPlaylist;
    }

    @Override
    public void eliminaPlaylist(Playlist playlist) throws BusinessException {
        if (playlist == null) {
            throw new BusinessException("La playlist da eliminare non può essere null.");
        }
        if (!playlists.remove(playlist)) {
            throw new BusinessException("Playlist non trovata.");
        }
    }

    @Override
    public List<Playlist> trovaTuttePlaylist() throws BusinessException {
        return new ArrayList<>(playlists);
    }

    @Override
    public Optional<Playlist> trovaPlaylistPerNome(String nome) throws BusinessException {
        if (nome == null || nome.isBlank()) {
            return Optional.empty();
        }
        String ricerca = nome.trim();
        return playlists.stream()
                .filter(p -> p.getNome() != null && p.getNome().equalsIgnoreCase(ricerca))
                .findFirst();
    }

    @Override
    public void aggiungiBranoAPlaylist(Playlist playlist, Brano brano) throws BusinessException {
        if (playlist == null) {
            throw new BusinessException("La playlist non può essere null.");
        }
        try {
            playlist.aggiungiBrano(brano);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public void rimuoviBranoDaPlaylist(Playlist playlist, Brano brano) throws BusinessException {
        if (playlist == null || brano == null) {
            throw new BusinessException("Playlist e brano non possono essere null.");
        }
        if (!playlist.getBrani().contains(brano)) {
            throw new BranoNonTrovatoException("Il brano non è presente nella playlist.");
        }
        playlist.rimuoviBrano(brano);
    }

    @Override
    public void spostaBranoInPlaylist(Playlist playlist, int da, int a) throws BusinessException {
        if (playlist == null) {
            throw new BusinessException("La playlist non può essere null.");
        }
        try {
            playlist.spostaBrano(da, a);
        } catch (IndexOutOfBoundsException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}