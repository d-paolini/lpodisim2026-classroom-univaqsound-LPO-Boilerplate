package com.univaqSound.business.impl.ram;

import java.time.LocalDate;

import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.business.RicercaService;
import com.univaqSound.domain.Utente;
public class RAMMusicaBusinessFactoryImpl extends MusicaBusinessFactory {

    private final Utente utente;
    private final LibreriaService libreriaService;
    private final PlaylistService playlistService;
    private final RicercaService ricercaService;

   public RAMMusicaBusinessFactoryImpl() {

    this.utente = new Utente(
        "Mario",
        "Rossi",
        "mario@example.org",
        LocalDate.of(2000, 1, 1)
    );

    this.libreriaService = new RAMLibreriaServiceImpl(this.utente);

    this.playlistService = new RAMPlaylistServiceImpl(
        this.utente, this.libreriaService
    );

    this.ricercaService = new RAMRicercaServiceImpl(this.libreriaService);
}

    @Override
    public LibreriaService getLibreriaService() {
        return libreriaService;
    }

    @Override
    public PlaylistService getPlaylistService() {
        return playlistService;
    }

    @Override
    public RicercaService getRicercaService() {
        return ricercaService;
    }
}