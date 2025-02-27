package ch.epfl.rechor.journey;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MyPackedCriteriaTest {


    /*
     * test si la valeurs sortie de pack fonctionne bien
     */
    @Test
    void pack_shouldPackCorrectly() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(540, 2, 0), 480);
        long expected = 0b0_110100101111_001100001100_0000010_00000000000000000000000000000000L;

        assertEquals(expected, packed);
    }

    /*
     * test si les valeurs sont bien empaquetée et si l'extraction des valeurs fonctionnes
     */
    @Test
    void pack_validValues_shouldPackCorrectly() {
        long packed = PackedCriteria.pack(600, 5, 12345); 

        assertEquals(600, PackedCriteria.arrMins(packed));
        assertEquals(5, PackedCriteria.changes(packed));
        assertEquals(12345, PackedCriteria.payload(packed));
    }

    /*
     * test avec les plus grandes valeur possible
     */
    @Test
    void pack_biggestValues() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(2880-1, 127, 2147483647), 2880-1);  

        assertEquals(2880-1, PackedCriteria.arrMins(packed));
        assertEquals(127, PackedCriteria.changes(packed));
        assertEquals(2147483647, PackedCriteria.payload(packed));
        assertEquals(2880-1, PackedCriteria.depMins(packed));
    }

    /*
     * test avec les valeurs plus petites possible
     */
    @Test
    void pack_smallestValues() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(-240, 0, 0), -240);

        assertEquals(-240, PackedCriteria.arrMins(packed));
        assertEquals(0, PackedCriteria.changes(packed));
        assertEquals(0, PackedCriteria.payload(packed));
        assertEquals(-240, PackedCriteria.depMins(packed));
    }

    /*
     * test si la méthode lance une erreur si les valeurs entrée pour les minutes d'arrivé sont invalide 
     */
    @Test
    void pack_invalidArrMins_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(-241, 3, 1000));
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(2880, 2, 500));
    }

    /*
     * test si la méthode lance une erreur si les valeurs entrée pour le nombres de changements sont invalide
     */
    @Test
    void pack_invalidChanges_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(500, 128, 1000)); // 128 ne tient pas sur 7 bits
    }

    /*
     * test si la méthode hasDepMins fonctionne correctement
     */
    @Test
    void hasDepMins_shouldReturnCorrectValue() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), 2880-1); 
        long packedWithoutDep = PackedCriteria.pack(800, 3, 99);

        assertTrue(PackedCriteria.hasDepMins(packedWithDep));
        assertFalse(PackedCriteria.hasDepMins(packedWithoutDep));
    }

    /*
     * test si la plus petite valeur comme minutes de départ fonctionne
     */
    @Test
    void hasSmallestDepMins_shouldReturnCorrectValue() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), -240); 

        assertTrue(PackedCriteria.hasDepMins(packedWithDep)); 
        assertEquals(-240, PackedCriteria.depMins(packedWithDep));
    }

    /*
     * test si la plus petite valeur comme minutes de départ fonctionne
     */
    @Test
    void hasBiggestDepMins_shouldReturnCorrectValue() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), 2880-1); 

        assertTrue(PackedCriteria.hasDepMins(packedWithDep)); 
        assertEquals(2880-1, PackedCriteria.depMins(packedWithDep));
    }


    /*
     * test si la méthode withDepMins lance une exception pour une valeur invalide
     */
    @Test
    void withDepTime_shouldThrowException() {
        long pack = PackedCriteria.pack(700, 2, 42); 
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.withDepMins(pack, -241));
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.withDepMins(pack, 2881));
    }


    /*
     * test si l'extraction des minutes de départ fonctionne et si la méthode depMins envoie une erreur si il n'y a pas de minutes de départ
     */
    @Test
    void depMins_withAndWithoutDepTime() {
        long packed = PackedCriteria.withDepMins(PackedCriteria.pack(600, 2, 42), 480);
        assertEquals(480, PackedCriteria.depMins(packed));

        long packedWithoutDep = PackedCriteria.pack(600, 2, 42);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.depMins(packedWithoutDep));
    }

    /*
     * test si la méthode withoutDepMins enlève bien les minutes de départ
     */
    @Test
    void withoutDepMins_shouldRemoveDepartureTime() {
        long packedWithDep = PackedCriteria.withDepMins(PackedCriteria.pack(700, 2, 42), 500);
        assertTrue(PackedCriteria.hasDepMins(packedWithDep));

        long packedWithoutDep = PackedCriteria.withoutDepMins(packedWithDep);
        assertFalse(PackedCriteria.hasDepMins(packedWithoutDep));
    }

    /*
     * test si la méthode withAdditionalChange ajoute bien un changement
     */
    @Test
    void withAdditionalChange_shouldIncreaseChanges() {
        long packed = PackedCriteria.pack(800, 11, 100);
        long updated = PackedCriteria.withAdditionalChange(packed);

        assertEquals(12, PackedCriteria.changes(updated));
    }

    /*
     * test si la méthode withPayLoad remplace bien le PayLoad actuel
     */
    @Test
    void withPayload_shouldUpdatePayload() {
        long packed = PackedCriteria.pack(900, 3, 123);
        long updated = PackedCriteria.withPayload(packed, 9999);

        assertEquals(9999, PackedCriteria.payload(updated));
    }

    /*
     * test si la méthode dominatesOrIsEqual fonctionne 
     */
    @Test
    void dominatesOrIsEqual_correctComparisons() {
        long criteria1 = PackedCriteria.withDepMins(PackedCriteria.pack(540, 1, 42), 485);
        long criteria2 = PackedCriteria.withDepMins(PackedCriteria.pack(540, 2, 42), 480);

        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria1));
        assertFalse(PackedCriteria.dominatesOrIsEqual(criteria2, criteria1));
        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

    /*
     * test si la méthode dominatesOrIsEqual lance bien une erreur si un des deux triplets a des minutes de départ et l'autre non 
     */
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
