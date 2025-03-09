package ch.epfl.rechor.journey;

import java.util.List;

/**
 * Représente différents types de véhicules utilisés pour le transport public en Suisse.
 * 
 * @author Eliot Gugler
 */
public enum Vehicle {
    
    /**
     * Représente un tram.
     */
    TRAM,

    /**
     * Représente un métro.
     */
    METRO,

    /**
     * Représente un train.
     */
    TRAIN,

    /**
     * Représente un bus ou un car.
     */
    BUS,

    /**
     * Représente un bac ou un autre type de bateau.
     */
    FERRY,

    /**
     * Représente une télécabine ou un autre type de transport aérien à câble.
     */
    AERIAL_LIFT,

    /**
     * Représente un funiculaire.
     */
    FUNICULAR;

    /**
     * Liste immuable de tous les véhicules énuméré.
     * 
     * @return la liste de tous les véhicules
     */
    public static final List<Vehicle> ALL = List.of(Vehicle.values());
}

