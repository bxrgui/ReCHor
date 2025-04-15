package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;


/**
 * Convertisseur de parcours Journey en représentation GeoJSON.
 * 
 * Cette classe utilitaire permet de convertir un trajet
 * en une chaîne JSON au format GeoJSON, représentant le tracé du parcours
 * sous forme de ligne brisé
 *  
 * @author Eliot Gugler
 */
public class JourneyGeoJsonConverter {
    /**
     * Constructeur privé pour empêcher l'instanciation.
     */
    private JourneyGeoJsonConverter(){}

    /**
     * Convertit un Trajet en chaîne JSON au format GeoJSON repésentant 
     * le tracé du parcours sous forme de ligne brisé.
     *
     * @param journey le parcours à convertir
     * @return une chaîne représentant le parcours au format GeoJSON
     */
    public static String toGeoJson(Journey journey){
        if (journey == null){
            throw new NullPointerException();
        }

        HashMap<String, Json> geoJson = new LinkedHashMap<>(); 
        Set<Json> allCoordinates = new LinkedHashSet<>();

        for (Journey.Leg leg : journey.legs()) {

            if (leg instanceof Journey.Leg.Transport transportLeg) {
                // Ajouter la coordonnée de départ sous forme de Json
                Stop depStop = transportLeg.depStop();
                double longitude = Math.round(depStop.longitude() * 1e5) / 1e5;
                double latitude = Math.round(depStop.latitude() * 1e5) / 1e5;
                allCoordinates.add(new Json.JArray(List.of(
                    new Json.JNumber(longitude),
                    new Json.JNumber(latitude)
                )));

                // Ajouter les arrêts intermédiaires sous forme de Json
                for (Journey.Leg.IntermediateStop intermediateStop : transportLeg.intermediateStops()) {
                    Stop stop = intermediateStop.stop();
                    double stopLongitude = Math.round(stop.longitude() * 1e5) / 1e5;
                    double stopLatitude = Math.round(stop.latitude() * 1e5) / 1e5;
                    allCoordinates.add(new Json.JArray(List.of(
                        new Json.JNumber(stopLongitude),
                        new Json.JNumber(stopLatitude)
                    )));
                }

                // Ajouter l'arrêt final sous forme de Json
                Stop arrStop = transportLeg.arrStop();
                double arrLongitude = Math.round(arrStop.longitude() * 1e5) / 1e5;
                double arrLatitude = Math.round(arrStop.latitude() * 1e5) / 1e5;
                allCoordinates.add(new Json.JArray(List.of(
                    new Json.JNumber(arrLongitude),
                    new Json.JNumber(arrLatitude)
                )));
            }

            if (leg instanceof Journey.Leg.Foot footLeg) {
                // Ajouter la coordonnée de départ sous forme de Json
                Stop depStop = footLeg.depStop();
                double depLongitude = Math.round(depStop.longitude() * 1e5) / 1e5;
                double depLatitude = Math.round(depStop.latitude() * 1e5) / 1e5;
                allCoordinates.add(new Json.JArray(List.of(
                    new Json.JNumber(depLongitude),
                    new Json.JNumber(depLatitude)
                )));

                // Ajouter l'arrêt final sous forme de Json
                Stop arrStop = footLeg.arrStop();
                double arrLongitude = Math.round(arrStop.longitude() * 1e5) / 1e5;
                double arrLatitude = Math.round(arrStop.latitude() * 1e5) / 1e5;
                allCoordinates.add(new Json.JArray(List.of(
                    new Json.JNumber(arrLongitude),
                    new Json.JNumber(arrLatitude)
                ))); 
            }

        }
        ArrayList<Json> s = new ArrayList<>(allCoordinates);
        geoJson.put("type", new Json.JString("LineString"));
        geoJson.put("coordinates", new Json.JArray(s));  

        return new Json.JObject(geoJson).toString();
    }
}