package com.univaqSound.controller;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import com.univaqSound.business.BusinessException;
import com.univaqSound.business.MusicaBusinessFactory;
import com.univaqSound.business.PlayerService;
import com.univaqSound.domain.Album;
import com.univaqSound.domain.Brano;
import com.univaqSound.domain.ModalitaRepeat;
import com.univaqSound.domain.StatoPlayer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

public class PlayerController implements Initializable {

    @FXML
    private ImageView immagineCopertina;

    @FXML
    private Label labelTitolo;

    @FXML
    private Label labelArtista;

    @FXML
    private Label labelAlbum;

    @FXML
    private Label labelStato;

    @FXML
    private Button btnIndietro;

    @FXML
    private Button btnPlay;

    @FXML
    private Button btnPausa;

    @FXML
    private Button btnStop;

    @FXML
    private Button btnAvanti;

    @FXML
    private Label labelTempoCorrente;

    @FXML
    private ProgressBar barraAvanzamento;

    @FXML
    private Label labelDurataTotale;

    @FXML
    private ToggleButton btnShuffle;

    @FXML
    private Button btnRepeat;

    @FXML
    private ListView<Brano> listaCoda;

    private PlayerService playerService;
    private Timeline timeline;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        playerService = MusicaBusinessFactory.getInstance().getPlayerService();

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            try {
                playerService.avanzaTempo(1);
                aggiornaGrafica();
            } catch (BusinessException ex) {
                timeline.stop();
                labelStato.setText(ex.getMessage());
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);

        btnPlay.setOnAction(e -> gestisciPlay());
        btnPausa.setOnAction(e -> gestisciPausa());
        btnStop.setOnAction(e -> gestisciStop());
        btnAvanti.setOnAction(e -> gestisciAvanti());
        btnIndietro.setOnAction(e -> gestisciIndietro());
        btnShuffle.setOnAction(e -> gestisciShuffle());
        btnRepeat.setOnAction(e -> gestisciRepeat());

        aggiornaGrafica();
    }

    public void avviaAggiornamento() {
        timeline.playFromStart();
        aggiornaGrafica();
    }

    private void gestisciPlay() {
        try {
            playerService.play();
            timeline.play();
            aggiornaGrafica();
        } catch (BusinessException e) {
            labelStato.setText(e.getMessage());
        }
    }

    private void gestisciPausa() {
        try {
            playerService.pausa();
            timeline.pause();
            aggiornaGrafica();
        } catch (BusinessException e) {
            labelStato.setText(e.getMessage());
        }
    }

    private void gestisciStop() {
        try {
            playerService.stop();
            timeline.stop();
            aggiornaGrafica();
        } catch (BusinessException e) {
            labelStato.setText(e.getMessage());
        }
    }

    private void gestisciAvanti() {
        try {
            playerService.avanti();
            aggiornaGrafica();
        } catch (BusinessException e) {
            labelStato.setText(e.getMessage());
        }
    }

    private void gestisciIndietro() {
        try {
            playerService.indietro();
            aggiornaGrafica();
        } catch (BusinessException e) {
            labelStato.setText(e.getMessage());
        }
    }

    private void gestisciShuffle() {
        try {
            playerService.impostaShuffle(btnShuffle.isSelected());
            aggiornaGrafica();
        } catch (BusinessException e) {
            btnShuffle.setSelected(playerService.isShuffle());
            labelStato.setText(e.getMessage());
        }
    }

    private void gestisciRepeat() {
        try {
            ModalitaRepeat prossima = switch (playerService.getModalitaRepeat()) {
                case NESSUNA -> ModalitaRepeat.SINGOLO_BRANO;
                case SINGOLO_BRANO -> ModalitaRepeat.INTERA_CODA;
                case INTERA_CODA -> ModalitaRepeat.NESSUNA;
            };
            playerService.impostaRepeat(prossima);
            aggiornaGrafica();
        } catch (BusinessException e) {
            labelStato.setText(e.getMessage());
        }
    }

    public void aggiornaGrafica() {
        Optional<Brano> branoOpt = playerService.getBranoCorrente();
        StatoPlayer stato = playerService.getStato();

        if (branoOpt.isPresent()) {
            Brano brano = branoOpt.get();
            labelTitolo.setText(brano.getTitolo());

            Album album = brano.getAlbum();
            if (album != null && album.getArtista() != null) {
                labelArtista.setText(album.getArtista().getNomeArte());
            } else {
                labelArtista.setText("—");
            }

            if (album != null) {
                labelAlbum.setText(album.getTitolo());
            } else {
                labelAlbum.setText("—");
            }

            int posizione = playerService.getPosizioneSecondi();
            int durata = brano.getDurataSecondi();

            labelTempoCorrente.setText(formattaTempo(posizione));
            labelDurataTotale.setText(formattaTempo(durata));
            if (durata > 0) {
                barraAvanzamento.setProgress((double) posizione / durata);
            } else {
                barraAvanzamento.setProgress(0.0);
            }

            btnIndietro.setDisable(false);
            btnAvanti.setDisable(false);
            btnStop.setDisable(stato == StatoPlayer.FERMO);
            btnPlay.setDisable(stato == StatoPlayer.IN_RIPRODUZIONE);
            btnPausa.setDisable(stato != StatoPlayer.IN_RIPRODUZIONE);
        } else {
            labelTitolo.setText("Nessun brano");
            labelArtista.setText("—");
            labelAlbum.setText("—");
            labelTempoCorrente.setText("00:00");
            labelDurataTotale.setText("00:00");
            barraAvanzamento.setProgress(0.0);

            btnIndietro.setDisable(true);
            btnPlay.setDisable(true);
            btnPausa.setDisable(true);
            btnStop.setDisable(true);
            btnAvanti.setDisable(true);
        }

        if (stato == StatoPlayer.IN_RIPRODUZIONE) {
            labelStato.setText("In riproduzione");
            timeline.play();
        } else if (stato == StatoPlayer.IN_PAUSA) {
            labelStato.setText("In pausa");
            timeline.pause();
        } else {
            labelStato.setText("Fermo");
            timeline.stop();
        }

        btnShuffle.setSelected(playerService.isShuffle());
        ModalitaRepeat repeat = playerService.getModalitaRepeat();
        btnRepeat.setText("Repeat: " + repeat.toString());

        List<Brano> coda = playerService.getBraniInCoda();
        listaCoda.getItems().setAll(coda);
    }

    private String formattaTempo(int secondiTotali) {
        int minuti = secondiTotali / 60;
        int secondi = secondiTotali % 60;
        return String.format("%02d:%02d", minuti, secondi);
    }
}