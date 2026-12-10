package com.univaqSound.controller;

/**
 * Contratto comune a tutti i controller delle viste.
 *
 * Il ViewDispatcher, dopo aver caricato un FXML, chiama initializeData
 * per passare al controller i dati da mostrare (ad esempio l'oggetto
 * da visualizzare o modificare).
 *
 * Come nel progetto MyUnivaqJavaFX del professore, il metodo è di default:
 * i controller che non ricevono dati non sono obbligati a implementarlo.
 *
 * @param <T> tipo dei dati che il controller riceve
 */
public interface DataInitializable<T> {

    default void initializeData(T dati) {

    }
}
