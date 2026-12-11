package com.univaqSound.view;

import javafx.scene.Parent;
import com.univaqSound.controller.DataInitializable;

public class View<T> {

    private Parent vista;
    private DataInitializable<T> controller;

    public View(Parent vista, DataInitializable<T> controller) {
        this.vista = vista;
        this.controller = controller;
    }

    public Parent getVista() {
        return vista;
    }

    public DataInitializable<T> getController() {
        return controller;
    }
}