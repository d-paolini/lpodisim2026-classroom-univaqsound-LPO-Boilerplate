package com.univaqSound.controller;

import java.net.URL;
import java.util.ResourceBundle;

import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.StatisticheService;
import com.univaqSound.domain.Artista;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.VoceCronologia;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

public class StatisticheController
        implements Initializable, DataInitializable<Object> {

    @FXML
    private Label labelTempoTotale;

    @FXML
    private ListView<Brano> listaTopBrani;

    @FXML
    private ListView<Artista> listaTopArtisti;

    @FXML
    private ListView<VoceCronologia> listaCronologia;

    @FXML
    private ListView<Brano> listaSuggerimenti;

    @FXML
    private Button btnAggiorna;

    @FXML
    private Label labelErrore;

    private final StatisticheService statisticheService;

    public StatisticheController() {
        MusicaBusinessFactory factory =
                MusicaBusinessFactory.getInstance();

        statisticheService = factory.getStatisticheService();
    }

    @Override
    public void initialize(URL url, ResourceBundle risorse) {
        btnAggiorna.setOnAction(evento -> aggiorna());

        configuraListaTopBrani();
        configuraListaTopArtisti();
        configuraListaCronologia();
        configuraListaSuggerimenti();
    }

    @Override
    public void initializeData(Object dati) {
        aggiorna();
    }

    public void aggiorna() {
        labelErrore.setText("");

        listaTopBrani.getItems().setAll(
                statisticheService.topBrani(10)
        );

        listaTopArtisti.getItems().setAll(
                statisticheService.topArtisti()
        );

        listaCronologia.getItems().setAll(
                statisticheService.getCronologia()
        );

        listaSuggerimenti.getItems().setAll(
                statisticheService.suggerisciBrani()
        );

        labelTempoTotale.setText(
                statisticheService.tempoTotaleSecondi() + " secondi"
        );
    }

    private void configuraListaTopBrani() {
        listaTopBrani.setCellFactory(lista -> new ListCell<Brano>() {

            @Override
            protected void updateItem(Brano brano, boolean vuota) {
                super.updateItem(brano, vuota);

                if (vuota || brano == null) {
                    setText(null);
                } else {
                    setText(brano.getTitolo() + " - "
                            + statisticheService.contaAscolti(brano)
                            + " ascolti");
                }
            }
        });
    }

    private void configuraListaTopArtisti() {
        listaTopArtisti.setCellFactory(lista -> new ListCell<Artista>() {

            @Override
            protected void updateItem(Artista artista, boolean vuota) {
                super.updateItem(artista, vuota);

                if (vuota || artista == null) {
                    setText(null);
                } else {
                    setText(artista.getNomeArte());
                }
            }
        });
    }

    private void configuraListaCronologia() {
        listaCronologia.setCellFactory(lista -> new ListCell<VoceCronologia>() {

            @Override
            protected void updateItem(VoceCronologia voce, boolean vuota) {
                super.updateItem(voce, vuota);

                if (vuota || voce == null) {
                    setText(null);

                } else if (voce.getBrano() == null) {
                    setText("Brano eliminato - "
                            + voce.getIstante() + " - "
                            + voce.getDurataEffettivaSecondi()
                            + " secondi");

                } else {
                    setText(voce.getBrano().getTitolo() + " - "
                            + voce.getIstante() + " - "
                            + voce.getDurataEffettivaSecondi()
                            + " secondi");
                }
            }
        });
    }

    private void configuraListaSuggerimenti() {
        listaSuggerimenti.setCellFactory(lista -> new ListCell<Brano>() {

            @Override
            protected void updateItem(Brano brano, boolean vuota) {
                super.updateItem(brano, vuota);

                if (vuota || brano == null) {
                    setText(null);

                } else if (brano.getAlbum() != null
                        && brano.getAlbum().getArtista() != null) {

                    setText(brano.getTitolo() + " - "
                            + brano.getAlbum().getArtista().getNomeArte());

                } else {
                    setText(brano.getTitolo());
                }
            }
        });
    }
}