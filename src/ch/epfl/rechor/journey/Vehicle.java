package ch.epfl.rechor.journey;

import java.util.List;

public enum Vehicle {
    TRAM,
    //qui représente un tram,
    METRO,
    //qui représente un métro,
    TRAIN,
    //qui représente un train,
    BUS,
    //qui représente un bus ou un car,
    FERRY,
    //qui représente un bac ou un autre type de bateau,
    AERIAL_LIFT,
    //qui représente une télécabine ou un autre type de transport aérien à câble,
    FUNICULAR;
    //qui représente un funiculaire.

    

    public static final List<Vehicle> ALL = List.of(Vehicle.values());
}
