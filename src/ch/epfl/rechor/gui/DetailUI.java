package ch.epfl.rechor.gui;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;
import ch.epfl.rechor.journey.JourneyIcalConverter;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;


/**
 * Interface représentant l'interface utilisateur détaillée pour afficher les informations d'un voyage.
 * Fournit une méthode pour obtenir la racine de l'interface graphique.
 *
 * @author Eliot Gugler
 */
public record DetailUI(Node rootNode) {
    /**
     * Crée le graphe de scène et retourne une instance de DetailUI contenant une référence à sa racine.
     * Cette méthode permet de construire et d'initialiser l'interface graphique pour afficher les détails
     * d'un voyage sélectionné, en fonction des données fournies par {observableValue}.
     *
     * @param observableValue L'objet ObservableValue contenant les informations du voyage à afficher.
     * @return Une instance de DetailUI avec la racine de l'interface graphique.
     */
    static DetailUI create(ObservableValue<Journey> observableValue) {
        // Racine à laquelle on lie la feuille CSS
        StackPane root = new StackPane();
        java.net.URL cssUrl = DetailUI.class.getResource("/detail.css");
        if (cssUrl != null) {
            root.getStylesheets().add(cssUrl.toExternalForm());
        }
        root.setId("detail");

        // VBox pour "Aucun voyage"
        Text noJourneyText = new Text("Aucun voyage");
        noJourneyText.getStyleClass().add("no-journey-text");
        VBox noJourneyBox = new VBox(noJourneyText);
        noJourneyBox.setId("no-journey");
        noJourneyBox.setAlignment(Pos.CENTER);

        // Pane pour les lignes rouges
        Pane annotationsPane = new Pane();
        annotationsPane.setId("annotations");

        // GridPane pour les trajets
        GridPane legsGrid = new GridPane();
        legsGrid.setId("legs");

        // StackPane groupant la Pane et le GridPane
        StackPane legsAnnotations = new StackPane(annotationsPane, legsGrid);

        // Carte intégrée (Leaflet + tuiles OpenStreetMap) affichant le tracé du voyage
        WebView mapView = new WebView();
        mapView.setPrefHeight(260);
        mapView.getStyleClass().add("map-view");
        // Relaie dans la console Java les erreurs JS et les échecs de chargement de tuiles
        // (utile pour diagnostiquer un rendu cassé du moteur WebKit embarqué de WebView).
        mapView.getEngine().setOnError(event -> System.out.println("[map-js-error] " + event.getMessage()));
        mapView.getEngine().setOnAlert(event -> System.out.println("[map-js] " + event.getData()));

        // HBox pour les boutons "Carte" et "Calendrier"
        HBox button = new HBox(10);
        button.setId("buttons");
        Button mapButton = new Button("Carte (plein écran)");
        Button calendirerButton = new Button("Calendrier");
        mapButton.getStyleClass().add("action-button");
        calendirerButton.getStyleClass().add("action-button");
        button.getChildren().addAll(mapButton, calendirerButton);
        button.setAlignment(Pos.CENTER);
        button.setPadding(new Insets(10));

        // VBox principale groupant les boutons, la carte et les trajets, avec les lignes rouges
        VBox contentVBox = new VBox(legsAnnotations, mapView, button);
        contentVBox.getStyleClass().add("detail-content");
        VBox.setVgrow(legsAnnotations, Priority.ALWAYS);

        // ScrollPane pour défiler
        ScrollPane scrollPane = new ScrollPane(new StackPane(contentVBox));
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("detail-scroll");

        // StackPane regroupant l'affichage "Aucun voyage" et le reste dans le ScrollPane
        root.getChildren().addAll(scrollPane, noJourneyBox);

        // Change la visibilité en fonction de si un voyage est sélectionné ou non
        noJourneyBox.setVisible(observableValue.getValue() == null);
        scrollPane.setVisible(observableValue.getValue() != null);

        // Initialise les boutons "Carte" et "Calendrier"
        mapButton.setOnAction(e -> {
            try {
                openURL(observableValue.getValue());
            } catch (IOException | URISyntaxException ex) {
                throw new RuntimeException(ex);
            }
        });
        calendirerButton.setOnAction(e -> saveFile(observableValue.getValue()));

        // Initialise l'affichage une première fois
        if (observableValue.getValue() != null) {
            journeyGrid(legsGrid, annotationsPane, observableValue.getValue());
        }
        mapView.getEngine().loadContent(JourneyMapHtml.build(observableValue.getValue()));

        // Met à jour lors d'un changement de trajet sélectionné
        observableValue.addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                journeyGrid(legsGrid, annotationsPane, newVal);
                mapView.getEngine().loadContent(JourneyMapHtml.build(newVal));
                mapButton.setOnAction(e -> {
                    try {
                        openURL(observableValue.getValue());
                    } catch (IOException | URISyntaxException ex) {
                        throw new RuntimeException(ex);
                    }
                });
                calendirerButton.setOnAction(e -> saveFile(observableValue.getValue()));
                noJourneyBox.setVisible(newVal == null);
                scrollPane.setVisible(newVal != null);
            }
        });

        return new DetailUI(root);
    }

    /**
     * Crée une grille affichant les différentes étapes du voyage, y compris les informations sur les trajets,
     * les arrêts, les horaires et les annotations visuelles.
     * <p>
     * Cette méthode prend en charge l'ajout des informations relatives à chaque segment du voyage
     * dans un GridPane, et met à jour un Pane pour afficher des annotations visuelles comme des lignes
     * reliant les différents arrêts de transport.
     *
     * @param legsGrid        Le GridPane dans lequel les informations des différentes étapes du voyage sont ajoutées.
     * @param annotationsPane Le Pane qui contient les annotations visuelles, telles que les lignes reliant les arrêts.
     * @param journey         Le voyage dont les étapes et les informations doivent être affichées dans la grille.
     */
    private static void journeyGrid(GridPane legsGrid, Pane annotationsPane, Journey journey) {
        // Nettoyer les conteneurs avant d'ajouter les nouveaux éléments
        annotationsPane.getChildren().clear();
        legsGrid.getChildren().clear();  // Ajout de cette ligne pour nettoyer la grille

        int ligne = 0;
        ArrayList<Circle> circles = new ArrayList<>();

        // On itère à travers les moyens de transport dans le voyage
        for (Leg leg : journey.legs()) {

            // On ajoute le texte du déplacement à pied
            if (leg instanceof Journey.Leg.Foot foot) {
                Text text = new Text(FormatterFr.formatLeg(foot));
                text.getStyleClass().add("foot-leg");
                GridPane.setColumnSpan(text, 2);
                GridPane.setConstraints(text, 2, ligne);
                legsGrid.getChildren().add(text);
                ligne++;
            }

            // On ajoute le texte du déplacement en transport
            else if (leg instanceof Journey.Leg.Transport transport) {

                // Texte pour le temps de départ, la station et la voie de départ
                Text depTime = new Text(FormatterFr.formatTime(transport.depTime()));
                Text depStop = new Text(transport.depStop().name());
                Text depPlatform = new Text(FormatterFr.formatPlatformName(transport.depStop()));

                // Attribue des styles selon la feuille CSS
                depTime.getStyleClass().add("departure");
                depStop.getStyleClass().add("stop-name");
                depPlatform.getStyleClass().add("platform-info");

                // Cercle pour annotations
                Circle depCircle = new Circle(3, Color.BLACK);

                // Ajout des éléments aux bonnes lignes et dans les 4 colonnes
                GridPane.setConstraints(depTime, 0, ligne);
                GridPane.setConstraints(depCircle, 1, ligne);
                GridPane.setConstraints(depStop, 2, ligne);
                GridPane.setConstraints(depPlatform, 3, ligne);
                legsGrid.getChildren().addAll(depTime, depCircle, depStop, depPlatform);

                // Image pour les véhicules
                ImageView image = new ImageView(VehicleIcons.iconFor(transport.vehicle()));
                image.setFitWidth(31);
                image.setFitHeight(31);

                // Destination finale du transport
                Text destination = new Text(FormatterFr.formatRouteDestination(transport));
                destination.getStyleClass().add("leg-destination");

                // On ajoute l'image et la destination plus bas pour respecter la mise en page
                GridPane.setConstraints(image, 0, ligne + 1);
                GridPane.setColumnSpan(destination, 2);
                GridPane.setConstraints(destination, 2, ligne + 1);
                legsGrid.getChildren().addAll(image, destination);

                // S'il y a des arrêts intermédiaires, on ajoute un élément dépliant pour afficher les arrêts intermédiaires
                if (!transport.intermediateStops().isEmpty()) {
                    TitledPane stopsPane = stopPane(transport);
                    GridPane.setColumnSpan(stopsPane, 2);
                    GridPane.setConstraints(stopsPane, 2, ligne + 2);
                    legsGrid.getChildren().add(stopsPane);
                    GridPane.setRowSpan(image, 2);
                    ligne += 3;
                } else {
                    // S'il n'y en a pas, on laisse juste vide
                    ligne += 2;
                }

                // Texte pour le temps d'arrivée, la station et la voie d'arrivée
                Text arrTime = new Text(FormatterFr.formatTime(transport.arrTime()));
                Text arrStop = new Text(transport.arrStop().name());
                Text arrPlatform = new Text(FormatterFr.formatPlatformName(transport.arrStop()));
                arrTime.getStyleClass().add("departure");
                arrStop.getStyleClass().add("stop-name");
                arrPlatform.getStyleClass().add("platform-info");
                Circle arrCircle = new Circle(3, Color.BLACK);

                // Ajout des éléments aux bonnes lignes et dans les 4 colonnes
                GridPane.setConstraints(arrTime, 0, ligne);
                GridPane.setConstraints(arrCircle, 1, ligne);
                GridPane.setConstraints(arrStop, 2, ligne);
                GridPane.setConstraints(arrPlatform, 3, ligne);
                legsGrid.getChildren().addAll(arrTime, arrCircle, arrStop, arrPlatform);

                // Garde en mémoire tous les cercles noirs pour les lignes d'annotations
                circles.add(arrCircle);
                circles.add(depCircle);
                ligne++;
            }
        }

        // Itère à travers tous les cercles
        for (int i = 0; i < circles.size(); i += 2) {
            Circle c1 = circles.get(i);
            Circle c2 = circles.get(i + 1);
            Line line = new Line();
            line.setStroke(Color.RED);
            line.setStrokeWidth(2);

            // Élément pour mettre à jour les lignes lorsque les cercles noirs sont déplacés par les éléments dépliants
            Runnable updateLine = () -> {
                Point2D pos1 = c1.localToScene(c1.getCenterX(), c1.getCenterY());
                Point2D pos2 = c2.localToScene(c2.getCenterX(), c2.getCenterY());

                Point2D PanePos1 = annotationsPane.sceneToLocal(pos1);
                Point2D PanePos2 = annotationsPane.sceneToLocal(pos2);

                line.setStartX(PanePos1.getX());
                line.setStartY(PanePos1.getY());
                line.setEndX(PanePos2.getX());
                line.setEndY(PanePos2.getY());
            };

            // Met à jour la ligne à chaque changement de position
            ChangeListener<Object> listener = (obs, o, n) -> updateLine.run();
            c1.boundsInParentProperty().addListener(listener);
            c2.boundsInParentProperty().addListener(listener);
            c1.layoutYProperty().addListener(listener);
            c2.layoutYProperty().addListener(listener);

            // Initialise les lignes rouges
            Platform.runLater(updateLine);

            annotationsPane.getChildren().add(line);
        }
    }

    /**
     * Crée un élément dépliable affichant les arrêts intermédiaires d'un trajet en transport.
     * L'élément dépliable permet de visualiser les informations concernant chaque arrêt intermédiaire,
     * notamment les heures de départ et d'arrivée, ainsi que le nom de la station correspondante.
     * <p>
     * Un titre est ajouté à l'élément dépliable indiquant le nombre d'arrêts intermédiaires et la durée totale du trajet.
     *
     * @param transport Le trajet en transport contenant les arrêts intermédiaires.
     * @return Un TitledPane contenant une liste des arrêts intermédiaires et un titre.
     */
    private static TitledPane stopPane(Journey.Leg.Transport transport) {
        VBox vbox = new VBox();
        vbox.getStyleClass().add("intermediate-stops");
        // Création du texte des arrêts intermédiaires pour les éléments dépliants
        for (Leg.IntermediateStop stop : transport.intermediateStops()) {
            String sb = FormatterFr.formatTime(stop.depTime()) +
                    " " +
                    FormatterFr.formatTime(stop.arrTime()) +
                    " " +
                    stop.stop().name();

            Text stopText = new Text(sb);
            stopText.getStyleClass().add("intermediate-stop-text");
            vbox.getChildren().add(stopText);
        }

        // Titre de l'élément dépliant
        int stopCount = transport.intermediateStops().size();
        TitledPane pane = new TitledPane(stopCount + (stopCount == 1 ? " arrêt, " : " arrêts, ") + FormatterFr.formatDuration(transport.duration()), vbox);
        pane.setExpanded(false);
        pane.getStyleClass().add("intermediate-pane");
        return pane;
    }

    /**
     * Ouvre une URL permettant de visualiser le tracé du trajet sélectionné sur une carte en ligne.
     * La méthode génère un fichier GeoJSON représentant le trajet et crée une URL pour l'afficher
     * sur la plateforme Umap (OpenStreetMap), permettant ainsi de visualiser le parcours du voyage.
     *
     * @param journey L'objet Journey représentant le voyage dont le tracé doit être affiché.
     * @throws IOException        Si une erreur se produit lors de la conversion du trajet en GeoJSON ou lors de l'ouverture de l'URL.
     * @throws URISyntaxException Si l'URL générée est mal formée.
     */
    private static void openURL(Journey journey) throws IOException, URISyntaxException {
            // Convertit le trajet en format GeoJSON pour l'ouvrir dans l'URL donnée
            String geoJson = JourneyGeoJsonConverter.toGeoJson(journey);
            URI uri = new URI("https", "umap.osm.ch", "/fr/map", "data=" + geoJson, null);
            Desktop.getDesktop().browse(uri);
    }

    /**
     * Sauvegarde les informations du trajet sélectionné dans un fichier au format iCalendar (.ics).
     * La méthode convertit le trajet en format iCalendar et ouvre une boîte de dialogue pour permettre à
     * l'utilisateur de choisir un emplacement de sauvegarde pour le fichier.
     * <p>
     * Le nom du fichier est généré en fonction de la date de départ du trajet, et le format .ics est appliqué.
     * Si l'utilisateur choisit un emplacement et valide, le fichier est enregistré avec les informations du voyage.
     *
     * @param journey L'objet Journey représentant le trajet à sauvegarder dans le fichier iCalendar.
     */
    private static void saveFile(Journey journey) {
        // Conversion du trajet au format iCalendar
        String iCalendar = JourneyIcalConverter.toIcalendar(journey);

        // Création du fichier avec la date
        FileChooser fileChooser = new FileChooser();
        String date = journey.legs().get(0).depTime().toLocalDate().toString();

        // Définition du format du fichier
        fileChooser.setInitialFileName("voyage_" + date + ".ics");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers iCalendar (*.ics)", "*.ics")
        );

        // Enregistrement du fichier via la boîte de dialogue
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                Files.writeString(file.toPath(), iCalendar, StandardCharsets.UTF_8);
            } catch (IOException e) {
            }
        }
    }

    @Override
    public Node rootNode() {
        return rootNode;
    }
}


