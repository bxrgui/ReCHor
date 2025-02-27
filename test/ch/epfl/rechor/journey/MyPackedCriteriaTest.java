package ch.epfl.rechor.journey;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MyPackedCriteriaTest {


    //TODO: lancé les test et corriger

    @Test
    void pack_validValues_shouldPackCorrectly() {
        long packed = PackedCriteria.pack(600, 5, 12345);
        assertEquals(600, PackedCriteria.arrMins(packed));
        assertEquals(5, PackedCriteria.changes(packed));
        assertEquals(12345, PackedCriteria.payload(packed));
    }

    @Test
    void pack_invalidArrMins_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(-241, 3, 1000));
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(2880, 2, 500));
    }

    @Test
    void pack_invalidChanges_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(500, 128, 1000)); // 128 ne tient pas sur 7 bits
    }

    @Test
    void hasDepMins_shouldReturnCorrectValue() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), 2880-1); // voir avec 0 a la place de 500
        long packedWithoutDep = PackedCriteria.pack(800, 3, 99);

        assertTrue(PackedCriteria.hasDepMins(packedWithDep));
        assertFalse(PackedCriteria.hasDepMins(packedWithoutDep));
    }

    @Test
    void hasSmallestDepMins_shouldReturnCorrectValue() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), -240); 

        assertTrue(PackedCriteria.hasDepMins(packedWithDep)); 
    }

    @Test
    void depMins_withAndWithoutDepTime() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(600, 2, 42), 480);
        assertEquals(480, PackedCriteria.depMins(packed));

        long packedWithoutDep = PackedCriteria.pack(600, 2, 42);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.depMins(packedWithoutDep));
    }

    @Test
    void withoutDepMins_shouldRemoveDepartureTime() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), 500);
        assertTrue(PackedCriteria.hasDepMins(packedWithDep));

        long packedWithoutDep = PackedCriteria.withoutDepMins(packedWithDep);
        assertFalse(PackedCriteria.hasDepMins(packedWithoutDep));
    }

    @Test
    void withAdditionalChange_shouldIncreaseChanges() {
        long packed = PackedCriteria.pack(800, 11, 100);
        long updated = PackedCriteria.withAdditionalChange(packed);

        assertEquals(12, PackedCriteria.changes(updated));
    }

    @Test
    void withPayload_shouldUpdatePayload() {
        long packed = PackedCriteria.pack(900, 3, 123);
        long updated = PackedCriteria.withPayload(packed, 9999);

        assertEquals(9999, PackedCriteria.payload(updated));
    }

    @Test
    void dominatesOrIsEqual_correctComparisons() {
        long criteria1 = PackedCriteria.withDepMins(PackedCriteria.pack(540, 1, 42), 485);
        long criteria2 = PackedCriteria.withDepMins(PackedCriteria.pack(540, 2, 42), 480);

        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria1));
        assertFalse(PackedCriteria.dominatesOrIsEqual(criteria2, criteria1));
        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

    @Test
    void dominatesOrIsEqual_mixedDepMins_shouldThrowException() {
        long criteriaWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(500, 2, 42), 300);
        long criteriaWithoutDep = PackedCriteria.pack(550, 3, 42);

        assertFalse(PackedCriteria.hasDepMins(criteriaWithoutDep));

        assertTrue(PackedCriteria.dominatesOrIsEqual(criteriaWithoutDep, criteriaWithoutDep));
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.dominatesOrIsEqual(criteriaWithDep, criteriaWithoutDep));
    }

    @Test
    void testArrMins() {

    }

    @Test
    void testChanges() {

    }

    @Test
    void testDepMins() {

    }

    @Test
    void testDominatesOrIsEqual() {

    }

    @Test
    void testHasDepMins() {

    }

    @Test
    void testPack() {

    }

    @Test
    void testPayload() {

    }

    @Test
    void testWithAdditionalChange() {

    }

    @Test
    void testWithDepMins() {

    }

    @Test
    void testWithPayload() {

    }

    @Test
    void testWithoutDepMins() {

    }
}
