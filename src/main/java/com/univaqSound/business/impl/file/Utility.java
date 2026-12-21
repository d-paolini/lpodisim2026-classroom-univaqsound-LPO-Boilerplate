package com.univaqSound.business.impl.file;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
}
