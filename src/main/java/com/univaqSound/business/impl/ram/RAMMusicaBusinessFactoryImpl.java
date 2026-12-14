
package com.univaqSound.business.impl.ram;

import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.business.RicercaService;

public class RAMMusicaBusinessFactoryImpl extends MusicaBusinessFactory {

    private final LibreriaService libreriaService;
    private final PlaylistService playlistService;
    private final RicercaService ricercaService;

    public RAMMusicaBusinessFactoryImpl() {
        this.libreriaService = new RAMLibreriaServiceImpl();
        this.playlistService = new RAMPlaylistServiceImpl();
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
