package com.univaqSound.business.impl.ram;

import java.util.List;
import java.util.Optional;

import com.univaqSound.business.BranoNonTrovatoException;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.DuplicatoException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Playlist;
import com.univaqSound.domain.Utente;

public class RAMPlaylistServiceImpl implements PlaylistService {

    private final Utente utente;
    private final LibreriaService libreriaService;

    public RAMPlaylistServiceImpl(Utente utente, LibreriaService libreriaService) {
        if (utente == null) {
            throw new IllegalArgumentException("L'utente non può essere null.");
        }
        if (libreriaService == null) {
            throw new IllegalArgumentException("LibreriaService non può essere null.");
        }
        this.utente = utente;
        this.libreriaService = libreriaService;
    }

    @Override
    public Playlist creaPlaylist(String nome, String descrizione) throws BusinessException {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("Il nome della playlist non può essere vuoto.");
        }

        String nomePulito = nome.trim();
        if (esistePlaylistConNome(nomePulito, null)) {
            throw new DuplicatoException("Esiste già una playlist con il nome: " + nomePulito);
        }

        String descrizionePulita = (descrizione == null) ? "" : descrizione.trim();
        try {
            Playlist nuovaPlaylist = new Playlist(nomePulito, descrizionePulita);
            utente.aggiungiPlaylist(nuovaPlaylist);
            return nuovaPlaylist;
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public void aggiornaPlaylist(Playlist playlist, String nuovoNome, String nuovaDescrizione) throws BusinessException {
        verificaPlaylistUtente(playlist);

        if (nuovoNome == null || nuovoNome.isBlank()) {
            throw new BusinessException("Il nome della playlist non può essere vuoto.");
        }

        String nomePulito = nuovoNome.trim();
        if (esistePlaylistConNome(nomePulito, playlist)) {
            throw new DuplicatoException("Esiste già un'altra playlist con il nome: " + nomePulito);
        }

        String descrizionePulita = (nuovaDescrizione == null) ? "" : nuovaDescrizione.trim();
        try {
            playlist.setNome(nomePulito);
            playlist.setDescrizione(descrizionePulita);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public void eliminaPlaylist(Playlist p) throws BusinessException {
        verificaPlaylistUtente(p);
        utente.rimuoviPlaylist(p);
    }

    @Override
    public List<Playlist> trovaTutte() throws BusinessException {
        return utente.getPlaylist();
    }

    @Override
    public Optional<Playlist> trovaPlaylistPerNome(String nome) throws BusinessException {
        if (nome == null || nome.isBlank()) {
            return Optional.empty();
        }
        String ricerca = nome.trim();
        return utente.getPlaylist().stream()
                .filter(p -> p.getNome() != null && p.getNome().trim().equalsIgnoreCase(ricerca))
                .findFirst();
    }

    @Override
    public void aggiungiBrano(Playlist p, Brano b) throws BusinessException {
        verificaPlaylistUtente(p);

        if (b == null) {
            throw new BusinessException("Il brano non può essere null.");
        }

        boolean presenteNelCatalogo = libreriaService.trovaTuttiBrani().stream()
                .anyMatch(branoCatalogo -> branoCatalogo == b);
        if (!presenteNelCatalogo) {
            throw new BranoNonTrovatoException("Il brano non è presente nel catalogo.");
        }

        boolean giaInPlaylist = p.getBrani().stream()
                .anyMatch(branoPlaylist -> branoPlaylist == b);
        if (giaInPlaylist) {
            throw new DuplicatoException("Il brano è già presente nella playlist.");
        }

        try {
            p.aggiungiBrano(b);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    public void rimuoviBrano(Playlist p, Brano b) throws BusinessException {
        verificaPlaylistUtente(p);

        if (b == null) {
            throw new BusinessException("Il brano da rimuovere non può essere null.");
        }

        boolean presenteInPlaylist = p.getBrani().stream()
                .anyMatch(branoPlaylist -> branoPlaylist == b);
        if (!presenteInPlaylist) {
            throw new BusinessException("Il brano non è presente nella playlist.");
        }

        p.rimuoviBrano(b);
    }

    @Override
    public void spostaBrano(Playlist p, int da, int a) throws BusinessException {
        verificaPlaylistUtente(p);

        int dimensione = p.getBrani().size();
        if (da < 0 || da >= dimensione || a < 0 || a >= dimensione) {
            throw new BusinessException("Indici di spostamento non validi.");
        }

        try {
            p.spostaBrano(da, a);
        } catch (IndexOutOfBoundsException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    private void verificaPlaylistUtente(Playlist playlist) throws BusinessException {
        if (playlist == null) {
            throw new BusinessException("La playlist non può essere null.");
        }
        boolean appartieneAllUtente = utente.getPlaylist().stream()
                .anyMatch(p -> p == playlist);
        if (!appartieneAllUtente) {
            throw new BusinessException("La playlist non appartiene all'utente corrente.");
        }
    }

    private boolean esistePlaylistConNome(String nomePulito, Playlist daEscludere) {
        return utente.getPlaylist().stream()
                .anyMatch(p -> p != daEscludere
                        && p.getNome() != null
                        && p.getNome().trim().equalsIgnoreCase(nomePulito));
    }
}