package ch.epfl.rechor.journey;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.PackedRange;

public class MyPackedRangeTest {

    /*
     * test si les valeurs sont bien empaquetée et si l'extraction des valeurs fonctionnes
     */
    @Test
    void testPackValidInterval() {
        int packed = PackedRange.pack(1234, 1278);
        int expected = 0b000000000000010011010010_00101100;

        assertEquals(expected, packed);
        assertEquals(1234, PackedRange.startInclusive(packed));
        assertEquals(1278, PackedRange.endExclusive(packed));
        assertEquals(44, PackedRange.length(packed));
    }

    /*
     * test du cas limite avec les plus petites valeurs 
     */
    @Test
    void testPackMinimumValues() {
        int packed = PackedRange.pack(0, 1);
        assertEquals(0, PackedRange.startInclusive(packed));
        assertEquals(1, PackedRange.endExclusive(packed));
        assertEquals(1, PackedRange.length(packed));
    }

    /*
     * test du cas limite avec un interval vide
     */
    @Test
    void testNullLength() {
        int packed = PackedRange.pack(0, 0);
        assertEquals(0, PackedRange.startInclusive(packed));
        assertEquals(0, PackedRange.endExclusive(packed));
        assertEquals(0, PackedRange.length(packed));
    }

    /*
     * test du cas limite ou la borne inferieur est au maximum
     */
    @Test
    void testPackMaximumStartInclusive() {
        int packed = PackedRange.pack((1 << 24) - 1, (1 << 24) - 1 + 10);
        assertEquals((1 << 24) - 1, PackedRange.startInclusive(packed));
        assertEquals((1 << 24) - 1 + 10, PackedRange.endExclusive(packed));
        assertEquals(10, PackedRange.length(packed));
    }

    /*
     * test du cas limite ou la longeur est au maxium
     */
    @Test
    void testPackMaximumLength() {
        int packed = PackedRange.pack(1000, 1000 + 255);
        assertEquals(1000, PackedRange.startInclusive(packed));
        assertEquals(1000 + 255, PackedRange.endExclusive(packed));
        assertEquals(255, PackedRange.length(packed));
    }

    /*
     * test du cas limite ou la longeur et la borne inferieur sont au maxium
     */
    @Test
    void testPackMaximumLengthAndStartInclusive() {
        int packed = PackedRange.pack((1 << 24) - 1, (1 << 24) - 1 + 255);
        assertEquals((1 << 24) - 1, PackedRange.startInclusive(packed));
        assertEquals((1 << 24) - 1 + 255, PackedRange.endExclusive(packed));
        assertEquals(255, PackedRange.length(packed));
    }

    /*
     * test si la méthode lance une erreur quand la valeur pour la borne inferieur est trop grande
     */
    @Test
    void testPackThrowsOnLargeStartInclusive() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(1 << 24, (1 << 24) + 10)
        );
    }

    /*
     * test si la méthode lance une erreur quand la valeur pour la longeur est trop grande 
     */
    @Test
    void testPackThrowsOnLargeLength() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(1000, 1000 + 256)
        );
    }

    /*
     * test si la méthode lance une erreur si une entrée invalide comme négative
     */
    @Test
    void testPackThrowsOnNegativeStartInclusive() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(-1, 10)
        );
    }

    /*
     * envoie une erreur si la borne supérieur est plus petite que la borne inferieur 
     */
    @Test
    void testPackThrowsOnInvalidRange() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(50, 40)
        );
    }

    @Test
    void testEndExclusive() {
        
    }

    @Test
    void testLength() {

    }

    @Test
    void testPack() {

    }

    @Test
    void testStartInclusive() {

    }
}
