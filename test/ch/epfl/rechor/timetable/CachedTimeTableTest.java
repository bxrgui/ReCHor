package ch.epfl.rechor.timetable;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.timetable.mapped.FileTimeTable;

public class CachedTimeTableTest {
    @Test
    void testCachingOfTripsAndConnections() {
        try {
            // Chargement de l'horaire sous-jacent à partir d'un répertoire
            TimeTable original = FileTimeTable.in(Path.of("timetable"));
            TimeTable cached = new CachedTimeTable(original);

            LocalDate testDate = LocalDate.of(2025, Month.MAY, 20);

            // Premier appel — déclenche le chargement depuis l'horaire original
            var trips1 = cached.tripsFor(testDate);
            var connections1 = cached.connectionsFor(testDate);

            // Deuxième appel — devrait retourner les données en cache
            var trips2 = cached.tripsFor(testDate);
            var connections2 = cached.connectionsFor(testDate);

            // Vérifie que les objets sont les mêmes (pas rechargés)
            assertSame(trips1, trips2);
            assertSame(connections1, connections2);

            // Appel avec une date différente — doit recharger les données
            LocalDate otherDate = testDate.plusDays(1);
            var trips3 = cached.tripsFor(otherDate);
            var connections3 = cached.connectionsFor(otherDate);

            // Vérifie que de nouvelles données ont été chargées
            assertNotSame(trips1, trips3);
            assertNotSame(connections1, connections3);

        } catch (Exception e) {
            e.printStackTrace();
            fail("Exception during test: " + e.getMessage());
        }
    }
}
