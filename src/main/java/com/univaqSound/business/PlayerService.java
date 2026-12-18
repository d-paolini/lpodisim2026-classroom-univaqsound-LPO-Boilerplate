package com.univaqSound.business;

import java.util.Optional;
import java.util.List;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.ModalitaRepeat;
import com.univaqSound.domain.Riproducibile;
import com.univaqSound.domain.StatoPlayer;


public interface PlayerService {

    
    void avvia(Riproducibile r) throws BusinessException;

    void play() throws BusinessException;

    void pausa() throws BusinessException;

    void stop() throws BusinessException;

    // Navigazione tra i brani
    void avanti() throws BusinessException;

    void indietro() throws BusinessException;


    void avanzaTempo(int secondi) throws BusinessException;

    // Gestione delle modalità di riproduzione
    void impostaShuffle(boolean attivo) throws BusinessException;

    void impostaRepeat(ModalitaRepeat m) throws BusinessException;

    // Recupero delle informazioni sul player
    StatoPlayer getStato();

    Optional<Brano> getBranoCorrente();

    int getPosizioneSecondi();

    boolean isShuffle();

    ModalitaRepeat getModalitaRepeat();
    
    List<Brano> getBraniInCoda();
}