package com.univaqSound.business.impl.file;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.univaqSound.business.AppLogger;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.PersistenzaException;
import com.univaqSound.domain.Brano;

// Metodi di aiuto per leggere i file, come nel progetto di esempio del prof.
public class Utility {

    // Usiamo ; e non la virgola: biografie e testi delle canzoni contengono virgole.
    public static final String SEPARATORE_COLONNA = ";";

    public static String[] trim(String[] s) {
        for (int i = 0; i < s.length; i++) {
            s[i] = s[i].trim();
        }
        return s;
    }

    // Prima riga = contatore, poi una riga per ogni oggetto.
    public static FileData readAllRows(String filename) throws IOException {
        FileData result = new FileData();

        try (BufferedReader in = new BufferedReader(new FileReader(filename))) {
            List<String[]> righe = new ArrayList<>();
            long contatore = Long.parseLong(in.readLine().trim());
            result.setContatore(contatore);
            String linea = null;
            while ((linea = in.readLine()) != null) {
                if (!linea.isBlank()) {
                    // -1 serve a non perdere le colonne vuote in fondo (es. testo vuoto)
                    righe.add(trim(linea.split(SEPARATORE_COLONNA, -1)));
                }
            }
            result.setRighe(righe);
        }

        return result;
    }

    // Prepara un testo per il file: niente separatore e niente "a capo",
    // altrimenti la riga si spezzerebbe.
    public static String pulisci(String testo) {
        if (testo == null) {
            return "";
        }
        return testo.replace(SEPARATORE_COLONNA, ",").replace("\r\n", " ").replace("\n", " ").replace("\r", " ");
    }

        static List<String> leggiRigheSenzaContatore(Path percorso) throws IOException {
        try {
            return Files.readAllLines(percorso);
        } catch (NoSuchFileException e) {
            return List.of(); // Primo avvio
        }
        }

    static Map<Integer, Brano> indicizzaBrani(LibreriaService libreria)throws BusinessException {
        
        if (libreria instanceof FileLibreriaServiceImpl libreriaFile) {
            libreriaFile.verificaCaricamento();
        }

        Map<Integer, Brano> braniPerId = new HashMap<>();
        for (Brano brano : libreria.trovaTuttiBrani()) {
            int id = brano.getId();
            if (id <= 0 || braniPerId.putIfAbsent(id, brano) != null) {
                throw new PersistenzaException("ID brano non valido o duplicato: " + id);
            }
        }
        return braniPerId;
    }

    static void salvaRighe(Path percorso, List<String> righe) throws PersistenzaException {
        Path destinazione = percorso.toAbsolutePath();
        try {
            Path temporaneo = Files.createTempFile(destinazione.getParent(), "univaqsound-", ".tmp");
            try {
                Files.write(temporaneo, righe);
                Files.move(temporaneo, destinazione, REPLACE_EXISTING, ATOMIC_MOVE);
            } finally {
                Files.deleteIfExists(temporaneo);
            }
        } catch (IOException e) {
            AppLogger.getInstance().errore("Salvataggio non riuscito: " + percorso, e);
            throw new PersistenzaException("Modifica in RAM, salvataggio non riuscito: " + percorso, e);
        }
    }


}
