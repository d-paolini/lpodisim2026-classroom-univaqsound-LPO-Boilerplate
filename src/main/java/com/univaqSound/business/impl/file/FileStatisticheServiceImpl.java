package com.univaqSound.business.impl.file;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.univaqSound.business.AppLogger;
import com.univaqSound.business.BusinessException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.PersistenzaException;
import com.univaqSound.business.impl.ram.RAMStatisticheServiceImpl;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.CronologiaAscolti;
import com.univaqSound.domain.Utente;
import com.univaqSound.domain.VoceCronologia;

public class FileStatisticheServiceImpl extends RAMStatisticheServiceImpl {

    private final Path percorso;
    private final CronologiaAscolti cronologia;
    private boolean caricamentoFallito;

    public FileStatisticheServiceImpl(Utente utente, LibreriaService libreriaService, String nomeFile) {
        super(utente, libreriaService);
        percorso = Path.of(nomeFile);
        cronologia = utente.getCronologia();
        try {
            carica(libreriaService);
        } catch (IOException | BusinessException e) {
            caricamentoFallito = true;
            AppLogger.getInstance().errore("Caricamento cronologia non riuscito", e);
        }
    }

    private void carica(LibreriaService libreria) throws IOException, BusinessException {
        Map<Integer, Brano> braniPerId = Utility.indicizzaBrani(libreria);
        CronologiaAscolti letta = new CronologiaAscolti();

        int numeroRiga = 0;
        for (String riga : Utility.leggiRigheSenzaContatore(percorso)) {
            numeroRiga++;
            if (!riga.isBlank()) {
                ripristinaRiga(riga, numeroRiga, braniPerId, letta);
            }
        }

        for (VoceCronologia voce : letta.getVoci()) {
            ripristinaVoce(cronologia, voce.getBrano(), voce.getIstante(),
                    voce.getDurataEffettivaSecondi());
        }
    }

    private void ripristinaRiga(String riga, int numeroRiga, Map<Integer, Brano> braniPerId,
            CronologiaAscolti destinazione) throws PersistenzaException {
        try {
            String[] campi = Utility.trim(riga.split(Utility.SEPARATORE_COLONNA, -1));
            if (campi.length != 3) {
                throw new IllegalArgumentException("Attese tre colonne.");
            }

            int id = Integer.parseInt(campi[0]);
            if (id < 0) {
                throw new IllegalArgumentException("ID brano negativo.");
            }

            LocalDateTime istante = LocalDateTime.parse(campi[1]);
            int durata = Integer.parseInt(campi[2]);
            Brano brano = braniPerId.get(id);
            ripristinaVoce(destinazione, brano, istante, durata);

            if (id > 0 && brano == null) {
                AppLogger.getInstance().info("AVVISO - ID " + id
                        + " assente dal catalogo. Ascolto conservato.");
            }
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new PersistenzaException("Riga cronologia non valida: " + numeroRiga, e);
        }
    }

    private static void ripristinaVoce(CronologiaAscolti destinazione, Brano brano,
            LocalDateTime istante, int durata) {
        if (brano == null) {
            destinazione.ripristinaAscoltoSenzaBrano(istante, durata);
        } else {
            destinazione.registra(brano, istante, durata);
        }
    }

    @Override
    public void registraAscolto(Brano brano, LocalDateTime istante, int durata)
            throws BusinessException {
        if (caricamentoFallito) {
            throw new PersistenzaException("Cronologia non caricata. Registrazione bloccata.");
        }
        if (brano != null && brano.getId() <= 0) {
            throw new PersistenzaException("Il brano da registrare deve avere un ID positivo.");
        }

        super.registraAscolto(brano, istante, durata);

        // Il player può ancora avere in coda un brano appena eliminato.
        if (brano.getAlbum() == null) {
            cronologia.scollegaBrano(brano);
        }
        salva();
    }

    private void salva() throws PersistenzaException {
        List<String> righe = new ArrayList<>();
        for (VoceCronologia voce : cronologia.getVoci()) {
            Brano brano = voce.getBrano();
            int id = brano == null ? 0 : brano.getId();
            righe.add(String.join(Utility.SEPARATORE_COLONNA, Integer.toString(id),
                    voce.getIstante().toString(),
                    Integer.toString(voce.getDurataEffettivaSecondi())));
        }
        Utility.salvaRighe(percorso, righe);
    }
}