package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import javafx.util.converter.LocalTimeStringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Enregistrement représentant l'interface de requête :
 * choix des arrêts de départ/arrivée, date et heure de voyage.
 *
 * @author Anas Bergui
 */
public record QueryUI(
        Node rootNode,
        javafx.beans.value.ObservableValue<String> depStop,
        javafx.beans.value.ObservableValue<String> arrStop,
        javafx.beans.value.ObservableValue<LocalDate> dateO,
        javafx.beans.value.ObservableValue<LocalTime> timeO,
        java.util.List<ListView<String>> suggestionLists
) {

    /**
     * Crée le graphe de scène de l'interface de requête, attache la feuille de style,
     * et retourne les observables pour l'utilisateur.
     *
     * @param index l'index des arrêts pour les champs StopField
     * @return une instance de QueryUI
     */
    public static QueryUI create(StopIndex index) {
        return create(index, LocalDate.now());
    }

    /**
     * Crée le graphe de scène de l'interface de requête, attache la feuille de style,
     * et retourne les observables pour l'utilisateur.
     *
     * @param index       l'index des arrêts pour les champs StopField
     * @param initialDate la date avec laquelle initialiser le sélecteur de date (typiquement
     *                    une date couverte par l'horaire chargé, voir Main)
     * @return une instance de QueryUI
     */
    public static QueryUI create(StopIndex index, LocalDate initialDate) {
        // StopField pour départ et arrivée
        StopField dep = StopField.create(index);
        StopField arr = StopField.create(index);

        // Identifiant utilisé pour donner le focus au champ de départ au démarrage (voir Main)
        TextField depTextField = dep.textField();
        depTextField.setId("depStop");
        depTextField.getStyleClass().add("stop-input");
        arr.textField().getStyleClass().add("stop-input");

        // Labels avec espace fine insécable avant les deux-points
        Label lblDep = new Label("Départ\u202F:");
        Label lblArr = new Label("Arrivée\u202F:");

        // Bouton pour échanger les champs
        Button btnSwap = new Button("⇆");
        btnSwap.getStyleClass().add("swap-button");
        btnSwap.setOnAction(e -> {
            String from = dep.textField().getText();
            String to = arr.textField().getText();
            dep.setTo(to);
            arr.setTo(from);
        });

        lblDep.getStyleClass().add("field-label");
        lblArr.getStyleClass().add("field-label");

        // Rangée des arrêts
        HBox stopsRow = new HBox(5,
                lblDep, dep.textField(),
                btnSwap,
                lblArr, arr.textField()
        );
        stopsRow.getStyleClass().add("stops-row");

        // DatePicker pour la date
        DatePicker datePicker = new DatePicker(initialDate);
        datePicker.setId("date");
        datePicker.getStyleClass().add("query-input");
        Label lblDate = new Label("Date\u202F:");
        lblDate.getStyleClass().add("field-label");

        // TextField pour l'heure avec TextFormatter
        Label lblTime = new Label("Heure\u202F:");
        lblTime.getStyleClass().add("field-label");
        TextField timeField = new TextField();
        timeField.setId("time");
        timeField.getStyleClass().add("query-input");
        // Formats : affichage toujours HH:mm, parsing tolérant H:mm
        DateTimeFormatter display = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter parse = DateTimeFormatter.ofPattern("H:mm");
        StringConverter<LocalTime> converter = new LocalTimeStringConverter(display, parse);
        TextFormatter<LocalTime> timeFormatter = new TextFormatter<>(converter, LocalTime.now().withSecond(0).withNano(0));
        timeField.setTextFormatter(timeFormatter);

        // Garder le champ actif mais observer les changements de l'arrêt d'arrivée
        arr.stop().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isBlank() && timeField.getText().isBlank()) {
                timeFormatter.setValue(LocalTime.now().withSecond(0).withNano(0));
            }
        });

        timeField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.isBlank()) {
                try {
                    LocalTime parsedTime = LocalTime.parse(newText, display);
                    timeFormatter.setValue(parsedTime);
                } catch (Exception e) {
                    // Handle parsing exception if needed
                }
            }
        });

        HBox timeRow = new HBox(5,
                lblDate, datePicker,
                lblTime, timeField
        );
        timeRow.getStyleClass().add("time-row");

        // Conteneur principal
        VBox root = new VBox(10, stopsRow, timeRow);
        root.getStyleClass().add("query-root");

        // Attacher la feuille de style query.css via le classpath
        java.net.URL cssUrl = QueryUI.class.getResource("/query.css");
        if (cssUrl != null) {
            root.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Erreur lors du chargement du CSS: ressource /query.css introuvable sur le classpath");
        }

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        datePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? dateFormatter.format(date) : "";
            }


            @Override
            public LocalDate fromString(String string) {
                return string != null && !string.isEmpty() ? LocalDate.parse(string, dateFormatter) : null;
            }
        });

        return new QueryUI(
                root,
                dep.stop(),
                arr.stop(),
                datePicker.valueProperty(),
                timeFormatter.valueProperty(),
                java.util.List.of(dep.suggestionsList(), arr.suggestionsList())
        );
    }
}
