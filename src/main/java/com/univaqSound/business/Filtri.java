package com.univaqSound.business;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

import com.univaqSound.domain.Album;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.GenereMusicale;

public final class Filtri {

    private Filtri() {
    }

    public static Map<String, Predicate<Brano>> disponibili() {
        Map<String, Predicate<Brano>> filtri = new LinkedHashMap<>();

        // ogni filtro e' una lambda: riceve un brano e dice se va tenuto
        filtri.put("Tutti", brano -> true);
        filtri.put("Brani brevi", piuCortoDi(180));
        filtri.put("Brani lunghi", brano -> brano.getDurataSecondi() > 360);
        filtri.put("Con testo", brano -> brano.getTesto() != null);
        filtri.put("Senza testo", brano -> brano.getTesto() == null);

        return filtri;
    }

    public static Predicate<Brano> perGenere(GenereMusicale genere) {
        return brano -> genere == null || brano.getGenere() == genere;
    }

    public static Predicate<Brano> piuCortoDi(int secondi) {
        return brano -> brano.getDurataSecondi() < secondi;
    }

    public static Predicate<Brano> durataMassima(int secondi) {
        return brano -> brano.getDurataSecondi() <= secondi;
    }

    public static Predicate<Brano> perAnno(Integer da, Integer a) {
        if (da != null && a != null && da > a) {
            throw new IllegalArgumentException("L'anno iniziale supera l'anno finale.");
        }

        if (da == null && a == null) {
            return brano -> true;
        }

        return brano -> {
            Integer anno = annoAlbum(brano);
            return anno != null
                && (da == null || anno >= da)
                && (a == null || anno <= a);
        };
    }

    public static Map<String, Comparator<Brano>> ordinamenti() {
        Map<String, Comparator<Brano>> criteri = new LinkedHashMap<>();

        Comparator<String> ordineAlfabetico =
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);
        Comparator<Integer> anniDecrescenti =
            Comparator.nullsLast(Comparator.reverseOrder());

        criteri.put("Titolo", Comparator.comparing(Brano::getTitolo, ordineAlfabetico));
        criteri.put("Artista", Comparator.comparing(Filtri::nomeArtista, ordineAlfabetico));
        criteri.put("Anno", Comparator.comparing(Filtri::annoAlbum, anniDecrescenti));
        criteri.put("Durata", Comparator.comparingInt(Brano::getDurataSecondi));

        return criteri;
    }

    private static Integer annoAlbum(Brano brano) {
        Album album = brano.getAlbum();
        return album == null ? null : album.getAnnoPubblicazione();
    }

    private static String nomeArtista(Brano brano) {
        Album album = brano.getAlbum();
        if (album == null || album.getArtista() == null) {
            return null;
        }
        return album.getArtista().getNomeArte();
    }
}