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
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Classe principale de l'application ReCHor.
 * Cette classe intègre tous les composants de l'interface graphique
 * et gère les interactions entre eux.
 *
 * @author Anas Bergui
 */
public final class Main extends Application {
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

    /**
     * Choisit la date à laquelle pré-remplir le sélecteur de date au démarrage, en se basant
     * sur les sous-dossiers (nommés AAAA-MM-JJ) réellement présents dans le répertoire de
     * l'horaire, plutôt que sur la date du jour : celle-ci peut tomber hors de la plage de
     * données disponible et faire échouer silencieusement toute recherche par défaut.
     * Retourne la date du milieu de la plage disponible, ou {@link LocalDate#now()} si aucune
     * date n'est trouvée.
     *
     * @param timetableDirectory le répertoire de l'horaire à scanner
     * @return une date couverte par l'horaire, ou la date du jour si le répertoire est vide
     *         ou illisible
     */
    private static LocalDate defaultQueryDate(Path timetableDirectory) {
        try (Stream<Path> entries = Files.list(timetableDirectory)) {
            List<LocalDate> availableDates = entries
                    .filter(Files::isDirectory)
                    .map(p -> p.getFileName().toString())
                    .flatMap(name -> {
                        try {
                            return Stream.of(LocalDate.parse(name));
                        } catch (DateTimeParseException e) {
                            return Stream.empty();
                        }
                    })
                    .sorted()
                    .toList();
            return availableDates.isEmpty()
                    ? LocalDate.now()
                    : availableDates.get(availableDates.size() / 2);
        } catch (IOException e) {
            return LocalDate.now();
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Chargement de l'horaire
        Path timetableDirectory = Path.of("timetable");
        TimeTable timeTable = FileTimeTable.in(timetableDirectory);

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
        QueryUI queryUI = QueryUI.create(stopIndex, defaultQueryDate(timetableDirectory));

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

                        return allJourneys;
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
        leftPane.setPrefWidth(380);

        BorderPane mainPane = new BorderPane();
        mainPane.setLeft(leftPane);
        mainPane.setCenter(detailNode);

        // Bouton de bascule thème clair/sombre
        Button themeToggle = new Button("🌙");
        HBox topBar = new HBox(themeToggle);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(4, 8, 4, 8));

        // Configuration du style
        VBox root = new VBox(topBar, mainPane);
        root.setPadding(new Insets(0));

        // Racines auxquelles les feuilles de style query/summary/detail sont attachées :
        // il faut les basculer individuellement (et pas seulement au niveau de la Scene)
        // car en CSS JavaFX, les feuilles de style posées sur un Parent (ici les racines
        // de QueryUI/SummaryUI/DetailUI) l'emportent sur celles posées sur la Scene.
        List<Parent> themableRoots = List.of((Parent) queryNode, (Parent) summaryNode, (Parent) detailNode);
        List<ListView<String>> suggestionLists = queryUI.suggestionLists();
        boolean[] darkMode = {false};
        Runnable applyTheme = () -> {
            boolean dark = darkMode[0];
            String lightBg = dark ? "#1C1C1E" : "#f4f6f8";
            String mainBg = dark ? "#121214" : "#ffffff";
            leftPane.setStyle("-fx-background-color: " + lightBg + ";");
            mainPane.setStyle("-fx-background-color: " + mainBg + ";");
            root.setStyle("-fx-background-color: " + lightBg + ";");
            themeToggle.setText(dark ? "☀" : "🌙");

            for (Parent themableRoot : themableRoots) {
                themableRoot.getStylesheets().removeAll(
                        Main.class.getResource("/query.css").toExternalForm(),
                        Main.class.getResource("/summary.css").toExternalForm(),
                        Main.class.getResource("/detail.css").toExternalForm(),
                        Main.class.getResource("/theme-dark.css").toExternalForm()
                );
            }
            for (ListView<String> suggestionsList : suggestionLists) {
                suggestionsList.getStylesheets().removeAll(
                        Main.class.getResource("/query.css").toExternalForm(),
                        Main.class.getResource("/theme-dark.css").toExternalForm()
                );
            }

            if (dark) {
                String darkUrl = Main.class.getResource("/theme-dark.css").toExternalForm();
                for (Parent themableRoot : themableRoots) {
                    themableRoot.getStylesheets().add(darkUrl);
                }
                for (ListView<String> suggestionsList : suggestionLists) {
                    suggestionsList.getStylesheets().add(darkUrl);
                }
            } else {
                themableRoots.get(0).getStylesheets().add(Main.class.getResource("/query.css").toExternalForm());
                themableRoots.get(1).getStylesheets().add(Main.class.getResource("/summary.css").toExternalForm());
                themableRoots.get(2).getStylesheets().add(Main.class.getResource("/detail.css").toExternalForm());
                for (ListView<String> suggestionsList : suggestionLists) {
                    suggestionsList.getStylesheets().add(Main.class.getResource("/query.css").toExternalForm());
                }
            }
        };
        themeToggle.setOnAction(e -> {
            darkMode[0] = !darkMode[0];
            applyTheme.run();
        });
        applyTheme.run();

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