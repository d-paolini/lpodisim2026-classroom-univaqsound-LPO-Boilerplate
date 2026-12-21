
package com.univaqSound.business;

import com.univaqSound.business.impl.file.FileMusicaBusinessFactoryImpl;
import com.univaqSound.business.impl.ram.RAMMusicaBusinessFactoryImpl;

public abstract class MusicaBusinessFactory {

    // Come nel progetto del prof: per tornare ai dati in memoria basta cambiare questa riga.
    // private static MusicaBusinessFactory instance = new RAMMusicaBusinessFactoryImpl();

    private static MusicaBusinessFactory instance = new FileMusicaBusinessFactoryImpl();

    public static MusicaBusinessFactory getInstance() {
        return instance;
    }

    public abstract LibreriaService getLibreriaService();
    
    public abstract PlaylistService getPlaylistService();

    public abstract RicercaService getRicercaService();
    
    public abstract PlayerService getPlayerService();

    public abstract StatisticheService getStatisticheService();
}
