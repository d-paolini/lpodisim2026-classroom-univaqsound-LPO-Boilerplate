package com.univaqSound.business;

import java.time.LocalDateTime;
import java.util.List;

import com.univaqSound.domain.Artista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.VoceCronologia;

public interface StatisticheService {

    // La chiama il PlayerService quando si lascia un brano (fine, avanti, indietro, stop...).
    void registraAscolto(Brano b, LocalDateTime istante, int durataEffettivaSecondi) throws BusinessException;

    // Tutti gli ascolti, dal più recente al più vecchio (anche quelli dei brani eliminati).
    List<VoceCronologia> getCronologia();

    // I brani più ascoltati, al massimo "limite".
    List<Brano> topBrani(int limite);

    // Gli artisti più ascoltati, al massimo 10.
    List<Artista> topArtisti();

    long tempoTotaleSecondi();

    long contaAscolti(Brano b);

    // Brani del genere più ascoltato che l'utente non ha mai ascoltato.
    List<Brano> suggerisciBrani();
}
