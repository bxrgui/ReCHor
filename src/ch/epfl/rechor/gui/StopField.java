package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Point2D;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Popup;

import java.util.List;

/**
 * Enregistrement combinant un champ textuel et une fenêtre de suggestions
 * permettant de choisir un arrêt de transport public.
 *
 * @author Anas Bergui
 */
public record StopField(TextField textField, ObservableValue<String> stop, ListView<String> suggestionsList) {

    /**
     * Crée et configure un StopField lié à l'index des arrêts fourni.
     *
     * @param index l'index des arrêts à utiliser pour les recherches
     * @return une nouvelle instance de StopField
     */
    public static StopField create(StopIndex index) {
        TextField tf = new TextField();
        tf.setPromptText("Saisir un arrêt");
        StringProperty selection = new SimpleStringProperty("");

        // Liste de résultats sous forme de ListView
        ListView<String> listView = new ListView<>();
        listView.setFocusTraversable(false);
        listView.setMaxHeight(240);
        listView.getStyleClass().add("suggestions-list");
        java.net.URL suggestionsCssUrl = StopField.class.getResource("/query.css");
        if (suggestionsCssUrl != null) {
            listView.getStylesheets().add(suggestionsCssUrl.toExternalForm());
        }

        // Popup contenant les suggestions
        Popup popup = new Popup();
        popup.setAutoHide(false);
        popup.setHideOnEscape(false);
        popup.getContent().add(listView);

        // Mise à jour des résultats lors de la saisie
        tf.textProperty().addListener((obs, oldValue, newValue) -> {
            List<String> results = index.stopsMatching(newValue, 30);
            listView.getItems().setAll(results);
            listView.getSelectionModel().selectFirst();
            if (tf.isFocused()) {
                Point2D pos = tf.localToScreen(0, tf.getHeight());
                popup.show(tf, pos.getX(), pos.getY());
            }
        });

        // Mise à jour de la position du popup si la taille ou la position change
        tf.boundsInLocalProperty().addListener((obs, oldVal, newVal) -> {
            if (popup.isShowing()) {
                Point2D pos = tf.localToScreen(0, tf.getHeight());
                popup.setX(pos.getX());
                popup.setY(pos.getY());
            }
        });

        // Navigation clavier dans la liste des suggestions
        tf.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            if ((e.getCode() == KeyCode.UP || e.getCode() == KeyCode.DOWN)
                    && !listView.getItems().isEmpty()) {
                int currentIndex = listView.getSelectionModel().getSelectedIndex();
                if (e.getCode() == KeyCode.UP) {
                    // Vérifier qu'on n'est pas déjà tout en haut
                    if (currentIndex > 0) {
                        listView.getSelectionModel().selectPrevious();
                        listView.scrollTo(listView.getSelectionModel().getSelectedIndex());
                    }
                } else {
                    // Vérifier qu'on n'est pas déjà tout en bas
                    if (currentIndex < listView.getItems().size() - 1) {
                        listView.getSelectionModel().selectNext();
                        listView.scrollTo(listView.getSelectionModel().getSelectedIndex());
                    }
                }
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER && !listView.getItems().isEmpty()) {
                String sel = listView.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    tf.setText(sel);
                    selection.set(sel);
                    popup.hide();
                    tf.getParent().requestFocus();
                }
                e.consume();
            } else if (e.getCode() == KeyCode.TAB && !listView.getItems().isEmpty()) {
                String sel = listView.getSelectionModel().getSelectedItem();
                if (sel != null) {
                    tf.setText(sel);
                    selection.set(sel);
                    popup.hide();
                }
            }
        });

        // Sélection d'un arrêt par clic
        listView.setOnMouseClicked(e -> {
            String sel = listView.getSelectionModel().getSelectedItem();
            if (sel != null) {
                // Défiler jusqu'à l'élément sélectionné
                listView.scrollTo(listView.getSelectionModel().getSelectedIndex());
                tf.setText(sel);
                selection.set(sel);
                popup.hide();
                tf.getParent().requestFocus();
            }
        });

        // Gestion de l'affichage/caché du popup au changement de focus
        tf.focusedProperty().addListener((obs, oldVal, isFocused) -> {
            if (isFocused) {
                Point2D pos = tf.localToScreen(0, tf.getHeight());
                popup.show(tf, pos.getX(), pos.getY());
                List<String> results = index.stopsMatching(tf.getText(), 30);
                listView.getItems().setAll(results);
                listView.getSelectionModel().selectFirst();
            } else {
                popup.hide();
                String sel = listView.getSelectionModel().getSelectedItem();

                // Mise à jour uniquement si une sélection valide existe
                if (sel != null && !sel.isBlank()) {
                    tf.setText(sel);
                    selection.set(sel);
                } else {
                    // Si pas de sélection valide, vider le champ et l'observable
                    tf.setText("");
                    selection.set("");
                }
            }
        });

        return new StopField(tf, selection, listView);
    }

    /**
     * Définit le nom de l'arrêt associé à ce champ.
     *
     * @param stopName nom de l'arrêt à associer
     */
    public void setTo(String stopName) {
        textField.setText(stopName);
        ((StringProperty) stop).set(stopName);
    }
}
