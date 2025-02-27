package ch.epfl.rechor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class Bits32_24_8Test {

    @Test
    public void testPackAndUnpackRegularValues() {
        int bits24 = 0x123456;
        int bits8 = 0xAB;
        int packed = Bits32_24_8.pack(bits24, bits8);
        int expected = (bits24 << 8) | bits8;
        assertEquals(expected, packed, "L'empaquetage ne renvoie pas le résultat attendu");
        assertEquals(bits24, Bits32_24_8.unpack24(packed), "L'extraction des 24 bits de poids fort est incorrecte");
        assertEquals(bits8, Bits32_24_8.unpack8(packed), "L'extraction des 8 bits de poids faible est incorrecte");
    }

    @Test
    public void testPackMinimumValues() {
        int bits24 = 0;
        int bits8 = 0;
        int packed = Bits32_24_8.pack(bits24, bits8);
        assertEquals(0, packed, "L'empaquetage de 0 et 0 devrait renvoyer 0");
        assertEquals(bits24, Bits32_24_8.unpack24(packed));
        assertEquals(bits8, Bits32_24_8.unpack8(packed));
    }

    @Test
    public void testPackMaximumValues() {
        int bits24 = 0xFFFFFF; // valeur maximale sur 24 bits
        int bits8 = 0xFF;      // valeur maximale sur 8 bits
        int packed = Bits32_24_8.pack(bits24, bits8);
        int expected = (bits24 << 8) | bits8;
        assertEquals(expected, packed, "L'empaquetage des valeurs maximales est incorrect");
        assertEquals(bits24, Bits32_24_8.unpack24(packed), "L'extraction des 24 bits maximaux est incorrecte");
        assertEquals(bits8, Bits32_24_8.unpack8(packed), "L'extraction des 8 bits maximaux est incorrecte");
    }

    @Test
    public void testInvalidBits24ThrowsException() {
        int invalidBits24 = 0x1000000; // dépasse 24 bits (0xFFFFFF)
        int validBits8 = 0;
        assertThrows(IllegalArgumentException.class, () -> {
            Bits32_24_8.pack(invalidBits24, validBits8);
        }, "Une valeur de bits24 dépassant 24 bits devrait lancer une exception");
    }

    @Test
    public void testInvalidBits8ThrowsException() {
        int validBits24 = 0;
        int invalidBits8 = 0x100; // dépasse 8 bits (0xFF)
        assertThrows(IllegalArgumentException.class, () -> {
            Bits32_24_8.pack(validBits24, invalidBits8);
        }, "Une valeur de bits8 dépassant 8 bits devrait lancer une exception");
    }
}
