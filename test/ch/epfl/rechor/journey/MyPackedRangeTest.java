package ch.epfl.rechor.journey;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.PackedRange;

public class MyPackedRangeTest {

    @Test
    void testPackValidInterval() {
        int packed = PackedRange.pack(1234, 1278);
        assertEquals(1234, PackedRange.startInclusive(packed));
        assertEquals(1278, PackedRange.endExclusive(packed));
        assertEquals(44, PackedRange.length(packed));
    }

    @Test
    void testPackMinimumValues() {
        int packed = PackedRange.pack(0, 1);
        assertEquals(0, PackedRange.startInclusive(packed));
        assertEquals(1, PackedRange.endExclusive(packed));
        assertEquals(1, PackedRange.length(packed));
    }

    @Test
    void testPackMaximumStartInclusive() {
        int packed = PackedRange.pack((1 << 24) - 1, (1 << 24) - 1 + 10);
        assertEquals((1 << 24) - 1, PackedRange.startInclusive(packed));
        assertEquals((1 << 24) - 1 + 10, PackedRange.endExclusive(packed));
        assertEquals(10, PackedRange.length(packed));
    }

    @Test
    void testPackMaximumLength() {
        int packed = PackedRange.pack(1000, 1000 + 255);
        assertEquals(1000, PackedRange.startInclusive(packed));
        assertEquals(1000 + 255, PackedRange.endExclusive(packed));
        assertEquals(255, PackedRange.length(packed));
    }

    @Test
    void testPackThrowsOnLargeStartInclusive() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(1 << 24, (1 << 24) + 10)
        );
    }

    @Test
    void testPackThrowsOnLargeLength() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(1000, 1000 + 256)
        );
    }

    @Test
    void testPackThrowsOnNegativeStartInclusive() {
        assertThrows(IllegalArgumentException.class, () -> 
            PackedRange.pack(-1, 10)
        );
    }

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
