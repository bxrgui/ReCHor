package ch.epfl.rechor.journey;

import java.util.List;

/**
 * Représente différents types de véhicules utilisés pour le transport public en Suisse.
 * 
 * @author Eliot Gugler
 */
public enum Vehicle {
    TRAM,
    METRO,
    TRAIN,
    BUS,
    FERRY,
    AERIAL_LIFT,
    FUNICULAR;

    /**
     * Liste immuable de tous les véhicules énuméré.
     * 
     * @return la liste de tous les véhicules
     */
    public static final List<Vehicle> ALL = List.of(Vehicle.values());
}

