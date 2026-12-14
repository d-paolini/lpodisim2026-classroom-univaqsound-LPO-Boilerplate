package com.univaqSound.business.impl.ram;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.Filtri;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.RicercaService;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Ricercabile;

public class RAMRicercaServiceImpl implements RicercaService {

    private final LibreriaService libreriaService;

    public RAMRicercaServiceImpl(LibreriaService libreriaService) {
        if (libreriaService == null) {
            throw new IllegalArgumentException("LibreriaService non può essere null.");
        }
        this.libreriaService = libreriaService;
    }

    @Override
    public List<Ricercabile> cercaTutto(String testo) throws BusinessException {
        List<Ricercabile> risultati = new ArrayList<>();

        for (Artista artista : libreriaService.trovaTuttiArtisti()) {
            if (artista.corrisponde(testo)) {
                risultati.add(artista);
            }
        }

        for (Album album : libreriaService.trovaTuttiAlbum()) {
            if (album.corrisponde(testo)) {
                risultati.add(album);
            }
        }

        for (Brano brano : libreriaService.trovaTuttiBrani()) {
            if (brano.corrisponde(testo)) {
                risultati.add(brano);
            }
        }

        return risultati;
    }

    @Override
    public List<Brano> cercaBrani(Filtri filtri) throws BusinessException {
        List<Brano> tuttiBrani = libreriaService.trovaTuttiBrani();
        if (filtri == null) {
            return tuttiBrani;
        }

        return tuttiBrani.stream()
                .filter(b -> filtri.getTesto() == null || b.corrisponde(filtri.getTesto()))
                .filter(b -> filtri.getGenere() == null || b.getGenere() == filtri.getGenere())
                .filter(b -> filtri.getDurataMassimaSecondi() == null
                        || b.getDurataSecondi() <= filtri.getDurataMassimaSecondi())
                .filter(b -> filtri.getAnno() == null
                        || (b.getAlbum() != null && b.getAlbum().getAnnoPubblicazione() == filtri.getAnno()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Album> cercaAlbum(Filtri filtri) throws BusinessException {
        List<Album> tuttiAlbum = libreriaService.trovaTuttiAlbum();
        if (filtri == null) {
            return tuttiAlbum;
        }

        return tuttiAlbum.stream()
                .filter(a -> filtri.getTesto() == null || a.corrisponde(filtri.getTesto()))
                .filter(a -> filtri.getGenere() == null || a.getGenere() == filtri.getGenere())
                .filter(a -> filtri.getAnno() == null || a.getAnnoPubblicazione() == filtri.getAnno())
                .collect(Collectors.toList());
    }

    @Override
    public List<Artista> cercaArtisti(Filtri filtri) throws BusinessException {
        List<Artista> tuttiArtisti = libreriaService.trovaTuttiArtisti();
        if (filtri == null) {
            return tuttiArtisti;
        }

        return tuttiArtisti.stream()
                .filter(a -> filtri.getTesto() == null || a.corrisponde(filtri.getTesto()))
                .filter(a -> filtri.getGenere() == null || a.getGenere() == filtri.getGenere())
                .collect(Collectors.toList());
    }
}