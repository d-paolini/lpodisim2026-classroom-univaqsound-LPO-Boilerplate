package com.univaqSound.business.impl.ram;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.univaqSound.business.BusinessException;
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
    public List<Artista> cercaArtisti(String testo) throws BusinessException {
        return libreriaService.trovaTuttiArtisti().stream()
                .filter(artista -> artista.corrisponde(testo))
                .collect(Collectors.toList());
    }

    @Override
    public List<Album> cercaAlbum(String testo) throws BusinessException {
        return libreriaService.trovaTuttiAlbum().stream()
                .filter(album -> album.corrisponde(testo))
                .collect(Collectors.toList());
    }

    @Override
    public List<Brano> cercaBrani(String testo, Predicate<Brano> filtro) throws BusinessException {
        Predicate<Brano> filtroEffettivo = (filtro != null) ? filtro : b -> true;

        return libreriaService.trovaTuttiBrani().stream()
                .filter(brano -> corrispondeBranoEsteso(brano, testo))
                .filter(filtroEffettivo)
                .collect(Collectors.toList());
    }

    @Override
    public List<Brano> ordinaBrani(List<Brano> brani, Comparator<Brano> criterio) throws BusinessException {
        if (brani == null) {
            throw new BusinessException("La lista dei brani da ordinare non può essere null.");
        }
        List<Brano> copia = new ArrayList<>(brani);
        if (criterio != null) {
            copia.sort(criterio);
        }
        return copia;
    }

    @Override
    public List<Ricercabile> cercaTutto(String testo) throws BusinessException {
        List<Ricercabile> risultati = new ArrayList<>();
        risultati.addAll(cercaArtisti(testo));
        risultati.addAll(cercaAlbum(testo));
        risultati.addAll(cercaBrani(testo, b -> true));
        return risultati;
    }

    private boolean corrispondeBranoEsteso(Brano brano, String testo) {
        if (brano == null) {
            return false;
        }
        if (testo == null || testo.isBlank()) {
            return true;
        }

        String query = testo.trim().toLowerCase();

        boolean matchTitolo = brano.getTitolo() != null
                && brano.getTitolo().toLowerCase().contains(query);

        Album album = brano.getAlbum();
        boolean matchAlbum = album != null
                && album.getTitolo() != null
                && album.getTitolo().toLowerCase().contains(query);

        Artista artista = (album != null) ? album.getArtista() : null;
        boolean matchArtista = artista != null
                && artista.getNomeArte() != null
                && artista.getNomeArte().toLowerCase().contains(query);

        return matchTitolo || matchAlbum || matchArtista;
    }
}