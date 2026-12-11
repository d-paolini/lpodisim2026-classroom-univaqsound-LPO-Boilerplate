package com.univaqSound.controller;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.ArtistaGruppo;
import com.univaqSound.domain.ArtistaSolista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.GenereMusicale;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Controller di libreria.fxml: gestione del catalogo (artisti, album, brani).
 *
 * La vista è una TabPane con tre schede. Ogni scheda ha la sua tabella e il
 * suo form. I pulsanti Salva, Annulla ed Elimina sono comuni: il controller
 * capisce su quale entità lavorare guardando la scheda selezionata.
 *
 * Flusso concordato con il gruppo:
 * - Inserimento: form vuoto + Salva -> aggiungiX del service.
 * - Modifica: selezione + Modifica riempie il form; Salva -> aggiornaX.
 * - Componenti del gruppo: operazioni separate con effetto immediato.
 * - Errori: mostrati in labelErrore, senza chiudere l'applicazione.
 */
public class LibreriaController implements Initializable, DataInitializable<Object> {

    private static final String SOLISTA = "Solista";
    private static final String GRUPPO = "Gruppo";

    // ---------- Schede ----------
    @FXML
    private TabPane tabLibreria;
    @FXML
    private Tab tabArtisti;
    @FXML
    private Tab tabAlbum;
    @FXML
    private Tab tabBrani;

    // ---------- Tabelle ----------
    @FXML
    private TableView<Artista> tabellaArtisti;
    @FXML
    private TableColumn<Artista, String> colonnaNomeArte;
    @FXML
    private TableColumn<Artista, GenereMusicale> colonnaGenereArtista;
    @FXML
    private TableColumn<Artista, String> colonnaTipoArtista;

    @FXML
    private TableView<Album> tabellaAlbum;
    @FXML
    private TableColumn<Album, String> colonnaTitoloAlbum;
    @FXML
    private TableColumn<Album, Integer> colonnaAnno;
    @FXML
    private TableColumn<Album, GenereMusicale> colonnaGenereAlbum;
    @FXML
    private TableColumn<Album, String> colonnaArtistaAlbum;

    @FXML
    private TableView<Brano> tabellaBrani;
    @FXML
    private TableColumn<Brano, String> colonnaTitoloBrano;
    @FXML
    private TableColumn<Brano, Integer> colonnaDurata;
    @FXML
    private TableColumn<Brano, GenereMusicale> colonnaGenereBrano;
    @FXML
    private TableColumn<Brano, String> colonnaAlbumBrano;

    // ---------- Form artista ----------
    @FXML
    private ComboBox<String> comboTipoArtista;
    @FXML
    private TextField campoNomeArte;
    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoCognome;
    @FXML
    private TextArea campoBiografia;
    @FXML
    private ComboBox<GenereMusicale> comboGenereArtista;

    // ---------- Componenti del gruppo ----------
    @FXML
    private ListView<Artista> listaComponenti;
    @FXML
    private ComboBox<Artista> comboComponente;

    // ---------- Form album ----------
    @FXML
    private TextField campoTitoloAlbum;
    @FXML
    private TextField campoAnnoPubblicazione;
    @FXML
    private ComboBox<GenereMusicale> comboGenereAlbum;
    @FXML
    private TextField campoCopertina;

    // ---------- Form brano ----------
    @FXML
    private TextField campoTitoloBrano;
    @FXML
    private TextField campoDurataSecondi;
    @FXML
    private TextArea campoTesto;
    @FXML
    private ComboBox<GenereMusicale> comboGenereBrano;

    // ---------- Messaggi ----------
    @FXML
    private Label labelErrore;

    private LibreriaService libreriaService;

    // Oggetti in modifica: se sono null il form è in modalità inserimento.
    private Artista artistaInModifica;
    private Album albumInModifica;
    private Brano branoInModifica;

    public LibreriaController() {
        MusicaBusinessFactory factory = MusicaBusinessFactory.getInstance();
        libreriaService = factory.getLibreriaService();
    }

    // =====================================================================
    // Inizializzazione
    // =====================================================================

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configuraColonne();

        comboTipoArtista.getItems().addAll(SOLISTA, GRUPPO);
        comboGenereArtista.getItems().addAll(GenereMusicale.values());
        comboGenereAlbum.getItems().addAll(GenereMusicale.values());
        comboGenereBrano.getItems().addAll(GenereMusicale.values());

        // Nome e cognome hanno senso solo per un solista.
        comboTipoArtista.valueProperty().addListener(
                (osservato, vecchio, nuovo) -> aggiornaCampiSolista());

        // Navigazione artista -> album -> brani.
        tabellaArtisti.getSelectionModel().selectedItemProperty().addListener(
                (osservato, vecchio, nuovo) -> selezionaArtista());
        tabellaAlbum.getSelectionModel().selectedItemProperty().addListener(
                (osservato, vecchio, nuovo) -> selezionaAlbum());

        annullaForm();
    }

    @Override
    public void initializeData(Object dati) {
        caricaArtisti();
        caricaAlbum();
        caricaBrani();
    }

    private void configuraColonne() {
        colonnaNomeArte.setCellValueFactory(new PropertyValueFactory<>("nomeArte"));
        colonnaGenereArtista.setCellValueFactory(new PropertyValueFactory<>("genere"));
        colonnaTipoArtista.setCellValueFactory(riga -> new SimpleStringProperty(
                riga.getValue() instanceof ArtistaGruppo ? GRUPPO : SOLISTA));

        colonnaTitoloAlbum.setCellValueFactory(new PropertyValueFactory<>("titolo"));
        colonnaAnno.setCellValueFactory(new PropertyValueFactory<>("annoPubblicazione"));
        colonnaGenereAlbum.setCellValueFactory(new PropertyValueFactory<>("genere"));
        colonnaArtistaAlbum.setCellValueFactory(riga -> {
            Artista artista = riga.getValue().getArtista();
            return new SimpleStringProperty(artista == null ? "" : artista.getNomeArte());
        });

        colonnaTitoloBrano.setCellValueFactory(new PropertyValueFactory<>("titolo"));
        colonnaDurata.setCellValueFactory(new PropertyValueFactory<>("durataSecondi"));
        colonnaGenereBrano.setCellValueFactory(new PropertyValueFactory<>("genere"));
        colonnaAlbumBrano.setCellValueFactory(riga -> {
            Album album = riga.getValue().getAlbum();
            return new SimpleStringProperty(album == null ? "" : album.getTitolo());
        });
    }

    // =====================================================================
    // Caricamento tabelle e navigazione
    // =====================================================================

    private void caricaArtisti() {
        try {
            tabellaArtisti.setItems(FXCollections.observableArrayList(
                    libreriaService.trovaTuttiArtisti()));
                    tabellaArtisti.refresh();
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
        }
    }

    /**
     * Mostra gli album dell'artista selezionato, oppure tutti se nessun
     * artista è selezionato.
     */
    private void caricaAlbum() {
        Artista artista = tabellaArtisti.getSelectionModel().getSelectedItem();
        try {
            List<Album> elenco = libreriaService.trovaTuttiAlbum();
            if (artista != null) {
                elenco = elenco.stream()
                        .filter(album -> album.getArtista() == artista)
                        .collect(Collectors.toList());
            }
            tabellaAlbum.setItems(FXCollections.observableArrayList(elenco));
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
        }
                    tabellaAlbum.refresh();

    }

    /**
     * Mostra i brani dell'album selezionato, oppure tutti se nessun
     * album è selezionato.
     */
    private void caricaBrani() {
        Album album = tabellaAlbum.getSelectionModel().getSelectedItem();
        try {
            List<Brano> elenco = libreriaService.trovaTuttiBrani();
            if (album != null) {
                elenco = elenco.stream()
                        .filter(brano -> brano.getAlbum() == album)
                        .collect(Collectors.toList());
            }
            tabellaBrani.setItems(FXCollections.observableArrayList(elenco));
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
           
        }
         tabellaBrani.refresh();
    }

    /**
     * Chiamato quando cambia la selezione nella tabella artisti:
     * aggiorna gli album mostrati e il riquadro dei componenti.
     */
    public void selezionaArtista() {
        caricaAlbum();
        caricaComponenti();
    }

    /**
     * Chiamato quando cambia la selezione nella tabella album:
     * aggiorna i brani mostrati.
     */
    public void selezionaAlbum() {
        caricaBrani();
    }

    // =====================================================================
    // Modifica: riempie il form con i dati presenti
    // =====================================================================

    @FXML
    public void modificaArtista() {
        Artista artista = tabellaArtisti.getSelectionModel().getSelectedItem();
        if (artista == null) {
            mostraErrore("Seleziona l'artista da modificare.");
            return;
        }
        annullaForm();
        artistaInModifica = artista;

        boolean gruppo = artista instanceof ArtistaGruppo;
        comboTipoArtista.setValue(gruppo ? GRUPPO : SOLISTA);
        campoNomeArte.setText(artista.getNomeArte());
        campoBiografia.setText(artista.getBiografia());
        comboGenereArtista.setValue(artista.getGenere());
        if (artista instanceof ArtistaSolista solista) {
            campoNome.setText(solista.getNome());
            campoCognome.setText(solista.getCognome());
        }
        // Tipo, nome e cognome non sono modificabili (nel dominio non hanno setter).
        comboTipoArtista.setDisable(true);
        aggiornaCampiSolista();
    }

    @FXML
    public void modificaAlbum() {
        Album album = tabellaAlbum.getSelectionModel().getSelectedItem();
        if (album == null) {
            mostraErrore("Seleziona l'album da modificare.");
            return;
        }
        annullaForm();
        albumInModifica = album;

        campoTitoloAlbum.setText(album.getTitolo());
        campoAnnoPubblicazione.setText(String.valueOf(album.getAnnoPubblicazione()));
        comboGenereAlbum.setValue(album.getGenere());
        campoCopertina.setText(album.getCopertina());
    }

    @FXML
    public void modificaBrano() {
        Brano brano = tabellaBrani.getSelectionModel().getSelectedItem();
        if (brano == null) {
            mostraErrore("Seleziona il brano da modificare.");
            return;
        }
        annullaForm();
        branoInModifica = brano;

        campoTitoloBrano.setText(brano.getTitolo());
        campoDurataSecondi.setText(String.valueOf(brano.getDurataSecondi()));
        campoTesto.setText(brano.getTesto() == null ? "" : brano.getTesto());
        comboGenereBrano.setValue(brano.getGenere());
    }

    // =====================================================================
    // Salva: inserimento o aggiornamento in base alla scheda selezionata
    // =====================================================================

    @FXML
    public void salvaDaForm() {
        Tab schedaAttiva = tabLibreria.getSelectionModel().getSelectedItem();

        // Come concordato con Samuele: nel try stanno sia la creazione
        // dell'oggetto (il dominio può lanciare IllegalArgumentException)
        // sia la chiamata al service (BusinessException).
        try {
            if (schedaAttiva == tabArtisti) {
                salvaArtista();
            } else if (schedaAttiva == tabAlbum) {
                salvaAlbum();
            } else if (schedaAttiva == tabBrani) {
                salvaBrano();
            }
        } catch (BusinessException | IllegalArgumentException e) {
            mostraErrore(e.getMessage());
        }
    }

    private void salvaArtista() throws BusinessException {
        String nomeArte = campoNomeArte.getText();
        String biografia = campoBiografia.getText();
        GenereMusicale genere = comboGenereArtista.getValue();

        if (artistaInModifica == null) {
            Artista nuovo;
            if (GRUPPO.equals(comboTipoArtista.getValue())) {
                nuovo = new ArtistaGruppo(nomeArte, biografia, genere);
            } else if (SOLISTA.equals(comboTipoArtista.getValue())) {
                nuovo = new ArtistaSolista(nomeArte, campoNome.getText(),
                        campoCognome.getText(), biografia, genere);
            } else {
                throw new IllegalArgumentException("Scegli se l'artista è un solista o un gruppo.");
            }
            libreriaService.aggiungiArtista(nuovo);
        } else {
            libreriaService.aggiornaArtista(artistaInModifica, nomeArte, biografia, genere);
        }

        annullaForm();
        caricaArtisti();
        caricaAlbum();
    }

    private void salvaAlbum() throws BusinessException {
        String titolo = campoTitoloAlbum.getText();
        int anno = leggiIntero(campoAnnoPubblicazione.getText(), "L'anno di pubblicazione");
        GenereMusicale genere = comboGenereAlbum.getValue();
        String copertina = campoCopertina.getText();

        if (albumInModifica == null) {
            // Si passa l'artista selezionato nel catalogo, non una copia.
            Artista artista = tabellaArtisti.getSelectionModel().getSelectedItem();
            if (artista == null) {
                throw new IllegalArgumentException(
                        "Seleziona nella scheda Artisti l'artista a cui appartiene l'album.");
            }
            // Si crea sempre un oggetto nuovo: se il service lo rifiuta,
            // al prossimo Salva non si riusa un oggetto già scollegato.
            Album nuovo = new Album(titolo, anno, genere, copertina, artista);
            libreriaService.aggiungiAlbum(nuovo);
        } else {
            libreriaService.aggiornaAlbum(albumInModifica, titolo, anno, genere, copertina);
        }

        annullaForm();
        caricaAlbum();
        caricaBrani();
    }

    private void salvaBrano() throws BusinessException {
        String titolo = campoTitoloBrano.getText();
        int durata = leggiIntero(campoDurataSecondi.getText(), "La durata");
        String testo = campoTesto.getText(); // vuoto -> null, ci pensa il dominio
        GenereMusicale genere = comboGenereBrano.getValue();

        if (branoInModifica == null) {
            Album album = tabellaAlbum.getSelectionModel().getSelectedItem();
            if (album == null) {
                throw new IllegalArgumentException(
                        "Seleziona nella scheda Album l'album a cui appartiene il brano.");
            }
            Brano nuovo = new Brano(titolo, durata, testo, genere, album);
            libreriaService.aggiungiBrano(nuovo);
        } else {
            libreriaService.aggiornaBrano(branoInModifica, titolo, durata, testo, genere);
        }

        annullaForm();
        caricaBrani();
    }

    /**
     * Converte il testo di un campo numerico. Trasforma l'errore di
     * conversione in un messaggio comprensibile per l'utente.
     */
    private int leggiIntero(String testo, String nomeCampo) {
        try {
            return Integer.parseInt(testo == null ? "" : testo.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nomeCampo + " deve essere un numero intero.");
        }
    }

    // =====================================================================
    // Eliminazione con conferma
    // =====================================================================

    @FXML
    public void confermaEliminazione() {
        Tab schedaAttiva = tabLibreria.getSelectionModel().getSelectedItem();
        try {
            if (schedaAttiva == tabArtisti) {
                Artista artista = tabellaArtisti.getSelectionModel().getSelectedItem();
                if (artista != null && chiediConferma("l'artista \"" + artista.getNomeArte() + "\"")) {
                    libreriaService.eliminaArtista(artista);
                    annullaForm();
                    caricaArtisti();
                    caricaAlbum();
                } else if (artista == null) {
                    mostraErrore("Seleziona l'artista da eliminare.");
                }
            } else if (schedaAttiva == tabAlbum) {
                Album album = tabellaAlbum.getSelectionModel().getSelectedItem();
                if (album != null && chiediConferma("l'album \"" + album.getTitolo() + "\"")) {
                    libreriaService.eliminaAlbum(album);
                    annullaForm();
                    caricaAlbum();
                    caricaBrani();
                } else if (album == null) {
                    mostraErrore("Seleziona l'album da eliminare.");
                }
            } else if (schedaAttiva == tabBrani) {
                Brano brano = tabellaBrani.getSelectionModel().getSelectedItem();
                if (brano != null && chiediConferma("il brano \"" + brano.getTitolo() + "\"")) {
                    libreriaService.eliminaBrano(brano);
                    annullaForm();
                    caricaBrani();
                } else if (brano == null) {
                    mostraErrore("Seleziona il brano da eliminare.");
                }
            }
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
        }
    }

    private boolean chiediConferma(String descrizione) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma eliminazione");
        alert.setHeaderText(null);
        alert.setContentText("Vuoi davvero eliminare " + descrizione + "?");
        Optional<ButtonType> risposta = alert.showAndWait();
        return risposta.isPresent() && risposta.get() == ButtonType.OK;
    }

    // =====================================================================
    // Componenti del gruppo (effetto immediato, fuori da Salva/Annulla)
    // =====================================================================

    @FXML
    public void aggiungiComponenteGruppo() {
        ArtistaGruppo gruppo = gruppoSelezionato();
        if (gruppo == null) {
            mostraErrore("Seleziona un gruppo nella tabella artisti.");
            return;
        }
        Artista componente = comboComponente.getValue();
        if (componente == null) {
            mostraErrore("Scegli il componente da aggiungere.");
            return;
        }
        try {
            libreriaService.aggiungiComponenteGruppo(gruppo, componente);
            labelErrore.setText("");
            caricaComponenti();
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
        }
    }

    @FXML
    public void rimuoviComponenteGruppo() {
        ArtistaGruppo gruppo = gruppoSelezionato();
        if (gruppo == null) {
            mostraErrore("Seleziona un gruppo nella tabella artisti.");
            return;
        }
        Artista componente = listaComponenti.getSelectionModel().getSelectedItem();
        if (componente == null) {
            mostraErrore("Seleziona nella lista il componente da rimuovere.");
            return;
        }
        try {
            libreriaService.rimuoviComponenteGruppo(gruppo, componente);
            labelErrore.setText("");
            caricaComponenti();
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
        }
    }

    private ArtistaGruppo gruppoSelezionato() {
        Artista selezionato = tabellaArtisti.getSelectionModel().getSelectedItem();
        if (selezionato instanceof ArtistaGruppo gruppo) {
            return gruppo;
        }
        return null;
    }

    /**
     * Aggiorna il riquadro dei componenti: è attivo solo se nella tabella
     * è selezionato un gruppo già presente nel catalogo.
     */
    private void caricaComponenti() {
        ArtistaGruppo gruppo = gruppoSelezionato();
        boolean attivo = gruppo != null;
        listaComponenti.setDisable(!attivo);
        comboComponente.setDisable(!attivo);
        comboComponente.setValue(null);

        if (!attivo) {
            listaComponenti.getItems().clear();
            comboComponente.getItems().clear();
            return;
        }
        listaComponenti.setItems(FXCollections.observableArrayList(gruppo.getComponenti()));
        try {
            // Candidati: tutti gli artisti tranne il gruppo stesso e i componenti
            // già presenti. Gli altri controlli (cicli tra gruppi) li fa il service.
            List<Artista> candidati = libreriaService.trovaTuttiArtisti().stream()
                    .filter(artista -> artista != gruppo)
                    .filter(artista -> !gruppo.getComponenti().contains(artista))
                    .collect(Collectors.toList());
            comboComponente.setItems(FXCollections.observableArrayList(candidati));
        } catch (BusinessException e) {
            mostraErrore(e.getMessage());
        }
    }

    // =====================================================================
    // Annulla / Nuovo e messaggi
    // =====================================================================

    /**
     * Svuota tutti i form ed esce dalla modalità modifica.
     * Usato sia dal pulsante Annulla sia dal pulsante Nuovo.
     */
    @FXML
    public void annullaForm() {
        artistaInModifica = null;
        albumInModifica = null;
        branoInModifica = null;

        comboTipoArtista.setDisable(false);
        comboTipoArtista.setValue(null);
        campoNomeArte.clear();
        campoNome.clear();
        campoCognome.clear();
        campoBiografia.clear();
        comboGenereArtista.setValue(null);

        campoTitoloAlbum.clear();
        campoAnnoPubblicazione.clear();
        comboGenereAlbum.setValue(null);
        campoCopertina.clear();

        campoTitoloBrano.clear();
        campoDurataSecondi.clear();
        campoTesto.clear();
        comboGenereBrano.setValue(null);

        labelErrore.setText("");
        aggiornaCampiSolista();
        caricaComponenti();
    }

    /**
     * Nome e cognome si compilano solo per un nuovo solista.
     */
    private void aggiornaCampiSolista() {
        boolean modificabili = artistaInModifica == null
                && SOLISTA.equals(comboTipoArtista.getValue());
        campoNome.setDisable(!modificabili);
        campoCognome.setDisable(!modificabili);
    }

    private void mostraErrore(String messaggio) {
        labelErrore.setText(messaggio);
    }
}
