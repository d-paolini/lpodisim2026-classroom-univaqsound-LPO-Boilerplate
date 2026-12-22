package com.univaqSound.business.impl.file;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;

import com.univaqSound.business.AppLogger;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.PersistenzaException;
import com.univaqSound.business.impl.ram.RAMPlaylistServiceImpl;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Playlist;
import com.univaqSound.domain.Utente;

public class FilePlaylistServiceImpl extends RAMPlaylistServiceImpl {

    private final Path percorso;
    private boolean caricamentoFallito;

    public FilePlaylistServiceImpl(Utente utente, LibreriaService libreriaService, String nomeFile) {
        super(utente, libreriaService);
        percorso = Path.of(nomeFile);
        try {
            carica(utente, libreriaService);
        } catch (IOException | BusinessException e) {
            caricamentoFallito = true;
            AppLogger.getInstance().errore("Caricamento playlist non riuscito", e);
        }
    }

    private void carica(Utente utente, LibreriaService libreria)
            throws IOException, BusinessException {
        Map<Integer, Brano> braniPerId = Utility.indicizzaBrani(libreria);
        List<Playlist> caricate = new ArrayList<>();
        Set<String> nomi = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Playlist playlist : utente.getPlaylist()) {
            nomi.add(playlist.getNome());
        }

        int numeroRiga = 0;
        for (String riga : Utility.leggiRigheSenzaContatore(percorso)) {
            numeroRiga++;
            if (riga.isBlank()) {
                continue;
            }

            try {
                String[] campi = Utility.trim(riga.split(Utility.SEPARATORE_COLONNA, -1));
                if (campi.length != 4) {
                    throw new IllegalArgumentException("Attese quattro colonne.");
                }

                Playlist playlist = new Playlist(decodifica(campi[0]), decodifica(campi[1]),
                        LocalDate.parse(campi[2]));
                if (!nomi.add(playlist.getNome())) {
                    throw new IllegalArgumentException("Nome playlist duplicato.");
                }

                if (!campi[3].isBlank()) {
                    Set<Integer> idAggiunti = new HashSet<>();
                    for (String valore : campi[3].split(",", -1)) {
                        int id = Integer.parseInt(valore.trim());
                        Brano brano = braniPerId.get(id);
                        if (brano == null || !idAggiunti.add(id)) {
                            throw new IllegalArgumentException("ID brano assente o duplicato: " + id);
                        }
                        playlist.aggiungiBrano(brano);
                    }
                }
                caricate.add(playlist);
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new PersistenzaException("Riga playlist non valida: " + numeroRiga, e);
            }
        }

        // Aggiunge le playlist all'utente solo dopo aver verificato tutto il file.
        for (Playlist playlist : caricate) {
            utente.aggiungiPlaylist(playlist);
        }
    }

    private void salva() throws BusinessException {
        List<String> righe = new ArrayList<>();
        for (Playlist playlist : super.trovaTutte()) {
            StringJoiner elencoId = new StringJoiner(",");
            for (Brano brano : playlist.getBrani()) {
                elencoId.add(Integer.toString(brano.getId()));
            }
            righe.add(String.join(Utility.SEPARATORE_COLONNA,
                    codifica(playlist.getNome()), codifica(playlist.getDescrizione()),
                    playlist.getDataCreazione().toString(), elencoId.toString()));
        }
        Utility.salvaRighe(percorso, righe);
    }

    private static String codifica(String testo) {
        return testo.replace("%", "%25").replace(";", "%3B")
                .replace("\r", "%0D").replace("\n", "%0A");
    }

    private static String decodifica(String testo) {
        return testo.replace("%3B", ";").replace("%0D", "\r")
                .replace("%0A", "\n").replace("%25", "%");
    }

    private void verificaCaricamento() throws PersistenzaException {
        if (caricamentoFallito) {
            throw new PersistenzaException("Playlist non caricate. Modifica bloccata.");
        }
    }

    @Override
    public Playlist creaPlaylist(String nome, String descrizione) throws BusinessException {
        verificaCaricamento();
        Playlist playlist = super.creaPlaylist(nome, descrizione);
        salva();
        AppLogger.getInstance().info("Creata playlist: " + playlist.getNome());
        return playlist;
    }

    @Override
    public void aggiornaPlaylist(Playlist playlist, String nome, String descrizione)
            throws BusinessException {
        verificaCaricamento();
        super.aggiornaPlaylist(playlist, nome, descrizione);
        salva();
        AppLogger.getInstance().info("Aggiornata playlist: " + playlist.getNome());
    }

    @Override
    public void eliminaPlaylist(Playlist playlist) throws BusinessException {
        verificaCaricamento();
        super.eliminaPlaylist(playlist);
        salva();
        AppLogger.getInstance().info("Eliminata playlist: " + playlist.getNome());
    }

    @Override
    public void aggiungiBrano(Playlist playlist, Brano brano) throws BusinessException {
        verificaCaricamento();
        super.aggiungiBrano(playlist, brano);
        salva();
        AppLogger.getInstance().info("Aggiunto brano alla playlist: " + playlist.getNome());
    }

    @Override
    public void rimuoviBrano(Playlist playlist, Brano brano) throws BusinessException {
        verificaCaricamento();
        super.rimuoviBrano(playlist, brano);
        salva();
    }

    @Override
    public void spostaBrano(Playlist playlist, int da, int a) throws BusinessException {
        verificaCaricamento();
        super.spostaBrano(playlist, da, a);
        salva();
    }
}