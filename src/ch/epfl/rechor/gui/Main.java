package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyExtractor;
import ch.epfl.rechor.journey.Profile;
import ch.epfl.rechor.journey.Router;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Classe principale de l'application ReCHor.
 * Cette classe intègre tous les composants de l'interface graphique
 * et gère les interactions entre eux.
 *
 * @author Anas Bergui
 */
public final class
Main extends Application {
    // Cache pour éviter de recalculer les profils déjà calculés
    private final Map<String, Profile> profileCache = new HashMap<>();
    // Valeur observable contenant la liste des voyages
    private ObservableValue<List<Journey>> journeysO;

    /**
     * Trouve l'identifiant de la station correspondant au nom donné.
     *
     * @param timeTable l'horaire contenant les stations
     * @param name      le nom de la station à rechercher
     * @return l'identifiant de la station
     * @throws IllegalArgumentException si la station n'existe pas
     */
    private static int stationId(TimeTable timeTable, String name) {
        var stations = timeTable.stations();
        for (var i = 0; i < stations.size(); i++)
            if (stations.name(i).equals(name))
                return i;
        throw new IllegalArgumentException("Station not found: " + name);
    }

    /**
     * Point d'entrée de l'application.
     *
     * @param args les arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Chargement de l'horaire
        TimeTable timeTable = FileTimeTable.in(Path.of("timetable"));

        // Construction de l'index des arrêts
        List<String> stationNames = new java.util.ArrayList<>();
        Map<String, String> alternateNames = new HashMap<>();

        // Chargement des noms de stations
        for (int i = 0; i < timeTable.stations().size(); i++) {
            stationNames.add(timeTable.stations().name(i));
        }

        // Chargement des noms alternatifs
        for (int i = 0; i < timeTable.stationAliases().size(); i++) {
            String alias = timeTable.stationAliases().alias(i);
            String station = timeTable.stationAliases().stationName(i);
            alternateNames.put(alias, station);
        }

        StopIndex stopIndex = new StopIndex(stationNames, alternateNames);

        // Création des différentes parties de l'interface
        QueryUI queryUI = QueryUI.create(stopIndex);

        // Liaison pour la création de voyages
        Router router = new Router(timeTable);

        // Création de la liste de voyages observable
        journeysO = Bindings.createObjectBinding(
                () -> {
                    String depStopName = queryUI.depStop().getValue();
                    String arrStopName = queryUI.arrStop().getValue();
                    LocalDate date = queryUI.dateO().getValue();
                    LocalTime time = queryUI.timeO().getValue();


                    if (depStopName == null || depStopName.isBlank() ||
                            arrStopName == null || arrStopName.isBlank() ||
                            date == null || time == null)
                        return List.of();

                    try {
                        // Recherche des identifiants de stations
                        int depStationId = stationId(timeTable, depStopName);
                        int arrStationId = stationId(timeTable, arrStopName);

                        // Clé de cache pour le profil
                        String cacheKey = date + "_" + arrStationId;

                        // Récupération ou calcul du profil
                        Profile profile;
                        if (profileCache.containsKey(cacheKey)) {
                            profile = profileCache.get(cacheKey);
                        } else {
                            profile = router.profile(date, arrStationId);
                            profileCache.put(cacheKey, profile);
                        }

                        // Extraction des voyages
                        List<Journey> allJourneys = JourneyExtractor.journeys(profile, depStationId);

                        // Filtrage par heure de départ
                        List<Journey> filteredJourneys = allJourneys.stream()
                                .filter(j -> !j.depTime().toLocalTime().isBefore(time))
                                .collect(Collectors.toList());

                        return filteredJourneys;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return List.of();
                    }
                },
                queryUI.depStop(), queryUI.arrStop(), queryUI.dateO(), queryUI.timeO()
        );

        // Création des vues des voyages
        SummaryUI summaryUI = SummaryUI.create(journeysO, queryUI.timeO());
        DetailUI detailUI = DetailUI.create(summaryUI.selectedJourneyO());

        // Mise en place de la scène
        Node queryNode = queryUI.rootNode();
        Node summaryNode = summaryUI.rootNode();
        Node detailNode = detailUI.rootNode();

        // Layout de l'application avec les trois composants
        BorderPane leftPane = new BorderPane();
        leftPane.setTop(queryNode);
        leftPane.setCenter(summaryNode);

        BorderPane mainPane = new BorderPane();
        mainPane.setLeft(leftPane);
        mainPane.setCenter(detailNode);

        // Configuration du style
        VBox root = new VBox(mainPane);
        root.setPadding(new Insets(10));

        // Configuration de la scène et de la fenêtre
        Scene scene = new Scene(root, 1024, 768);

        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.setTitle("ReCHor");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Donner le focus au champ de l'arrêt de départ après l'affichage de l'UI
        Platform.runLater(() -> {
            // Utiliser une méthode alternative pour obtenir le focus sur le champ de départ
            try {

                // Option 1: Chercher dans la racine directement
                Node rootNode = queryUI.rootNode();
                if (rootNode instanceof Parent parent) {
                }

                // Option 2: Utiliser le selecteur CSS
                Node depStopNode = scene.getRoot().lookup("#depStop");
                if (depStopNode != null) {
                    depStopNode.requestFocus();
                } else {
                    // Essayons de donner le focus au premier TextField trouvé
                    Node anyTextField = scene.getRoot().lookup("TextField");
                    if (anyTextField != null) {
                        anyTextField.requestFocus();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
} 