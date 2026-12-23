package ch.epfl.rechor.journey;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.CachedTimeTable;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Transfers;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Vérifie Router et JourneyExtractor de bout en bout, sur l'horaire suisse réel du dépôt.
 */
class RouterTest {
    private static final LocalDate DATE = LocalDate.of(2025, 5, 20);
    private static final int UNREACHABLE = Integer.MAX_VALUE;
    /** Une gare sur 97 : assez pour couvrir tout le réseau, assez peu pour rester rapide. */
    private static final int STATION_STEP = 97;

    private static TimeTable timeTable;
    private static int destination;
    private static Profile profile;

    @BeforeAll
    static void computeProfile() throws IOException {
        timeTable = new CachedTimeTable(FileTimeTable.in(Path.of("timetable")));
        destination = stationId("Gruyères");
        profile = new Router(timeTable).profile(DATE, destination);
    }

    @Test
    void frontiersContainNoDominatedTuple() {
        for (int station = 0; station < timeTable.stations().size(); station += STATION_STEP) {
            long[] tuples = tuplesOf(station);
            for (long a : tuples)
                for (long b : tuples)
                    if (a != b) assertFalse(PackedCriteria.dominatesOrIsEqual(a, b));
        }
    }

    /**
     * Compare le profil à un algorithme de référence indépendant : un balayage vers l'avant qui ne
     * connaît ni frontières de Pareto ni changements, et ne calcule que l'arrivée au plus tôt.
     */
    @Test
    void earliestArrivalsMatchIndependentForwardScan() {
        for (String origin : List.of("Lausanne", "Lugano", "Zermatt", "Romanshorn", "Ecublens VD, EPFL")) {
            int originId = stationId(origin);
            for (int depTime = 5 * 60; depTime <= 23 * 60; depTime += 180) {
                int earliest = UNREACHABLE;
                for (long tuple : tuplesOf(originId))
                    if (PackedCriteria.depMins(tuple) >= depTime)
                        earliest = Math.min(earliest, PackedCriteria.arrMins(tuple));
                assertEquals(earliestArrival(originId, depTime), earliest, origin + " à " + depTime + " min");
            }
        }
    }

    /**
     * Chaque tuple doit donner un voyage ayant exactement son heure de départ, son heure d'arrivée
     * et son nombre de changements.
     */
    @Test
    void extractedJourneysMatchTheirCriteria() {
        int checked = 0;
        for (int station = 0; station < timeTable.stations().size(); station += STATION_STEP) {
            if (station == destination) continue;

            List<String> expected = new ArrayList<>();
            for (long t : tuplesOf(station))
                expected.add(describe(PackedCriteria.depMins(t), PackedCriteria.arrMins(t), PackedCriteria.changes(t)));

            List<String> actual = new ArrayList<>();
            for (Journey journey : JourneyExtractor.journeys(profile, station))
                actual.add(describe(journey, station));

            expected.sort(null);
            actual.sort(null);
            assertEquals(expected, actual, timeTable.stations().name(station));
            checked += expected.size();
        }
        assertTrue(checked > 1000);
    }

    private static String describe(int depMins, int arrMins, int changes) {
        return depMins + " -> " + arrMins + " (" + changes + ")";
    }

    /**
     * Le profil compte la durée de changement interne dans la première et la dernière gare, alors
     * qu'un voyage n'y a pas d'étape à pied : il faut donc la réintégrer avant de comparer.
     */
    private static String describe(Journey journey, int origin) {
        LocalDateTime midnight = DATE.atStartOfDay();
        int dep = (int) Duration.between(midnight, journey.depTime()).toMinutes();
        int arr = (int) Duration.between(midnight, journey.arrTime()).toMinutes();
        if (journey.legs().getFirst() instanceof Journey.Leg.Transport) dep -= walkingMinutes(origin, origin);
        if (journey.legs().getLast() instanceof Journey.Leg.Transport) arr += walkingMinutes(destination, destination);
        long vehicles = journey.legs().stream().filter(Journey.Leg.Transport.class::isInstance).count();
        return describe(dep, arr, (int) vehicles - 1);
    }

    private static int earliestArrival(int origin, int depTime) {
        Connections connections = timeTable.connectionsFor(DATE);
        int[] readyAt = new int[timeTable.stations().size()];
        Arrays.fill(readyAt, UNREACHABLE);
        boolean[] aboard = new boolean[timeTable.tripsFor(DATE).size()];
        int[] walkToDestination = new int[readyAt.length];
        for (int s = 0; s < readyAt.length; s++) walkToDestination[s] = walkingMinutes(s, destination);

        walkFrom(origin, depTime, readyAt);
        int best = UNREACHABLE;
        // Les liaisons sont triées par heure de départ décroissante
        for (int c = connections.size() - 1; c >= 0; c--) {
            int trip = connections.tripId(c);
            int from = timeTable.stationId(connections.depStopId(c));
            if (!aboard[trip] && readyAt[from] > connections.depMins(c)) continue;
            aboard[trip] = true;

            int to = timeTable.stationId(connections.arrStopId(c));
            int arrival = connections.arrMins(c);
            if (walkToDestination[to] >= 0) best = Math.min(best, arrival + walkToDestination[to]);
            // Déjà atteignable à cette heure, changement compris : rien à améliorer
            if (readyAt[to] > arrival) walkFrom(to, arrival, readyAt);
        }
        return best;
    }

    private static int[][] outgoing; // outgoing[gare] = {voisine, minutes, voisine, minutes, ...}

    private static void walkFrom(int station, int time, int[] readyAt) {
        if (outgoing == null) outgoing = outgoingTransfers();
        int[] neighbours = outgoing[station];
        for (int i = 0; i < neighbours.length; i += 2)
            readyAt[neighbours[i]] = Math.min(readyAt[neighbours[i]], time + neighbours[i + 1]);
    }

    private static int[][] outgoingTransfers() {
        Transfers transfers = timeTable.transfers();
        int[][] result = new int[timeTable.stations().size()][0];
        for (int to = 0; to < result.length; to++) {
            int range = transfers.arrivingAt(to);
            for (int t = PackedRange.startInclusive(range); t < PackedRange.endExclusive(range); t++) {
                int from = transfers.depStationId(t);
                int[] extended = Arrays.copyOf(result[from], result[from].length + 2);
                extended[extended.length - 2] = to;
                extended[extended.length - 1] = transfers.minutes(t);
                result[from] = extended;
            }
        }
        return result;
    }

    /** Durée de marche entre deux gares, ou -1 si aucun changement ne les relie. */
    private static int walkingMinutes(int from, int to) {
        Transfers transfers = timeTable.transfers();
        int range = transfers.arrivingAt(to);
        for (int t = PackedRange.startInclusive(range); t < PackedRange.endExclusive(range); t++)
            if (transfers.depStationId(t) == from) return transfers.minutes(t);
        return -1;
    }

    private static long[] tuplesOf(int station) {
        List<Long> tuples = new ArrayList<>();
        profile.forStation(station).forEach(tuples::add);
        return tuples.stream().mapToLong(Long::longValue).toArray();
    }

    private static int stationId(String name) {
        for (int i = 0; i < timeTable.stations().size(); i++)
            if (timeTable.stations().name(i).equals(name)) return i;
        throw new IllegalArgumentException(name);
    }
}
