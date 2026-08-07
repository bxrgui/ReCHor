package ch.epfl.rechor.journey;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.journey.PackedCriteria;
import ch.epfl.rechor.journey.ParetoFront;

public class MyParetoFront_BuilderTest {

    @Test
    void TestFullyDominateOneTuple() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        builder1.add(PackedCriteria.pack(8 * 60 + 2, 1, 0)); // (na, 8h02, 1)

        builder2.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 1 , 0, 0), 8*60)); // (8h00 ,8h01, 0)
        assertTrue(builder2.fullyDominates(builder1, 8 * 60)); // (8h00, 8h01, 0) domine (8h00, 8h02, 1)
    }

    @Test
    void TestFullyDominateAndAdd(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        builder1
        .add(PackedCriteria.pack(8 * 60 + 5, 7, 0)) // 1.1 (na, 8h05, 7) se fait dominer par 2.1
        .add(PackedCriteria.pack(8 * 60 + 6, 6, 0)) // 1.2 (na, 8h06, 6) se fait dominer par 2.1
        .add(PackedCriteria.pack(8 * 60 + 7, 5, 0)) // 1.3 (na, 8h07, 5) se fait dominer par 2.2
        ;

        builder2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 6, 0), 8*60)) // 2.1 (8h00 ,8h05, 6)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 5, 0), 8*60));  // 2.2 (8h00 ,8h06, 5)

        assertTrue(builder2.fullyDominates(builder1, 8 * 60));

        builder1.add(PackedCriteria.pack(8 * 60, 10, 0)); // 1.4 (na, 8h00, 10)

        // 1.4 ne peut pas se faire dominer par un tuple de builder2 car il est meilleur en heure d'arrivée mais pire en changements
        assertFalse(builder2.fullyDominates(builder1, 8 * 60));
    }

    @Test
    void TestFullyDominateEmpty(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        assertTrue(builder1.fullyDominates(builder2, 42));

    }

    @Test
    void TestFullyDominateAfterAdd(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        builder1
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 4 , 4, 0), 8*60 + 1)) // (8h01 ,8h04, 4)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 8, 0), 8*60 + 1)); // (8h01 ,8h07, 7)

        builder2
        .add(PackedCriteria.pack(8 * 60 + 3 , 2, 0)) // (na ,8h03, 2)
        .add(PackedCriteria.pack(8 * 60 + 2 , 3, 0)); // (na ,8h02, 3)

        // aucun tuple de builder2 ne se fait dominer par au moins un tuple de builder1
        assertFalse(builder1.fullyDominates(builder2, 8*60));
    }
}
