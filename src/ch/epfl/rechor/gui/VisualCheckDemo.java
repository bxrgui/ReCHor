package ch.epfl.rechor.gui;

import ch.epfl.rechor.StopIndex;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Vehicle;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Harnais de test visuel manuel : construit QueryUI, SummaryUI et DetailUI avec des
 * données factices pour vérifier que le CSS et les icônes de véhicules se chargent
 * correctement depuis le classpath (voir VehicleIcons, DetailUI, SummaryUI, QueryUI).
 * Prend une capture d'écran dans smoke-test-screenshot.png puis se ferme.
 *
 * Ne fait pas partie de l'application (pas référencé par Main) ; à lancer manuellement,
 * par exemple en pointant temporairement le mainClass du plugin javafx-maven-plugin dessus.
 */
public final class VisualCheckDemo extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        try {
            for (Vehicle v : Vehicle.ALL) {
                Image icon = VehicleIcons.iconFor(v);
                System.out.println(v + " icon loaded: " + !icon.isError() + " (" + icon.getWidth() + "x" + icon.getHeight() + ")");
            }

            StopIndex stopIndex = new StopIndex(List.of("Lausanne", "Renens"), Map.of());
            QueryUI queryUI = QueryUI.create(stopIndex);
            SummaryUI summaryUI = SummaryUI.create(new SimpleObjectProperty<>(List.of()), new SimpleObjectProperty<>(LocalTime.NOON));
            DetailUI detailUI = DetailUI.create(new SimpleObjectProperty<Journey>(null));

            VBox root = new VBox(10, queryUI.rootNode(), summaryUI.rootNode(), detailUI.rootNode());
            Scene scene = new Scene(root, 1000, 700);
            stage.setScene(scene);
            stage.setTitle("Visual check demo");
            stage.show();

            PauseTransition pause = new PauseTransition(Duration.seconds(2));
            pause.setOnFinished(e -> {
                try {
                    WritableImage snap = scene.getRoot().snapshot(new SnapshotParameters(), null);
                    int w = (int) snap.getWidth();
                    int h = (int) snap.getHeight();
                    BufferedImage buffered = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                    PixelReader reader = snap.getPixelReader();
                    for (int y = 0; y < h; y++) {
                        for (int x = 0; x < w; x++) {
                            buffered.setRGB(x, y, reader.getArgb(x, y));
                        }
                    }
                    ImageIO.write(buffered, "png", new File("smoke-test-screenshot.png"));
                    System.out.println("Screenshot saved.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    Platform.exit();
                }
            });
            pause.play();
        } catch (Exception e) {
            e.printStackTrace();
            Platform.exit();
        }
    }
}
