package com.univaqSound;

import javafx.application.Application;
import javafx.stage.Stage;
import com.univaqSound.view.ViewDispatcher;

public class UnivaqSoundApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        ViewDispatcher.getInstance().avvia(stage);
    }
}