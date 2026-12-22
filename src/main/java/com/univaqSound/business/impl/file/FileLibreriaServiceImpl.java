package com.univaqSound.business.impl.file;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

import com.univaqSound.business.AppLogger;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.PersistenzaException;
import com.univaqSound.business.impl.ram.RAMLibreriaServiceImpl;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.ArtistaGruppo;
import com.univaqSound.domain.ArtistaSolista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.GenereMusicale;
import com.univaqSound.domain.Utente;

// Libreria salvata su file di testo.
// Tutti i controlli sono quelli della versione RAM (super): qui in più
// - all'avvio si leggono i file (carica)
// - dopo ogni modifica si riscrivono tutti i file (salva), come fa il prof.
//
// Formato (prima riga = prossimo id libero, separatore ;):
// artisti.txt     id;SOLISTA o GRUPPO;nomeArte;biografia;genere;nome;cognome
// album.txt       id;titolo;anno;genere;copertina;idArtista
// brani.txt       id;titolo;durata;genere;testo;idAlbum
// componenti.txt  idGruppo;idComponente
public class FileLibreriaServiceImpl extends RAMLibreriaServiceImpl {

    private String artistiFilename;
    private String albumFilename;
    private String braniFilename;
    private String componentiFilename;

    // Se il caricamento non riesce non salviamo più niente,
    // altrimenti riscriveremmo i file buoni con dati incompleti.
    private boolean caricamentoFallito = false;

    public FileLibreriaServiceImpl(Utente utente, String artistiFilename, String albumFilename,
            String braniFilename, String componentiFilename) {
        super(utente);
        this.artistiFilename = artistiFilename;
        this.albumFilename = albumFilename;
        this.braniFilename = braniFilename;
        this.componentiFilename = componentiFilename;
        carica();
    }

    // ---------------------------------------------------------------- caricamento

    private void carica() {
        try {
            // id letto dal file -> oggetto, per ricollegare album, brani e componenti
            Map<Integer, Artista> artistiPerId = new HashMap<>();
            Map<Integer, Album> albumPerId = new HashMap<>();

            FileData datiArtisti = leggi(artistiFilename);
            for (String[] colonne : datiArtisti.getRighe()) {
                // 1;GRUPPO;Queen;Band inglese;ROCK;;
                Artista artista;
                GenereMusicale genere = GenereMusicale.valueOf(colonne[4]);
                if (colonne[1].equals("GRUPPO")) {
                    artista = new ArtistaGruppo(colonne[2], colonne[3], genere);
                } else {
                    artista = new ArtistaSolista(colonne[2], colonne[5], colonne[6], colonne[3], genere);
                }
                int id = Integer.parseInt(colonne[0]);
                artista.setId(id);
                super.aggiungiArtista(artista); // super: controlli sì, salvataggio no
                artistiPerId.put(id, artista);
            }

            FileData datiAlbum = leggi(albumFilename);
            for (String[] colonne : datiAlbum.getRighe()) {
                // 1;A Night at the Opera;1975;ROCK;;1
                Artista artista = artistiPerId.get(Integer.parseInt(colonne[5]));
                if (artista == null) {
                    throw new PersistenzaException("Album " + colonne[0] + ": artista " + colonne[5] + " non trovato");
                }
                Album album = new Album(colonne[1], Integer.parseInt(colonne[2]),
                        GenereMusicale.valueOf(colonne[3]), colonne[4], artista);
                int id = Integer.parseInt(colonne[0]);
                album.setId(id);
                super.aggiungiAlbum(album);
                albumPerId.put(id, album);
            }

            FileData datiBrani = leggi(braniFilename);
            for (String[] colonne : datiBrani.getRighe()) {
                // 1;Bohemian Rhapsody;354;ROCK;;1
                Album album = albumPerId.get(Integer.parseInt(colonne[5]));
                if (album == null) {
                    throw new PersistenzaException("Brano " + colonne[0] + ": album " + colonne[5] + " non trovato");
                }
                Brano brano = new Brano(colonne[1], Integer.parseInt(colonne[2]), colonne[4],
                        GenereMusicale.valueOf(colonne[3]), album);
                brano.setId(Integer.parseInt(colonne[0]));
                super.aggiungiBrano(brano);
            }

            FileData datiComponenti = leggi(componentiFilename);
            for (String[] colonne : datiComponenti.getRighe()) {
                // 1;2  (il gruppo 1 ha come componente l'artista 2)
                Artista gruppo = artistiPerId.get(Integer.parseInt(colonne[0]));
                Artista componente = artistiPerId.get(Integer.parseInt(colonne[1]));
                if (!(gruppo instanceof ArtistaGruppo) || componente == null) {
                    throw new PersistenzaException("Componente non valido: " + colonne[0] + ";" + colonne[1]);
                }
                super.aggiungiComponenteGruppo((ArtistaGruppo) gruppo, componente);
            }

            // i contatori ripartono da dove erano rimasti (un id non si riusa mai)
            prossimoIdArtista = (int) datiArtisti.getContatore();
            prossimoIdAlbum = (int) datiAlbum.getContatore();
            prossimoIdBrano = (int) datiBrani.getContatore();

            AppLogger.getInstance().info("Caricata libreria: " + datiArtisti.getRighe().size() + " artisti, "
                    + datiAlbum.getRighe().size() + " album, " + datiBrani.getRighe().size() + " brani");

        } catch (IOException | BusinessException | RuntimeException e) {
            // RuntimeException: numero scritto male, genere inesistente, colonna mancante...
            caricamentoFallito = true;
            AppLogger.getInstance().errore("Caricamento della libreria non riuscito, salvataggio bloccato", e);
            e.printStackTrace();
        }
    }

    // Se il file non c'è ancora (primo avvio) si parte vuoti.
    private FileData leggi(String filename) throws IOException {
        if (!new File(filename).exists()) {
            FileData vuoto = new FileData();
            vuoto.setContatore(1);
            vuoto.setRighe(new java.util.ArrayList<>());
            return vuoto;
        }
        return Utility.readAllRows(filename);
    }

    // ---------------------------------------------------------------- salvataggio

    private void salva() throws BusinessException {
        if (caricamentoFallito) {
            throw new PersistenzaException(
                    "Modifica fatta ma non salvata: i dati non erano stati caricati correttamente");
        }
        try {
            try (PrintWriter writer = new PrintWriter(new File(artistiFilename))) {
                writer.println(prossimoIdArtista);
                for (Artista a : trovaTuttiArtisti()) {
                    String tipo = "GRUPPO";
                    String nome = "";
                    String cognome = "";
                    if (a instanceof ArtistaSolista) {
                        tipo = "SOLISTA";
                        nome = ((ArtistaSolista) a).getNome();
                        cognome = ((ArtistaSolista) a).getCognome();
                    }
                    writer.println(a.getId() + Utility.SEPARATORE_COLONNA + tipo
                            + Utility.SEPARATORE_COLONNA + Utility.pulisci(a.getNomeArte())
                            + Utility.SEPARATORE_COLONNA + Utility.pulisci(a.getBiografia())
                            + Utility.SEPARATORE_COLONNA + a.getGenere().name()
                            + Utility.SEPARATORE_COLONNA + Utility.pulisci(nome)
                            + Utility.SEPARATORE_COLONNA + Utility.pulisci(cognome));
                }
            }

            try (PrintWriter writer = new PrintWriter(new File(albumFilename))) {
                writer.println(prossimoIdAlbum);
                for (Album a : trovaTuttiAlbum()) {
                    writer.println(a.getId() + Utility.SEPARATORE_COLONNA + Utility.pulisci(a.getTitolo())
                            + Utility.SEPARATORE_COLONNA + a.getAnnoPubblicazione()
                            + Utility.SEPARATORE_COLONNA + a.getGenere().name()
                            + Utility.SEPARATORE_COLONNA + Utility.pulisci(a.getCopertina())
                            + Utility.SEPARATORE_COLONNA + a.getArtista().getId());
                }
            }

            try (PrintWriter writer = new PrintWriter(new File(braniFilename))) {
                writer.println(prossimoIdBrano);
                for (Brano b : trovaTuttiBrani()) {
                    writer.println(b.getId() + Utility.SEPARATORE_COLONNA + Utility.pulisci(b.getTitolo())
                            + Utility.SEPARATORE_COLONNA + b.getDurataSecondi()
                            + Utility.SEPARATORE_COLONNA + b.getGenere().name()
                            + Utility.SEPARATORE_COLONNA + Utility.pulisci(b.getTesto())
                            + Utility.SEPARATORE_COLONNA + b.getAlbum().getId());
                }
            }

            try (PrintWriter writer = new PrintWriter(new File(componentiFilename))) {
                writer.println(0); // qui il contatore non serve, lo teniamo per avere lo stesso formato
                for (Artista a : trovaTuttiArtisti()) {
                    if (a instanceof ArtistaGruppo) {
                        for (Artista componente : ((ArtistaGruppo) a).getComponenti()) {
                            writer.println(a.getId() + Utility.SEPARATORE_COLONNA + componente.getId());
                        }
                    }
                }
            }

        } catch (IOException e) {
            // i dati in RAM restano quelli giusti: al prossimo salvataggio riuscito il file torna uguale
            AppLogger.getInstance().errore("Salvataggio della libreria non riuscito", e);
            throw new PersistenzaException("Modifica fatta ma non salvata su file", e);
        }
    }

    // ---------------------------------------------------------------- metodi che modificano: super + salva

    @Override
    public void aggiungiArtista(Artista a) throws BusinessException {
        super.aggiungiArtista(a);
        salva();
        AppLogger.getInstance().info("Aggiunto artista: " + a.getNomeArte());
    }

    @Override
    public void aggiungiAlbum(Album a) throws BusinessException {
        super.aggiungiAlbum(a);
        salva();
        AppLogger.getInstance().info("Aggiunto album: " + a.getTitolo());
    }

    @Override
    public void aggiungiBrano(Brano b) throws BusinessException {
        super.aggiungiBrano(b);
        salva();
        AppLogger.getInstance().info("Aggiunto brano: " + b.getTitolo());
    }

    @Override
    public void eliminaArtista(Artista a) throws BusinessException {
        super.eliminaArtista(a);
        salva();
        AppLogger.getInstance().info("Eliminato artista: " + a.getNomeArte());
    }

    @Override
    public void eliminaAlbum(Album a) throws BusinessException {
        super.eliminaAlbum(a);
        salva();
        AppLogger.getInstance().info("Eliminato album: " + a.getTitolo());
    }

    @Override
    public void eliminaBrano(Brano b) throws BusinessException {
        super.eliminaBrano(b);
        salva();
        AppLogger.getInstance().info("Eliminato brano: " + b.getTitolo());
    }

    @Override
    public void aggiornaArtista(Artista artista, String nuovoNomeArte, String nuovaBiografia,
            GenereMusicale nuovoGenere) throws BusinessException {
        super.aggiornaArtista(artista, nuovoNomeArte, nuovaBiografia, nuovoGenere);
        salva();
        AppLogger.getInstance().info("Modificato artista: " + artista.getNomeArte());
    }

    @Override
    public void aggiornaAlbum(Album album, String nuovoTitolo, int nuovoAnnoPubblicazione,
            GenereMusicale nuovoGenere, String nuovaCopertina) throws BusinessException {
        super.aggiornaAlbum(album, nuovoTitolo, nuovoAnnoPubblicazione, nuovoGenere, nuovaCopertina);
        salva();
        AppLogger.getInstance().info("Modificato album: " + album.getTitolo());
    }

    @Override
    public void aggiornaBrano(Brano brano, String nuovoTitolo, int nuovaDurataSecondi, String nuovoTesto,
            GenereMusicale nuovoGenere) throws BusinessException {
        super.aggiornaBrano(brano, nuovoTitolo, nuovaDurataSecondi, nuovoTesto, nuovoGenere);
        salva();
        AppLogger.getInstance().info("Modificato brano: " + brano.getTitolo());
    }

    @Override
    public void aggiungiComponenteGruppo(ArtistaGruppo gruppo, Artista componente) throws BusinessException {
        super.aggiungiComponenteGruppo(gruppo, componente);
        salva();
        AppLogger.getInstance().info("Aggiunto " + componente.getNomeArte() + " al gruppo " + gruppo.getNomeArte());
    }

    @Override
    public void rimuoviComponenteGruppo(ArtistaGruppo gruppo, Artista componente) throws BusinessException {
        super.rimuoviComponenteGruppo(gruppo, componente);
        salva();
        AppLogger.getInstance().info("Rimosso " + componente.getNomeArte() + " dal gruppo " + gruppo.getNomeArte());
    }

    void verificaCaricamento() throws PersistenzaException {
    if (caricamentoFallito) {
        throw new PersistenzaException("La libreria non è stata caricata correttamente.");
    }
}
}
