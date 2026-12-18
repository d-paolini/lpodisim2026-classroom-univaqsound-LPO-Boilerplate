package com.univaqSound.business.impl.ram;

import java.util.List;
import java.util.Optional;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.PlayerService;
import com.univaqSound.business.PlaylistVuotaException;

import com.univaqSound.domain.Brano;
import com.univaqSound.domain.CodaRiproduzione;
import com.univaqSound.domain.ModalitaRepeat;
import com.univaqSound.domain.Riproducibile;
import com.univaqSound.domain.StatoPlayer;

public class RAMPlayerServiceImpl implements PlayerService {

    private CodaRiproduzione coda = new CodaRiproduzione();
    private StatoPlayer stato = StatoPlayer.FERMO;
    private int posizioneSecondi = 0;


    @Override
    public void avvia(Riproducibile r) throws BusinessException {

        if (r == null) {
            throw new BusinessException("Riproducibile non valido");
        }

        if (r.getBrani().isEmpty()) {
            throw new PlaylistVuotaException("La playlist è vuota");
        }

        coda.carica(r);
        posizioneSecondi = 0;
        stato = StatoPlayer.IN_RIPRODUZIONE;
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

        stato = StatoPlayer.FERMO;
        posizioneSecondi = 0;
    }


    @Override
    public void avanti() throws BusinessException {

        if (coda.getBranoCorrente() == null) {
            throw new BusinessException("Nessun brano disponibile");
        }

        Brano prossimo = coda.successivo();

        posizioneSecondi = 0;

        if (prossimo == null) {
            stato = StatoPlayer.FERMO;
        } else {
            stato = StatoPlayer.IN_RIPRODUZIONE;
        }
    }


    @Override
    public void indietro() throws BusinessException {

        if (coda.getBranoCorrente() == null) {
            throw new BusinessException("Nessun brano disponibile");
        }

        Brano precedente = coda.precedente();

        posizioneSecondi = 0;

        if (precedente != null) {
            stato = StatoPlayer.IN_RIPRODUZIONE;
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

        while (secondi > 0 &&
               stato == StatoPlayer.IN_RIPRODUZIONE) {

            Brano corrente = coda.getBranoCorrente();

            if (corrente == null) {
                throw new BusinessException("Nessun brano disponibile");
            }

            int durata = corrente.getDurataSecondi();

            posizioneSecondi++;
            secondi--;

            if (posizioneSecondi >= durata) {

                Brano prossimo = coda.fineBrano();

                posizioneSecondi = 0;

                if (prossimo == null) {
                    stato = StatoPlayer.FERMO;
                }
            }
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