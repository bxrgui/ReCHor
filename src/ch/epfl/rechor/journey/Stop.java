package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

/**
 * Représente un arrêt de transport public, incluant des informations sur son nom,
 * le nom de la gare, ainsi que des informations sur les voies ou quais,
 * et sa position géographique avec la latitude et la longitude.
 *
 * @author Eliot Gugler
 */
public record Stop(String name, String platformName, double longitude, double latitude) {

    /**
     * Constructeur de l'arrêt de transport.
     *
     * @param name         le nom de l'arrêt (doit être non nul)
     * @param platformName le nom de la plateforme
     * @param longitude    la longitude de l'arrêt, doit être comprise entre -180 et 180 degrés
     * @param latitude     la latitude de l'arrêt, doit être comprise entre -90 et 90 degrés
     * @throws NullPointerException     si le nom de l'arrêt est null
     * @throws IllegalArgumentException si la longitude ou la latitude sont en dehors des plages valides
     */
    public Stop(String name, String platformName, double longitude, double latitude) {
        this.name = Objects.requireNonNull(name);

        Preconditions.checkArgument(longitude <= 180);
        Preconditions.checkArgument(longitude >= -180);
        Preconditions.checkArgument(latitude <= 90);
        Preconditions.checkArgument(latitude >= -90);

        this.latitude = latitude;
        this.longitude = longitude;
        this.platformName = platformName;
    }
}

