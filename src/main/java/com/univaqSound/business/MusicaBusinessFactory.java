
package com.univaqSound.business;

import com.univaqSound.business.impl.file.FileMusicaBusinessFactoryImpl;

public abstract class MusicaBusinessFactory {

private static MusicaBusinessFactory instance;
//synchronized fa entrare un thread alla volta nel metodo, così due chiamate contemporanee non possono creare due factory.
public static synchronized MusicaBusinessFactory getInstance() {
    // Alla prima richiesta crea la factory. Le successive usano la stessa istanza.
    if (instance == null) {
        instance = new FileMusicaBusinessFactoryImpl();
    }
    return instance;
}

    public abstract LibreriaService getLibreriaService();
    
    public abstract PlaylistService getPlaylistService();

    public abstract RicercaService getRicercaService();
    
    public abstract PlayerService getPlayerService();

    public abstract StatisticheService getStatisticheService();
}
