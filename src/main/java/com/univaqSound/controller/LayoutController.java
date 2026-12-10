package com.univaqSound.controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.univaqSound.view.ViewDispatcher;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Controller di layout.fxml: la cornice fissa dell'applicazione
 * (menu a sinistra, area messaggi). Il centro viene riempito
 * dal ViewDispatcher con renderView.
 */
public class LayoutController implements Initializable, DataInitializable<Object> {

    @FXML
    private VBox menuBar;

    @FXML
    private Label labelMessaggio;

    private List<MenuElement> menu;

    private ViewDispatcher dispatcher;

    public LayoutController() {
        dispatcher = ViewDispatcher.getInstance();

        // Sprint 1: solo la Libreria. Una voce verso un FXML che non esiste
        // ancora farebbe chiudere l'applicazione, quindi le altre voci
        // (Playlist, Ricerca, Statistiche) si aggiungono negli sprint successivi.
        menu = new ArrayList<>();
        menu.add(new MenuElement("Libreria", "libreria"));
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        for (MenuElement elemento : menu) {
            menuBar.getChildren().add(creaPulsante(elemento));
        }
    }

    /**
     * Mostra al centro del layout la vista indicata (nome del file FXML).
     */
    public void mostraVista(String nome) {
        dispatcher.renderView(nome, null);
    }

    /**
     * Mostra un messaggio di stato nella barra del layout
     * (es. esito di salvataggio e caricamento dei dati).
     */
    public void mostraMessaggio(String testo) {
        labelMessaggio.setText(testo);
    }

    private Button creaPulsante(MenuElement elemento) {
        Button pulsante = new Button(elemento.getNome());
        pulsante.setPrefWidth(180);
        pulsante.setOnAction(evento -> mostraVista(elemento.getVista()));
        return pulsante;
    }
}
