package com.univaqSound.business;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Scrive le operazioni principali in un file di testo (log).
// C'è un solo AppLogger in tutto il programma: si prende con getInstance().
public class AppLogger {

    private static final String FILE_LOG = "src" + File.separator + "main" + File.separator + "resources"
            + File.separator + "dati" + File.separator + "univaqsound.log";

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static AppLogger instance = new AppLogger();

    private AppLogger() {
    }

    public static AppLogger getInstance() {
        return instance;
    }

    // Operazione andata a buon fine (es. "Aggiunto brano: Imagine").
    public void info(String operazione) {
        scrivi("[INFO] " + operazione);
    }

    // Qualcosa è andato storto.
    public void errore(String messaggio, Exception e) {
        if (e != null) {
            scrivi("[ERRORE] " + messaggio + ": " + e.getMessage());
        } else {
            scrivi("[ERRORE] " + messaggio);
        }
    }

    private void scrivi(String testo) {
        String riga = LocalDateTime.now().format(FORMATO_DATA) + " " + testo;
        // true = aggiunge in fondo al file invece di cancellarlo
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_LOG, true))) {
            writer.println(riga);
        } catch (IOException e) {
            // se il log non si riesce a scrivere l'app continua lo stesso
            System.out.println("Log non scritto: " + riga);
        }
    }
}
