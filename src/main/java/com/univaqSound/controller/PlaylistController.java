package com.univaqSound.controller;

import java.net.URL;
import java.util.ResourceBundle;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.PlayerService;
import com.univaqSound.business.PlaylistService;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.Playlist;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class PlaylistController implements Initializable, DataInitializable<Object> {

    @FXML private TableView<Playlist> tabellaPlaylist;
    @FXML private TableColumn<Playlist, String> colonnaNomePlaylist;
    @FXML private TableColumn<Playlist, Integer> colonnaNumeroBrani;
    @FXML private TableColumn<Playlist, String> colonnaDurataPlaylist;
    @FXML private TextField campoNomePlaylist;
    @FXML private TextArea campoDescrizionePlaylist;

    @FXML private Label labelNomePlaylist;
    @FXML private Label labelDurataTotale;
    @FXML private TableView<Brano> tabellaBraniPlaylist;
    @FXML private TableColumn<Brano, Integer> colonnaPosizione;
    @FXML private TableColumn<Brano, String> colonnaTitoloBranoPlaylist;
    @FXML private TableColumn<Brano, String> colonnaArtistaBranoPlaylist;
    @FXML private TableColumn<Brano, String> colonnaDurataBranoPlaylist;
    @FXML private ComboBox<Brano> comboBranoDaAggiungere;
    @FXML private Label labelErrore;

    private final PlaylistService playlistService;
    private final PlayerService playerService;
    private final LibreriaService libreriaService;

    public PlaylistController() {
        MusicaBusinessFactory factory = MusicaBusinessFactory.getInstance();
        playlistService = factory.getPlaylistService();
        playerService = factory.getPlayerService();
        libreriaService = factory.getLibreriaService();
    }

    @Override
    public void initialize(URL url, ResourceBundle risorse) {
        configuraColonne();
        tabellaPlaylist.getSelectionModel().selectedItemProperty().addListener(
            (osservato, precedente, selezionata) -> mostraPlaylist(selezionata)
        );
        annullaForm();
    }

    @Override
    public void initializeData(Object dati) {
        try {
            tabellaPlaylist.getItems().setAll(playlistService.trovaTutte());
            comboBranoDaAggiungere.getItems().setAll(libreriaService.trovaTuttiBrani());
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    private void configuraColonne() {
        colonnaNomePlaylist.setCellValueFactory(riga ->
            new ReadOnlyStringWrapper(riga.getValue().getNome()));
        colonnaNumeroBrani.setCellValueFactory(riga ->
            new ReadOnlyObjectWrapper<>(riga.getValue().getBrani().size()));
        colonnaDurataPlaylist.setCellValueFactory(riga ->
            new ReadOnlyStringWrapper(formatoDurata(riga.getValue().getDurataTotale())));
        colonnaDurataPlaylist.setSortable(false);

        colonnaPosizione.setCellValueFactory(riga -> new ReadOnlyObjectWrapper<>(
            tabellaBraniPlaylist.getItems().indexOf(riga.getValue()) + 1));
        colonnaTitoloBranoPlaylist.setCellValueFactory(riga ->
            new ReadOnlyStringWrapper(riga.getValue().getTitolo()));
        colonnaArtistaBranoPlaylist.setCellValueFactory(riga -> {
            Album album = riga.getValue().getAlbum();
            String nome = album == null || album.getArtista() == null
                ? "" : album.getArtista().getNomeArte();
            return new ReadOnlyStringWrapper(nome);
        });
        colonnaDurataBranoPlaylist.setCellValueFactory(riga ->
            new ReadOnlyStringWrapper(formatoDurata(riga.getValue().getDurataSecondi())));

        for (TableColumn<Brano, ?> colonna : tabellaBraniPlaylist.getColumns()) {
            colonna.setSortable(false);
        }
    }

    private void mostraPlaylist(Playlist playlist) {
        campoNomePlaylist.setText(playlist == null ? "" : playlist.getNome());
        campoDescrizionePlaylist.setText(playlist == null ? "" : playlist.getDescrizione());
        comboBranoDaAggiungere.setValue(null);
        aggiornaDettaglio(playlist);
        labelErrore.setText("");
    }

    private void aggiornaDettaglio(Playlist playlist) {
        tabellaBraniPlaylist.getSelectionModel().clearSelection();
        if (playlist == null) {
            tabellaBraniPlaylist.getItems().clear();
            labelNomePlaylist.setText("Seleziona una playlist");
            labelDurataTotale.setText("");
        } else {
            tabellaBraniPlaylist.getItems().setAll(playlist.getBrani());
            labelNomePlaylist.setText(playlist.getNome());
            labelDurataTotale.setText("Durata totale: " + formatoDurata(playlist.getDurataTotale()));
        }
        tabellaPlaylist.refresh();
    }

    private String formatoDurata(int secondi) {
        return (secondi / 60) + " min " + (secondi % 60) + " s";
    }

    private Playlist playlistSelezionata() {
        Playlist playlist = tabellaPlaylist.getSelectionModel().getSelectedItem();
        labelErrore.setText(playlist == null ? "Seleziona una playlist." : "");
        return playlist;
    }

    @FXML
    private void creaPlaylist() {
        try {
            Playlist nuova = playlistService.creaPlaylist(
                campoNomePlaylist.getText(), campoDescrizionePlaylist.getText());
            tabellaPlaylist.getItems().add(nuova);
            tabellaPlaylist.getSelectionModel().select(nuova);
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void modificaPlaylist() {
        Playlist playlist = playlistSelezionata();
        if (playlist == null) {
            return;
        }
        try {
            playlistService.aggiornaPlaylist(
                playlist, campoNomePlaylist.getText(), campoDescrizionePlaylist.getText());
            mostraPlaylist(playlist);
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void annullaForm() {
        tabellaPlaylist.getSelectionModel().clearSelection();
        mostraPlaylist(null);
    }

    @FXML
    private void eliminaPlaylist() {
        Playlist playlist = playlistSelezionata();
        if (playlist == null) {
            return;
        }
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setHeaderText("Elimina playlist");
        conferma.setContentText("Vuoi eliminare la playlist \"" + playlist.getNome() + "\"?");
        if (conferma.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            playlistService.eliminaPlaylist(playlist);
            tabellaPlaylist.getItems().remove(playlist);
            annullaForm();
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void aggiungiBrano() {
        Playlist playlist = playlistSelezionata();
        if (playlist == null) {
            return;
        }
        Brano brano = comboBranoDaAggiungere.getValue();
        if (brano == null) {
            labelErrore.setText("Scegli un brano del catalogo.");
            return;
        }
        try {
            playlistService.aggiungiBrano(playlist, brano);
            aggiornaDettaglio(playlist);
            tabellaBraniPlaylist.getSelectionModel().select(brano);
            comboBranoDaAggiungere.setValue(null);
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void rimuoviBrano() {
        Playlist playlist = playlistSelezionata();
        if (playlist == null) {
            return;
        }
        Brano brano = tabellaBraniPlaylist.getSelectionModel().getSelectedItem();
        if (brano == null) {
            labelErrore.setText("Seleziona un brano della playlist.");
            return;
        }
        try {
            playlistService.rimuoviBrano(playlist, brano);
            aggiornaDettaglio(playlist);
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void spostaBranoSu() {
        spostaBrano(-1);
    }

    @FXML
    private void spostaBranoGiu() {
        spostaBrano(1);
    }

    private void spostaBrano(int direzione) {
        Playlist playlist = playlistSelezionata();
        if (playlist == null) {
            return;
        }
        int da = tabellaBraniPlaylist.getSelectionModel().getSelectedIndex();
        if (da < 0) {
            labelErrore.setText("Seleziona un brano della playlist.");
            return;
        }
        int a = da + direzione;
        if (a < 0 || a >= tabellaBraniPlaylist.getItems().size()) {
            return;
        }
        try {
            playlistService.spostaBrano(playlist, da, a);
            aggiornaDettaglio(playlist);
            tabellaBraniPlaylist.getSelectionModel().select(a);
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }

    @FXML
    private void riproduciPlaylist() {
        Playlist playlist = playlistSelezionata();
        if (playlist == null) {
            return;
        }
        try {
            PlayerController player = LayoutController.getPlayerController();
            if (player == null) {
                labelErrore.setText("Player non disponibile.");
                return;
            }
            playerService.avvia(playlist);
            player.avviaAggiornamento();
        } catch (BusinessException e) {
            labelErrore.setText(e.getMessage());
        }
    }
}
