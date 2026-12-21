package com.univaqSound.business.impl.ram;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.StatisticheService;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.GenereMusicale;
import com.univaqSound.domain.Utente;
import com.univaqSound.domain.VoceCronologia;

public class RAMStatisticheServiceImpl implements StatisticheService {

    private static final int MASSIMO_ARTISTI = 10;

    private Utente utente;
    private LibreriaService libreriaService;

    public RAMStatisticheServiceImpl(Utente utente, LibreriaService libreriaService) {
        if (utente == null || libreriaService == null) {
            throw new IllegalArgumentException("Utente e libreria obbligatori");
        }
        this.utente = utente;
        this.libreriaService = libreriaService;
    }

    @Override
    public void registraAscolto(Brano b, LocalDateTime istante, int durataEffettivaSecondi) throws BusinessException {
        if (b == null) {
            throw new BusinessException("Il brano è obbligatorio");
        }
        if (istante == null) {
            throw new BusinessException("L'istante dell'ascolto è obbligatorio");
        }
        if (durataEffettivaSecondi <= 0) {
            throw new BusinessException("La durata dell'ascolto deve essere positiva");
        }
        utente.getCronologia().registra(b, istante, durataEffettivaSecondi);
    }

    @Override
    public List<VoceCronologia> getCronologia() {
        List<VoceCronologia> voci = utente.getCronologia().getVoci();
        Collections.reverse(voci); // la lista è registrata dalla più vecchia
        return voci;
    }

    @Override
    public List<Brano> topBrani(int limite) {
        if (limite <= 0) {
            return new ArrayList<>();
        }
        // brano -> numero di ascolti (le voci dei brani eliminati hanno brano null e si saltano)
        Map<Brano, Long> ascoltiPerBrano = utente.getCronologia().getVoci().stream()
                .filter(voce -> voce.getBrano() != null)
                .collect(Collectors.groupingBy(VoceCronologia::getBrano, Collectors.counting()));

        return ascoltiPerBrano.entrySet().stream()
                .sorted(Map.Entry.<Brano, Long>comparingByValue().reversed())
                .limit(limite)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public List<Artista> topArtisti() {
        // artista -> numero di ascolti dei suoi brani
        Map<Artista, Long> ascoltiPerArtista = utente.getCronologia().getVoci().stream()
                .filter(voce -> voce.getBrano() != null)
                .filter(voce -> voce.getBrano().getAlbum() != null)
                .filter(voce -> voce.getBrano().getAlbum().getArtista() != null)
                .collect(Collectors.groupingBy(voce -> voce.getBrano().getAlbum().getArtista(), Collectors.counting()));

        return ascoltiPerArtista.entrySet().stream()
                .sorted(Map.Entry.<Artista, Long>comparingByValue().reversed())
                .limit(MASSIMO_ARTISTI)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public long tempoTotaleSecondi() {
        // conta anche gli ascolti dei brani eliminati
        return utente.getCronologia().getVoci().stream()
                .mapToLong(VoceCronologia::getDurataEffettivaSecondi)
                .sum();
    }

    @Override
    public long contaAscolti(Brano b) {
        if (b == null) {
            return 0;
        }
        return utente.getCronologia().getVoci().stream()
                .filter(voce -> voce.getBrano() == b)
                .count();
    }

    @Override
    public List<Brano> suggerisciBrani() {
        List<VoceCronologia> voci = utente.getCronologia().getVoci();

        // genere -> numero di ascolti
        Map<GenereMusicale, Long> ascoltiPerGenere = voci.stream()
                .filter(voce -> voce.getBrano() != null)
                .collect(Collectors.groupingBy(voce -> voce.getBrano().getGenere(), Collectors.counting()));

        if (ascoltiPerGenere.isEmpty()) {
            return new ArrayList<>(); // nessun ascolto: niente suggerimenti
        }

        GenereMusicale generePreferito = ascoltiPerGenere.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();

        List<Brano> giaAscoltati = voci.stream()
                .filter(voce -> voce.getBrano() != null)
                .map(VoceCronologia::getBrano)
                .collect(Collectors.toList());

        try {
            return libreriaService.trovaTuttiBrani().stream()
                    .filter(brano -> brano.getGenere() == generePreferito)
                    .filter(brano -> !giaAscoltati.contains(brano))
                    .collect(Collectors.toList());
        } catch (BusinessException e) {
            return new ArrayList<>();
        }
    }
}
