package ch.epfl.rechor.api;

import ch.epfl.rechor.Json;
import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;

import java.util.LinkedHashMap;

/**
 * Convertit un {@link Journey} en arbre {@link Json}, en réutilisant la classe Json déjà
 * utilisée ailleurs dans le projet (JourneyGeoJsonConverter, IcalBuilder) plutôt que
 * d'introduire une nouvelle dépendance de sérialisation JSON.
 * <p>
 * Note : {@link Json.JString} n'échappe pas les guillemets/caractères de contrôle dans la
 * chaîne fournie (limitation déjà présente dans la classe Json réutilisée telle quelle) ;
 * les noms de gares réels ne posent pas ce problème en pratique.
 */
final class JourneyJson {
    private JourneyJson() {
    }

    static Json.JObject toJson(String id, Journey journey) {
        LinkedHashMap<String, Json> obj = new LinkedHashMap<>();
        obj.put("id", new Json.JString(id));
        obj.put("depStop", new Json.JString(journey.depStop().name()));
        obj.put("arrStop", new Json.JString(journey.arrStop().name()));
        obj.put("depTime", new Json.JString(journey.depTime().toString()));
        obj.put("arrTime", new Json.JString(journey.arrTime().toString()));
        obj.put("durationMinutes", new Json.JNumber((double) journey.duration().toMinutes()));
        obj.put("legs", legsJson(journey));
        return new Json.JObject(obj);
    }

    private static Json legsJson(Journey journey) {
        return new Json.JArray(journey.legs().stream()
                .map(JourneyJson::legJson)
                .map(j -> (Json) j)
                .toList());
    }

    private static Json.JObject legJson(Journey.Leg leg) {
        LinkedHashMap<String, Json> obj = new LinkedHashMap<>();
        if (leg instanceof Journey.Leg.Transport t) {
            obj.put("type", new Json.JString("transport"));
            obj.put("vehicle", new Json.JString(t.vehicle().name()));
            obj.put("route", new Json.JString(t.route()));
            obj.put("destination", new Json.JString(t.destination()));
            obj.put("depStop", stopJson(t.depStop()));
            obj.put("depTime", new Json.JString(t.depTime().toString()));
            obj.put("arrStop", stopJson(t.arrStop()));
            obj.put("arrTime", new Json.JString(t.arrTime().toString()));
            obj.put("intermediateStops", new Json.JArray(t.intermediateStops().stream()
                    .map(JourneyJson::intermediateStopJson)
                    .map(j -> (Json) j)
                    .toList()));
        } else if (leg instanceof Journey.Leg.Foot f) {
            obj.put("type", new Json.JString("foot"));
            obj.put("depStop", stopJson(f.depStop()));
            obj.put("depTime", new Json.JString(f.depTime().toString()));
            obj.put("arrStop", stopJson(f.arrStop()));
            obj.put("arrTime", new Json.JString(f.arrTime().toString()));
        }
        return new Json.JObject(obj);
    }

    private static Json.JObject stopJson(Stop stop) {
        LinkedHashMap<String, Json> obj = new LinkedHashMap<>();
        obj.put("name", new Json.JString(stop.name()));
        obj.put("platform", new Json.JString(stop.platformName() == null ? "" : stop.platformName()));
        obj.put("longitude", new Json.JNumber(stop.longitude()));
        obj.put("latitude", new Json.JNumber(stop.latitude()));
        return new Json.JObject(obj);
    }

    private static Json.JObject intermediateStopJson(Journey.Leg.IntermediateStop s) {
        LinkedHashMap<String, Json> obj = new LinkedHashMap<>();
        obj.put("stop", stopJson(s.stop()));
        obj.put("arrTime", new Json.JString(s.arrTime().toString()));
        obj.put("depTime", new Json.JString(s.depTime().toString()));
        return new Json.JObject(obj);
    }
}
