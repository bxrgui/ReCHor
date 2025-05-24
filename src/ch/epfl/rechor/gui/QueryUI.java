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
        javafx.beans.value.ObservableValue<LocalTime> timeO
) {

    /**
     * Crée le graphe de scène de l'interface de requête, attache la feuille de style,
     * et retourne les observables pour l'utilisateur.
     *
     * @param index l'index des arrêts pour les champs StopField
     * @return une instance de QueryUI
     */
    public static QueryUI create(StopIndex index) {
        // StopField pour départ et arrivée
        StopField dep = StopField.create(index);
        StopField arr = StopField.create(index);

        // Ajouter l'ID depStop au TextField de départ - vérifier que c'est bien appliqué
        TextField depTextField = dep.textField();
        depTextField.setId("depStop");
        System.out.println("ID du champ de départ défini: " + depTextField.getId());

        // Labels avec espace fine insécable avant les deux-points
        Label lblDep = new Label("Départ\u202F:");
        Label lblArr = new Label("Arrivée\u202F:");

        // Bouton pour échanger les champs
        Button btnSwap = new Button("⇆");
        btnSwap.setOnAction(e -> {
            String from = dep.textField().getText();
            String to = arr.textField().getText();
            dep.setTo(to);
            arr.setTo(from);
        });

        // Rangée des arrêts
        HBox stopsRow = new HBox(5,
                lblDep, dep.textField(),
                btnSwap,
                lblArr, arr.textField()
        );

        // DatePicker pour la date
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setId("date");
        Label lblDate = new Label("Date\u202F:");

        // TextField pour l'heure avec TextFormatter
        Label lblTime = new Label("Heure\u202F:");
        TextField timeField = new TextField();
        timeField.setId("time");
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

        // Conteneur principal
        VBox root = new VBox(10, stopsRow, timeRow);

        // Attacher la feuille de style query.css - Utilisation d'un chemin direct
        try {
            String cssPath = "file:resources/query.css";
            root.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du CSS: " + e.getMessage());
            e.printStackTrace();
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
                timeFormatter.valueProperty()
        );
    }
}
