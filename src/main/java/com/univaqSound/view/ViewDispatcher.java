package com.univaqSound.view;

import java.io.IOException;

import com.univaqSound.controller.DataInitializable;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class ViewDispatcher {

    private static final String RESOURCE_BASE = "/viste/";
    private static final String FXML_SUFFIX = ".fxml";

    private static ViewDispatcher instance = new ViewDispatcher();

    private Stage stage;
    private BorderPane layout;

    private ViewDispatcher() {
    }

    public static ViewDispatcher getInstance() {
        return instance;
    }

    public void avvia(Stage stage) {
        this.stage = stage;

        try {
            View<Void> view = caricaVista("layout");

            layout = (BorderPane) view.getVista();

            view.getController().initializeData(null);

            Scene scene = new Scene(layout);

            stage.setTitle("UnivaqSound");
            stage.setScene(scene);
            stage.setMaximized(true);
            stage.show();

            renderView("libreria", null);

        } catch (ViewException e) {
            renderError(e);
        }
    }

    public <T> void renderView(String nome, T dati) {
        try {
            View<T> view = caricaVista(nome);

            view.getController().initializeData(dati);

            layout.setCenter(view.getVista());

        } catch (ViewException e) {
            renderError(e);
        }
    }

    private <T> View<T> caricaVista(String nome) throws ViewException {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(RESOURCE_BASE + nome + FXML_SUFFIX)
            );

            if (loader.getLocation() == null) {
                throw new ViewException("Vista non trovata: " + nome);
            }

            Parent vista = loader.load();

            DataInitializable<T> controller = loader.getController();

            if (controller == null) {
                throw new ViewException("Controller non trovato: " + nome);
            }

            return new View<>(vista, controller);

        } catch (IOException e) {
            throw new ViewException("Errore nel caricamento della vista", e);
        }
    }
//Il metodo renderError() serve semplicemente a comunicare all'utente che si è verificato un errore durante il caricamento di una schermata.

    private void renderError(ViewException e) {
        e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}