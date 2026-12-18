
package com.univaqSound.business;

import com.univaqSound.business.impl.ram.RAMMusicaBusinessFactoryImpl;

public abstract class MusicaBusinessFactory {

    private static MusicaBusinessFactory instance =
            new RAMMusicaBusinessFactoryImpl();

    public static MusicaBusinessFactory getInstance() {
        return instance;
    }

    public abstract LibreriaService getLibreriaService();
    
    public abstract PlaylistService getPlaylistService();

    public abstract RicercaService getRicercaService();
    
    public abstract PlayerService getPlayerService();
}
