package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class JourneyGeoJsonConverter {
    private JourneyGeoJsonConverter(){}

    public static String toGeoJson(Journey journey){
        HashMap<String, Json> geoJson = new HashMap<>(); 
        ArrayList<Json> allCoordinates = new ArrayList<>();

        for (Journey.Leg leg : journey.legs()) {
            List<Json> coordinates = new ArrayList<>();  

            if (leg instanceof Journey.Leg.Transport transportLeg) {
                // Ajouter la coordonnée de départ sous forme de Json
                coordinates.clear();
                Stop depStop = transportLeg.depStop();
                coordinates.add(new Json.JNumber(depStop.longitude())); 
                coordinates.add(new Json.JNumber(depStop.latitude()));  
                allCoordinates.add(new Json.JArray(coordinates));

                // Ajouter les arrêts intermédiaires sous forme de Json
                for (Journey.Leg.IntermediateStop intermediateStop : transportLeg.intermediateStops()) {
                    coordinates.clear();
                    Stop stop = intermediateStop.stop();
                    coordinates.add(new Json.JNumber(stop.longitude()));  
                    coordinates.add(new Json.JNumber(stop.latitude()));  
                    allCoordinates.add(new Json.JArray(coordinates));
                }

                // Ajouter l'arrêt final sous forme de Json
                coordinates.clear();
                Stop arrStop = transportLeg.arrStop();
                coordinates.add(new Json.JNumber(arrStop.longitude()));  
                coordinates.add(new Json.JNumber(arrStop.latitude()));  
                allCoordinates.add(new Json.JArray(coordinates));
            }

            if (leg instanceof Journey.Leg.Foot footLeg) {
                // Ajouter la coordonnée de départ sous forme de Json
                coordinates.clear();
                Stop depStop = footLeg.depStop();
                coordinates.add(new Json.JNumber(depStop.longitude()));  
                coordinates.add(new Json.JNumber(depStop.latitude()));  
                allCoordinates.add(new Json.JArray(coordinates));

                // Ajouter l'arrêt final sous forme de Json
                coordinates.clear();
                Stop arrStop = footLeg.arrStop();
                coordinates.add(new Json.JNumber(arrStop.longitude()));  
                coordinates.add(new Json.JNumber(arrStop.latitude())); 
                allCoordinates.add(new Json.JArray(coordinates));
            }
  
        }

        geoJson.put("type", new Json.JString("LineString"));
        geoJson.put("coordinates", new Json.JArray(allCoordinates));  

        return new Json.JObject(geoJson).toString();
    }
}
