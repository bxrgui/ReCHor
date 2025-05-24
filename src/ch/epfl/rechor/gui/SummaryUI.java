package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Journey.Leg;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Enregistrement représentant l'interface utilisateur de résumé :
 * affichage des trajets disponibles et sélection d'un trajet.
 *
 * @param rootNode         le nœud racine de l'interface graphique
 * @param selectedJourneyO l'observable du trajet sélectionné
 * @author Anas Bergui
 */
public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {

    /**
     * Crée une instance de SummaryUI avec les trajets et l'heure de départ observables.
     *
     * @param journeysO l'observable contenant la liste des trajets
     * @param depTimeO  l'observable contenant l'heure de départ
     * @return une instance de SummaryUI
     */
    public static SummaryUI create(ObservableValue<List<Journey>> journeysO,
                                   ObservableValue<LocalTime> depTimeO) {

        ListView<Journey> list = new ListView<>();
        list.setCellFactory(v -> new JourneyCell());

        /*  CSS  */
        try {
            String css = Paths.get("resources", "summary.css").toUri().toString();
            list.getStylesheets().add(css);
        } catch (Exception e) {
            System.err.println("CSS load error: " + e.getMessage());
        }

        /* Listener for when the journey list itself changes */
        journeysO.addListener((obsJourneys, oldJourneys, newJourneys) -> {
            list.getItems().setAll(newJourneys == null ? List.of() : newJourneys);
            // After items are set, try to select the closest one using the current departure time.
            Platform.runLater(() -> {
                if (depTimeO != null && depTimeO.getValue() != null) {
                    selectClosest(list, depTimeO.getValue());
                } else if (!list.getItems().isEmpty()) {
                    // Fallback if time is unexpectedly null but list is not empty
                    // For example, select the first journey:
                    // list.getSelectionModel().selectFirst();
                    // list.scrollTo(0);
                }
            });
        });

        // Handle initial state if journeysO already has a value when SummaryUI is created.
        // The listener above will handle subsequent changes.
        if (journeysO.getValue() != null) {
            list.getItems().setAll(journeysO.getValue());
            Platform.runLater(() -> {
                if (depTimeO != null && depTimeO.getValue() != null) {
                    selectClosest(list, depTimeO.getValue());
                } else if (!list.getItems().isEmpty()){
                    // list.getSelectionModel().selectFirst();
                    // list.scrollTo(0);
                }
            });
        }

        /* The depTimeO.addListener that previously called selectClosest is removed.
           Changes in depTimeO will trigger journeysO re-evaluation,
           and the journeysO.addListener above will handle the selection. */

        /* Garder l'élément sélectionné centré lors du défilement manuel */
        list.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                Platform.runLater(() -> {
                    int index = newVal.intValue();
                    list.scrollTo(Math.max(0, index - 3));
                });
            }
        });

        BorderPane root = new BorderPane(list);
        return new SummaryUI(root, list.getSelectionModel().selectedItemProperty());
    }

    /*─────────────────────────  FACTORY  ──────────────────────────────*/

    /* util */
    private static void selectClosest(ListView<Journey> list, LocalTime target) {
        if (target == null || list.getItems().isEmpty()) return;

        // Trouver l'index de l'élément à sélectionner
        int indexToSelect = -1;
        for (int i = 0; i < list.getItems().size(); i++) {
            if (!list.getItems().get(i).depTime().toLocalTime().isBefore(target)) {
                indexToSelect = i;
                break;
            }
        }
        if (indexToSelect == -1) {
            indexToSelect = list.getItems().size() - 1;
        }

        // Sélectionner l'élément
        final int finalIndex = indexToSelect;
        Platform.runLater(() -> {
            list.getSelectionModel().select(finalIndex);
            list.scrollTo(finalIndex);

            // Assurer que l'élément est visible en le centrant
            list.scrollTo(Math.max(0, finalIndex - 3));
        });
    }

    /*─────────────────────────  CELLULE LISTVIEW  ───────────────────────*/
    private static class JourneyCell extends ListCell<Journey> {

        /*---------- Composants ----------*/
        private final ImageView vehicleIcon = new ImageView();
        private final Label lineLabel = new Label();
        private final Label departureLabel = new Label();
        private final Pane timelinePane;
        private final Label arrivalLabel = new Label();
        private final Label durationLabel = new Label();
        private final VBox root;
        private final Line baseTimeline;  // Ligne de base permanente

        JourneyCell() {

            /* Icône véhicule */
            vehicleIcon.setFitWidth(20);
            vehicleIcon.setFitHeight(20);

            /* Timeline de base */
            baseTimeline = new Line();
            baseTimeline.getStyleClass().add("timeline-base");

            /* Timeline Pane */
            timelinePane = new Pane() {
                @Override
                protected void layoutChildren() {
                    super.layoutChildren();
                    double w = getWidth();
                    double h = getHeight();
                    double midY = h / 2.0;
                    double margin = 5.0;

                    // Positionnement de la ligne de base
                    baseTimeline.setStartX(margin);
                    baseTimeline.setEndX(w - margin);
                    baseTimeline.setStartY(midY);
                    baseTimeline.setEndY(midY);

                    // Positionnement des cercles
                    for (Node child : getChildren()) {
                        if (child instanceof Circle c) {
                            Double rel = (Double) c.getUserData();
                            if (rel != null) {
                                double usable = w - 2 * margin;
                                c.setCenterX(margin + rel * usable);
                                c.setCenterY(midY);
                            }
                        }
                    }
                }
            };

            // Configuration du Pane
            timelinePane.setMinHeight(20);  // Hauteur minimale pour visibilité
            timelinePane.setPrefSize(0, 0);
            timelinePane.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(timelinePane, Priority.ALWAYS);

            // Ajout de la ligne de base au Pane
            timelinePane.getChildren().add(baseTimeline);

            /* Layout haut : icône + ligne */
            HBox topBox = new HBox(5, vehicleIcon, lineLabel);
            topBox.setAlignment(Pos.CENTER_LEFT);

            /* Layout milieu : heures + timeline */
            VBox leftTimeBox = new VBox(departureLabel);
            leftTimeBox.setAlignment(Pos.CENTER);
            VBox rightTimeBox = new VBox(arrivalLabel);
            rightTimeBox.setAlignment(Pos.CENTER);
            HBox centerBox = new HBox(5, leftTimeBox, timelinePane, rightTimeBox);
            centerBox.setAlignment(Pos.CENTER_LEFT);

            /* Layout bas : durée */
            HBox bottomBox = new HBox(durationLabel);
            bottomBox.setAlignment(Pos.CENTER);

            root = new VBox(5, topBox, centerBox, bottomBox);
            root.setAlignment(Pos.CENTER_LEFT);

            /*---------- Style CSS ----------*/
            root.getStyleClass().addAll("journey", "route");
            timelinePane.getStyleClass().add("timeline");

            lineLabel.getStyleClass().add("line-label");
            departureLabel.getStyleClass().add("departure");
            arrivalLabel.getStyleClass().add("time-label");
            durationLabel.getStyleClass().add("duration");
        }

        /*---------- Forcer le texte noir quand sélectionné ----------*/
        @Override
        public void updateSelected(boolean selected) {
            super.updateSelected(selected);   // garde le fond bleu par défaut
            Color txt = Color.BLACK;
            lineLabel.setTextFill(txt);
            departureLabel.setTextFill(txt);
            arrivalLabel.setTextFill(txt);
            durationLabel.setTextFill(txt);
        }

        /*---------- Remplissage de la cellule ----------*/
        @Override
        protected void updateItem(Journey journey, boolean empty) {
            super.updateItem(journey, empty);

            if (empty || journey == null) {
                setGraphic(null);
                return;
            }

            /* ---- Ligne & véhicule ---- */
            journey.legs().stream()
                    .filter(l -> l instanceof Leg.Transport)
                    .map(l -> (Leg.Transport) l)
                    .findFirst()
                    .ifPresent(t -> {
                        vehicleIcon.setImage(VehicleIcons.iconFor(t.vehicle()));
                        String dest = t.destination().toLowerCase().contains("gare")
                                ? t.destination() : t.destination() + ", gare";
                        lineLabel.setText(t.route().toLowerCase() + " Direction " + dest);
                    });

            /* ---- Heures & durée ---- */
            departureLabel.setText(FormatterFr.formatTime(journey.depTime()));
            arrivalLabel.setText(FormatterFr.formatTime(journey.arrTime()));
            durationLabel.setText(FormatterFr.formatDuration(journey.duration()));

            /* ---- Timeline ---- */
            // Nettoyer uniquement les cercles, pas la ligne de base
            timelinePane.getChildren().removeIf(node -> node instanceof Circle);

            LocalDateTime start = journey.depTime();
            long totalMinutes = Duration.between(start, journey.arrTime()).toMinutes();

            // Cercle départ
            Circle dep = new Circle(5);
            dep.setUserData(0.0);
            dep.getStyleClass().add("dep-arr");
            timelinePane.getChildren().add(dep);

            // Transferts
            Leg.Transport last = null;
            for (Leg leg : journey.legs()) {
                if (leg instanceof Leg.Transport t) {
                    if (last != null) {
                        double rel = (double) Duration.between(start, leg.depTime()).toMinutes() / totalMinutes;
                        Circle tr = new Circle(3);
                        tr.setUserData(rel);
                        tr.getStyleClass().add("transfer");
                        timelinePane.getChildren().add(tr);
                    }
                    last = t;
                }
            }

            // Cercle arrivée
            Circle arr = new Circle(5);
            arr.setUserData(1.0);
            arr.getStyleClass().add("dep-arr");
            timelinePane.getChildren().add(arr);

            setGraphic(root);
            timelinePane.requestLayout();  // Force le recalcul du layout
        }
    }
}
