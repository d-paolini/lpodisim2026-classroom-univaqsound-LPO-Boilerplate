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

    @FXML
    private PlayerController playerController;

    private static LayoutController instance;

    private List<MenuElement> menu;

    private ViewDispatcher dispatcher;
    
    public LayoutController() {
        dispatcher = ViewDispatcher.getInstance();

        // Il secondo argomento è il nome del file FXML senza estensione.
        menu = new ArrayList<>();
        menu.add(new MenuElement("Libreria", "libreria"));
        menu.add(new MenuElement("Playlist", "playlist"));
        menu.add(new MenuElement("Ricerca", "ricerca"));
        menu.add(new MenuElement("Statistiche", "statistiche"));
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        instance = this;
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

    public static PlayerController getPlayerController() {
        if (instance == null) {
            return null;
        }
        return instance.playerController;
    }

    private Button creaPulsante(MenuElement elemento) {
        Button pulsante = new Button(elemento.getNome());
        pulsante.setPrefWidth(180);
        pulsante.setOnAction(evento -> mostraVista(elemento.getVista()));
        return pulsante;
    }
}
