package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Vehicle;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Cette classe fournit des icônes associées à des véhicules. Les icônes sont mises en cache pour éviter
 * de recharger plusieurs fois la même image à partir du disque.
 *
 * @author Eliot Gugler
 */
public final class VehicleIcons {
    private static final Map<Vehicle, Image> cache = new EnumMap<>(Vehicle.class);

    private VehicleIcons() {
    }

    /**
     * Récupère l'icône associée au véhicule spécifié. Si l'icône est déjà dans le cache, elle est retournée,
     * sinon, l'icône est chargée à partir du fichier correspondant et mise en cache pour les futurs appels.
     *
     * @param vehicle Le véhicule dont l'icône doit être récupérée.
     * @return L'image représentant l'icône du véhicule.
     */
    public static Image iconFor(Vehicle vehicle) {
        return cache.computeIfAbsent(vehicle, v -> {
            String iconPath = "/" + v + ".png";
            try (InputStream iconStream = VehicleIcons.class.getResourceAsStream(iconPath)) {
                if (iconStream == null) {
                    throw new IllegalStateException("Icone introuvable sur le classpath : " + iconPath);
                }
                return new Image(iconStream);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
