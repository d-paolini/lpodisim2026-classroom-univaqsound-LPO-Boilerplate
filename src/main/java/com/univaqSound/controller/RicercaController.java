package com.univaqSound.controller;

import java.net.URL;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Predicate;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.Filtri;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.PlayerService;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.business.RicercaService;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.GenereMusicale;
import com.univaqSound.domain.Playlist;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
    /**
 * Gestisce la schermata di ricerca dei brani.
 * Raccoglie i criteri dal form, mostra i risultati e delega ai servizi
 * la ricerca, l'ordinamento e l'aggiunta dei brani alle playlist.
 */
public class RicercaController implements Initializable, DataInitializable<Object> {

    @FXML private TextField campoRicerca;
    @FXML private ComboBox<GenereMusicale> comboGenere;
    @FXML private TextField campoAnnoDa;
    @FXML private TextField campoAnnoA;
    @FXML private TextField campoDurataMax;
    @FXML private ComboBox<String> comboFiltroRapido;
    @FXML private ComboBox<String> comboOrdinamento;

    @FXML private TableView<Brano> tabellaRisultati;
    @FXML private TableColumn<Brano, String> colonnaTitoloRisultato;
    @FXML private TableColumn<Brano, String> colonnaArtistaRisultato;
    @FXML private TableColumn<Brano, String> colonnaAlbumRisultato;
    @FXML private TableColumn<Brano, Integer> colonnaAnnoRisultato;
    @FXML private TableColumn<Brano, GenereMusicale> colonnaGenereRisultato;
    @FXML private TableColumn<Brano, Integer> colonnaDurataRisultato;
    @FXML private Label labelNumeroRisultati;
    @FXML private ComboBox<Playlist> comboPlaylist;
    @FXML private Label labelErrore;

    private final RicercaService ricercaService;
    private final PlaylistService playlistService;
    private final PlayerService playerService;
    private final Map<String, Predicate<Brano>> filtriRapidi = Filtri.disponibili();
    private final Map<String, Comparator<Brano>> ordinamenti = Filtri.ordinamenti();

    public RicercaController() {
        MusicaBusinessFactory factory = MusicaBusinessFactory.getInstance();
        ricercaService = factory.getRicercaService();
        playlistService = factory.getPlaylistService();
        playerService = factory.getPlayerService();
    }

    @Override
    public void initialize(URL url, ResourceBundle risorse) {
        configuraColonne();
        comboGenere.getItems().setAll(GenereMusicale.values());
        comboFiltroRapido.getItems().setAll(filtriRapidi.keySet());
        comboOrdinamento.getItems().setAll(ordinamenti.keySet());
    }

    // Il ViewDispatcher chiama questo metodo dopo il caricamento dell'FXML.
    // All'apertura mostriamo il catalogo e ricarichiamo le playlist disponibili.
    @Override
    public void initializeData(Object dati) {
        cerca();
        try {
            comboPlaylist.getItems().setAll(playlistService.trovaTutte());
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    private void configuraColonne() {
        colonnaTitoloRisultato.setCellValueFactory(riga ->
            new ReadOnlyStringWrapper(riga.getValue().getTitolo()));
        colonnaArtistaRisultato.setCellValueFactory(riga -> {
            Album album = riga.getValue().getAlbum();
            String nome = album == null || album.getArtista() == null
                ? "" : album.getArtista().getNomeArte();
            return new ReadOnlyStringWrapper(nome);
        });
        colonnaAlbumRisultato.setCellValueFactory(riga -> {
            Album album = riga.getValue().getAlbum();
            return new ReadOnlyStringWrapper(album == null ? "" : album.getTitolo());
        });
        colonnaAnnoRisultato.setCellValueFactory(riga -> {
            Album album = riga.getValue().getAlbum();
            return new ReadOnlyObjectWrapper<>(album == null ? null : album.getAnnoPubblicazione());
        });
        colonnaGenereRisultato.setCellValueFactory(riga ->
            new ReadOnlyObjectWrapper<>(riga.getValue().getGenere()));
        colonnaDurataRisultato.setCellValueFactory(riga ->
            new ReadOnlyObjectWrapper<>(riga.getValue().getDurataSecondi()));

        for (TableColumn<Brano, ?> colonna : tabellaRisultati.getColumns()) {
            colonna.setSortable(false);
        }
    }

    @FXML
    private void cerca() {
        labelErrore.setText("");
        try {
            Predicate<Brano> filtro = creaFiltro();
            List<Brano> risultati = ricercaService.cercaBrani(campoRicerca.getText(), filtro);
            Comparator<Brano> criterio = ordinamenti.get(comboOrdinamento.getValue());
            if (criterio != null) {
                risultati = ricercaService.ordinaBrani(risultati, criterio);
            }
            mostraRisultati(risultati);
        } catch (BusinessException | IllegalArgumentException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    private Predicate<Brano> creaFiltro() {
        Integer da = leggiValore(campoAnnoDa.getText(), "Anno da");
        Integer a = leggiValore(campoAnnoA.getText(), "Anno a");
        Integer durataMax = leggiValore(campoDurataMax.getText(), "Durata massima");
        // Con and() il brano deve soddisfare tutti i filtri attivi.
        // I campi vuoti lasciano libero il relativo criterio.
        Predicate<Brano> filtro = Filtri.perGenere(comboGenere.getValue())
            .and(Filtri.perAnno(da, a));

        if (durataMax != null) {
            filtro = filtro.and(Filtri.durataMassima(durataMax));
        }

        Predicate<Brano> rapido = filtriRapidi.get(comboFiltroRapido.getValue());
        if (rapido != null) {
            filtro = filtro.and(rapido);
        }
        return filtro;
    }

    private Integer leggiValore(String testo, String nomeCampo) {
        // Un campo vuoto restituisce null, quindi il limite resta facoltativo.
        // Il valore 0 viene conservato come limite esplicito.
        if (testo == null || testo.isBlank()) {
            return null;
        }
        String messaggio = nomeCampo + " richiede un numero intero maggiore o uguale a zero.";
        int valore;
        try {
            valore = Integer.parseInt(testo.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(messaggio, e);
        }
        if (valore < 0) {
            throw new IllegalArgumentException(messaggio);
        }
        return valore;
    }

    private void mostraRisultati(List<Brano> risultati) {
        tabellaRisultati.getSelectionModel().clearSelection();
        tabellaRisultati.getItems().setAll(risultati);
        int numero = risultati.size();
        labelNumeroRisultati.setText(numero == 1 ? "1 brano trovato" : numero + " brani trovati");
    }

    @FXML
    private void ordinaRisultati() {
        Comparator<Brano> criterio = ordinamenti.get(comboOrdinamento.getValue());
        if (criterio == null) {
            return;
        }
        Brano selezionato = tabellaRisultati.getSelectionModel().getSelectedItem();
        try {
            List<Brano> ordinati = ricercaService.ordinaBrani(tabellaRisultati.getItems(), criterio);
            mostraRisultati(ordinati);
            if (selezionato != null) {
                tabellaRisultati.getSelectionModel().select(selezionato);
            }
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void azzeraFiltri() {
        campoRicerca.clear();
        campoAnnoDa.clear();
        campoAnnoA.clear();
        campoDurataMax.clear();
        comboGenere.setValue(null);
        comboFiltroRapido.setValue(null);
        comboOrdinamento.setValue(null);
        cerca();
    }

    @FXML
    private void aggiungiAPlaylist() {
        labelErrore.setText("");
        Brano brano = tabellaRisultati.getSelectionModel().getSelectedItem();
        Playlist playlist = comboPlaylist.getValue();
        if (brano == null || playlist == null) {
            labelErrore.setText("Seleziona un brano e una playlist.");
            return;
        }
        try {
            // Passiamo al servizio la stessa istanza di Brano presente nel catalogo.
            // Il servizio verifica che il brano possa essere aggiunto alla playlist.
            playlistService.aggiungiBrano(playlist, brano);
            mostraAvviso("Brano aggiunto", "Il brano è stato aggiunto a " + playlist.getNome() + ".");
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void riproduciSelezione() {
        labelErrore.setText("");
        Brano brano = tabellaRisultati.getSelectionModel().getSelectedItem();
        if (brano == null) {
            labelErrore.setText("Seleziona un brano da riprodurre.");
            return;
        }
        try {
            PlayerController player = LayoutController.getPlayerController();
            if (player == null) {
                labelErrore.setText("Player non disponibile.");
                return;
            }
            playerService.avvia(brano);
            player.avviaAggiornamento();
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    private void mostraAvviso(String titolo, String testo) {
        Alert avviso = new Alert(Alert.AlertType.INFORMATION);
        avviso.setHeaderText(titolo);
        avviso.setContentText(testo);
        avviso.showAndWait();
    }
}
