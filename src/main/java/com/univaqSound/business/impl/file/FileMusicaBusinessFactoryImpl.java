package com.univaqSound.business.impl.file;

import java.io.File;
import java.time.LocalDate;

import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.PlayerService;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.business.RicercaService;
import com.univaqSound.business.StatisticheService;
import com.univaqSound.business.impl.ram.RAMPlayerServiceImpl;
import com.univaqSound.business.impl.ram.RAMPlaylistServiceImpl;
import com.univaqSound.business.impl.ram.RAMRicercaServiceImpl;
import com.univaqSound.business.impl.ram.RAMStatisticheServiceImpl;
import com.univaqSound.domain.Utente;

// Factory con i dati su file (come FileMyUnivaqBusinessFactoryImpl del prof).
public class FileMusicaBusinessFactoryImpl extends MusicaBusinessFactory {

    private static final String REPOSITORY_BASE = "src" + File.separator + "main" + File.separator + "resources"
            + File.separator + "dati";
    private static final String ARTISTI_FILE_NAME = REPOSITORY_BASE + File.separator + "artisti.txt";
    private static final String ALBUM_FILE_NAME = REPOSITORY_BASE + File.separator + "album.txt";
    private static final String BRANI_FILE_NAME = REPOSITORY_BASE + File.separator + "brani.txt";
    private static final String COMPONENTI_FILE_NAME = REPOSITORY_BASE + File.separator + "componenti.txt";
    // per FilePlaylistServiceImpl e FileStatisticheServiceImpl (Samuele)
    public static final String PLAYLIST_FILE_NAME = REPOSITORY_BASE + File.separator + "playlist.txt";
    public static final String CRONOLOGIA_FILE_NAME = REPOSITORY_BASE + File.separator + "cronologia.txt";

    private final Utente utente;
    private final LibreriaService libreriaService;
    private final PlaylistService playlistService;
    private final RicercaService ricercaService;
    private final StatisticheService statisticheService;
    private final PlayerService playerService;

    public FileMusicaBusinessFactoryImpl() {
        // un solo utente, condiviso da tutti i servizi
        utente = new Utente("Mario", "Rossi", "mario@example.org", LocalDate.of(2000, 1, 1));

        // prima la libreria: gli altri servizi la usano per ritrovare i brani
        libreriaService = new FileLibreriaServiceImpl(utente, ARTISTI_FILE_NAME, ALBUM_FILE_NAME,
                BRANI_FILE_NAME, COMPONENTI_FILE_NAME);

        // DA SOSTITUIRE con new FilePlaylistServiceImpl(...) quando c'è (Samuele)
        playlistService = new RAMPlaylistServiceImpl(utente, libreriaService);

        // la ricerca non salva dati: si usa la versione RAM
        ricercaService = new RAMRicercaServiceImpl(libreriaService);

        // DA SOSTITUIRE con new FileStatisticheServiceImpl(...) quando c'è (Samuele)
        statisticheService = new RAMStatisticheServiceImpl(utente, libreriaService);

        // il player non salva dati: versione RAM, riceve le statistiche per registrare gli ascolti
        playerService = new RAMPlayerServiceImpl(statisticheService);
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

    @Override
    public PlayerService getPlayerService() {
        return playerService;
    }

    @Override
    public StatisticheService getStatisticheService() {
        return statisticheService;
    }
}
