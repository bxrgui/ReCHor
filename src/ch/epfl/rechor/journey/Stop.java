package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;
import java.util.Objects;

public record Stop(String name, String platformName, double longitude, double latitude) {
    public Stop(String name, String platformName, double longitude, double latitude) {

        this.name = Objects.requireNonNull(name); // devrait NORMALEMENT automatiquement throw  NullPointerException si name est null

        // envoi IllegalArgumentException si la donné entrée n'est conforme
        Preconditions.checkArgument(longitude <= 180);
        Preconditions.checkArgument(longitude >= -180);
        Preconditions.checkArgument(latitude <= 90 );
        Preconditions.checkArgument(latitude >= -90);

        this.latitude = latitude;
        this.longitude = longitude;
        this.platformName = platformName;
    }
}

