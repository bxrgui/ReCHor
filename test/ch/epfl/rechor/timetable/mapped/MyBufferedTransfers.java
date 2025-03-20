package ch.epfl.rechor.timetable.mapped;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.epfl.rechor.PackedRange;

public class MyBufferedTransfers {
    private BufferedTransfers transfers;

    @BeforeEach
    void setUp() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        /*
         * Trois changements avec la structure :
         * DEP_STATION_ID (U16), ARR_STATION_ID (U16), TRANSFER_MINUTES (U8)
         *
         * 00 01  00 03  05  = Départ 1 -> Arrivée 3 en 5 min
         * 00 02  00 03  07  = Départ 2 -> Arrivée 3 en 7 min
         * 00 03  00 04  0A  = Départ 3 -> Arrivée 4 en 10 min
         */
        byte[] bytes = hexFormat.parseHex("00 01 00 03 05 00 02 00 03 07 00 03 00 04 0A");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        transfers = new BufferedTransfers(buffer);
    }

    /*
     * On a trois changements, donc la taille doit être 3
     */
    @Test
    void size_returnsCorrectSize() {
        assertEquals(3, transfers.size());
    }

    /*
     * Vérifie que depStationId retourne les bons index de départ
     */
    @Test
    void depStationId_returnsCorrectDepartureStation() {
        assertEquals(1, transfers.depStationId(0));
        assertEquals(2, transfers.depStationId(1));
        assertEquals(3, transfers.depStationId(2));
    }

    /*
     * Vérifie que les minutes de transfert sont correctes
     */
    @Test
    void minutes_returnsCorrectTransferTime() {
        assertEquals(5, transfers.minutes(0));
        assertEquals(7, transfers.minutes(1));
        assertEquals(10, transfers.minutes(2));
    }

    /*
     * Vérifie que la méthode minutesBetween retourne la bonne durée
     */
    @Test
    void minutesBetween_returnsCorrectTime() {
        assertEquals(5, transfers.minutesBetween(1, 3));
        assertEquals(7, transfers.minutesBetween(2, 3));
        assertEquals(10, transfers.minutesBetween(3, 4));
    }

    /*
     * Vérifie que minutesBetween lève une exception si aucune correspondance n'est trouvée
     */
    @Test
    void minutesBetween_throwsExceptionForInvalidTransfer() {
        assertThrows(NoSuchElementException.class, () -> transfers.minutesBetween(1, 2)); // Pas de transfert direct
        assertThrows(NoSuchElementException.class, () -> transfers.minutesBetween(4, 1)); // Pas de transfert
    }

    /*
     * Vérifie que arrivingAt retourne l'intervalle empaqueté correct
     */
    @Test
    void arrivingAt_returnsCorrectPackedRange() {
        int rangeForStation3 = transfers.arrivingAt(3);
        assertEquals(0, PackedRange.startInclusive(rangeForStation3));
        assertEquals(2, PackedRange.endExclusive(rangeForStation3));

        int rangeForStation4 = transfers.arrivingAt(4);
        assertEquals(2, PackedRange.startInclusive(rangeForStation4));
        assertEquals(3, PackedRange.endExclusive(rangeForStation4));

        int rangeForStation1 = transfers.arrivingAt(1);
        assertEquals(0, PackedRange.length(rangeForStation1));
    }

    /*
     * Vérifie que les méthodes lèvent une exception pour les index invalides
     */
    @Test
    void methods_throwExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> transfers.depStationId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> transfers.depStationId(3));

        assertThrows(IndexOutOfBoundsException.class, () -> transfers.minutes(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> transfers.minutes(3));

        assertThrows(IndexOutOfBoundsException.class, () -> transfers.arrivingAt(-1));
    }
}
