package com.univaqSound.business.impl.ram;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.univaqSound.business.AppLogger;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.PlayerService;
import com.univaqSound.business.PlaylistVuotaException;
import com.univaqSound.business.StatisticheService;

import com.univaqSound.domain.Brano;
import com.univaqSound.domain.CodaRiproduzione;
import com.univaqSound.domain.ModalitaRepeat;
import com.univaqSound.domain.Riproducibile;
import com.univaqSound.domain.StatoPlayer;

public class RAMPlayerServiceImpl implements PlayerService {

    private CodaRiproduzione coda = new CodaRiproduzione();
    private StatoPlayer stato = StatoPlayer.FERMO;
    private int posizioneSecondi = 0;

    // per la cronologia degli ascolti aggiunto nello sprint 4
    private StatisticheService statisticheService;
    private int secondiAscoltati = 0;          // secondi davvero ascoltati del brano corrente (la pausa non conta)
    private LocalDateTime inizioSessione;      // quando è iniziato l'ascolto del brano corrente

    public RAMPlayerServiceImpl(StatisticheService statisticheService) {
        this.statisticheService = statisticheService;
    }

    // Chiamato ogni volta che si lascia il brano corrente (fine, avanti, indietro, stop, nuova coda).
    // Registra l'ascolto se è durato almeno un secondo.
    // Non lancia subito l'errore di salvataggio: lo restituisce, così chi lo chiama
    // prima finisce di cambiare brano/stato e poi lo lancia (il player resta coerente).
    private BusinessException chiudiAscolto() {
        Brano corrente = coda.getBranoCorrente();
        int secondi = secondiAscoltati;
        LocalDateTime inizio = inizioSessione;

        secondiAscoltati = 0;
        inizioSessione = null;

        if (corrente == null || secondi <= 0 || statisticheService == null) {
            return null;
        }
        try {
            statisticheService.registraAscolto(corrente, inizio, secondi);
            return null;
        } catch (BusinessException e) {
            AppLogger.getInstance().errore("Ascolto non registrato", e);
            return e;
        }
    }

    @Override
    public void avvia(Riproducibile r) throws BusinessException {

        if (r == null) {
            throw new BusinessException("Riproducibile non valido");
        }

        if (r.getBrani().isEmpty()) {
            throw new PlaylistVuotaException("La playlist è vuota");
        }

        BusinessException errore = chiudiAscolto(); // si stava ascoltando qualcos'altro

        coda.carica(r);
        posizioneSecondi = 0;
        stato = StatoPlayer.IN_RIPRODUZIONE;
        AppLogger.getInstance().info("Avviata riproduzione: " + coda.getBranoCorrente());

        if (errore != null) {
            throw errore;
        }
    }


    @Override
    public void play() throws BusinessException {

        if (coda.getBranoCorrente() == null) {
            throw new BusinessException("Nessun brano disponibile");
        }

        stato = StatoPlayer.IN_RIPRODUZIONE;
    }


    @Override
    public void pausa() throws BusinessException {

        if (stato != StatoPlayer.IN_RIPRODUZIONE) {
            throw new BusinessException("Nessun brano in riproduzione");
        }

        stato = StatoPlayer.IN_PAUSA;
    }


    @Override
    public void stop() throws BusinessException {

        BusinessException errore = chiudiAscolto();
        stato = StatoPlayer.FERMO;
        posizioneSecondi = 0;

        if (errore != null) {
            throw errore;
        }
    }


    @Override
    public void avanti() throws BusinessException {

        if (coda.getBranoCorrente() == null) {
            throw new BusinessException("Nessun brano disponibile");
        }

        BusinessException errore = chiudiAscolto();

        Brano prossimo = coda.successivo();

        posizioneSecondi = 0;

        if (prossimo == null) {
            stato = StatoPlayer.FERMO;
        } else {
            stato = StatoPlayer.IN_RIPRODUZIONE;
        }

        if (errore != null) {
            throw errore;
        }
    }


    @Override
    public void indietro() throws BusinessException {

        if (coda.getBranoCorrente() == null) {
            throw new BusinessException("Nessun brano disponibile");
        }

        BusinessException errore = chiudiAscolto();

        Brano precedente = coda.precedente();

        posizioneSecondi = 0;

        if (precedente != null) {
            stato = StatoPlayer.IN_RIPRODUZIONE;
        }

        if (errore != null) {
            throw errore;
        }
    }


    @Override
    public void avanzaTempo(int secondi) throws BusinessException {

        if (secondi <= 0) {
            throw new BusinessException("Numero di secondi non valido");
        }

        if (stato != StatoPlayer.IN_RIPRODUZIONE) {
            return;
        }

        BusinessException errore = null;

        while (secondi > 0 &&
               stato == StatoPlayer.IN_RIPRODUZIONE) {

            Brano corrente = coda.getBranoCorrente();

            if (corrente == null) {
                throw new BusinessException("Nessun brano disponibile");
            }

            int durata = corrente.getDurataSecondi();

            posizioneSecondi++;
            secondi--;

            secondiAscoltati++;
            if (secondiAscoltati == 1) {
                inizioSessione = LocalDateTime.now();
            }

            if (posizioneSecondi >= durata) {

                BusinessException erroreAscolto = chiudiAscolto(); // fine naturale del brano
                if (erroreAscolto != null) {
                    errore = erroreAscolto;
                }

                Brano prossimo = coda.fineBrano();

                posizioneSecondi = 0;

                if (prossimo == null) {
                    stato = StatoPlayer.FERMO;
                }
            }
        }

        if (errore != null) {
            throw errore;
        }
    }


    @Override
    public void impostaShuffle(boolean attivo) throws BusinessException {

        coda.impostaShuffle(attivo);
    }


    @Override
    public void impostaRepeat(ModalitaRepeat m) throws BusinessException {

        try {
            coda.impostaRepeat(m);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }


    @Override
    public StatoPlayer getStato() {

        return stato;
    }


    @Override
    public Optional<Brano> getBranoCorrente() {

        return Optional.ofNullable(coda.getBranoCorrente());
    }


    @Override
    public int getPosizioneSecondi() {

        return posizioneSecondi;
    }


    @Override
    public boolean isShuffle() {

        return coda.isShuffle();
    }


    @Override
    public ModalitaRepeat getModalitaRepeat() {

        return coda.getModalitaRepeat();
    }


    @Override
    public List<Brano> getBraniInCoda() {

        return coda.getBrani();
    }
}