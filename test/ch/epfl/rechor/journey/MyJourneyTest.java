package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MyJourneyTest {
    private static final Stop A = new Stop("A", null, 6.5, 46.5);
    private static final Stop B = new Stop("B", null, 6.6, 46.6);
    private static final Stop C = new Stop("C", null, 6.7, 46.7);
    private static final LocalDateTime T0 = LocalDateTime.of(2025, 5, 20, 8, 0);

    private static Journey.Leg transport(Stop from, int dep, Stop to, int arr) {
        return new Journey.Leg.Transport(from, T0.plusMinutes(dep), to, T0.plusMinutes(arr),
                List.of(), Vehicle.TRAIN, "IR 15", to.name());
    }

    private static Journey.Leg foot(Stop from, int dep, Stop to, int arr) {
        return new Journey.Leg.Foot(from, T0.plusMinutes(dep), to, T0.plusMinutes(arr));
    }

    @Test
    void acceptsContiguousLegs() {
        assertDoesNotThrow(() -> new Journey(List.of(transport(A, 0, B, 10), foot(B, 10, C, 15))));
    }

    @Test
    void acceptsLegShorterThanAMinute() {
        // L'horaire a une résolution d'une minute : deux arrêts proches peuvent partager la même
        assertDoesNotThrow(() -> new Journey(List.of(foot(A, 0, B, 5), transport(B, 5, C, 5))));
    }

    @Test
    void rejectsLegsThatDoNotConnect() {
        assertThrows(IllegalArgumentException.class,
                () -> new Journey(List.of(transport(A, 0, B, 10), foot(C, 10, A, 15))));
    }

    @Test
    void rejectsLegLeavingBeforePreviousArrival() {
        assertThrows(IllegalArgumentException.class,
                () -> new Journey(List.of(transport(A, 0, B, 10), foot(B, 9, C, 15))));
    }
}
