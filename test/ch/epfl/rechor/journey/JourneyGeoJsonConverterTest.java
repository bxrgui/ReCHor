package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JourneyGeoJsonConverterTest {

    @Test
    void toGeoJsonProducesCorrectGeoJsonLineString() {
        // Création des arrêts
        Stop lausanne = new Stop("Lausanne", "1", 6.629087, 46.516791);
        Stop palezieux = new Stop("Palézieux", "2", 6.837872, 46.542761);
        Stop romont = new Stop("Romont", "3", 6.911805, 46.693507);
        Stop fribourg = new Stop("Fribourg", "4", 7.151054, 46.803150);

        // Création des temps
        LocalDateTime t1 = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime t2 = LocalDateTime.of(2024, 1, 1, 8, 30);
        LocalDateTime t3 = LocalDateTime.of(2024, 1, 1, 8, 45);
        LocalDateTime t4 = LocalDateTime.of(2024, 1, 1, 9, 10);
        LocalDateTime t5 = LocalDateTime.of(2024, 1, 1, 9, 30);

        // Étape en transport avec un arrêt intermédiaire
        Journey.Leg.Transport leg1 = new Journey.Leg.Transport(
            lausanne, t1,
            romont, t4,
            List.of(new Journey.Leg.IntermediateStop(palezieux, t2, t3)),
            Vehicle.TRAIN,
            "RER", "Fribourg"
        );

        // Étape à pied
        Journey.Leg.Foot leg2 = new Journey.Leg.Foot(
            romont, t4,
            fribourg, t5
        );

        // Création du voyage
        Journey journey = new Journey(List.of(leg1, leg2));

        // Appel de la méthode à tester
        String geoJson = JourneyGeoJsonConverter.toGeoJson(journey);

        // Résultat attendu (format compact, coordonnées arrondies à 5 décimales)
        String expected = """
        {"type":"LineString","coordinates":[[6.62909,46.51679],[6.83787,46.54276],[6.91181,46.69351],[7.15105,46.80315]]}""";

        assertEquals(expected, geoJson);
    }
}

/*{"coordinates":[

[6.62909,46.51679], [6.62909,46.51679]
[6.83787,46.54276], [6.83787,46.54276]
[6.91181,46.69351],
[6.91181,46.69351],
[7.15105,46.80315]]

,"type":"LineString"} */