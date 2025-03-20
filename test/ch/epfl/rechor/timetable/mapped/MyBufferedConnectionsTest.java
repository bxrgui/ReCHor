package ch.epfl.rechor.timetable.mapped;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyBufferedConnectionsTest {
    private BufferedConnections connections;

    @BeforeEach
    void setUp() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        
        /*
         * Trois connexions avec la structure :
         * DEP_STOP_ID (U16) | DEP_MINUTES (U16) | ARR_STOP_ID (U16) | ARR_MINUTES (U16) | TRIP_POS_ID (S32)
         * 
         * Connexion 1 : 00 01 | 00 10 | 00 02 | 00 15 | 00 00 01 05
         *    -> DEP_STOP_ID = 1
         *    -> DEP_MINUTES = 16
         *    -> ARR_STOP_ID = 2
         *    -> ARR_MINUTES = 21
         *    -> TRIP_POS_ID = 24 poids fort (id) = 1   et   les 8 poids faible (pos) = 5
         *    
         * Connexion 2 : 00 03 | 00 20 | 00 04 | 00 25 | 00 00 02 08
         *    -> DEP_STOP_ID = 3
         *    -> DEP_MINUTES = 32
         *    -> ARR_STOP_ID = 4
         *    -> ARR_MINUTES = 37
         *    -> TRIP_POS_ID = 24 poids fort (id) = 2   et   les 8 poids faible (pos) = 8
         *    
         * Connexion 3 : 00 05 | 00 30 | 00 06 | 00 40 | 00 00 03 10
         *    -> DEP_STOP_ID = 5
         *    -> DEP_MINUTES = 48
         *    -> ARR_STOP_ID = 6
         *    -> ARR_MINUTES = 64
         *    -> TRIP_POS_ID = 24 poids fort (id) = 3   et   les 8 poids faible (pos) = 16
         */
        byte[] bytes = hexFormat.parseHex(
                "00 01 00 10 00 02 00 15 00 00 01 05 " +
                "00 03 00 20 00 04 00 25 00 00 02 08 " +
                "00 05 00 30 00 06 00 40 00 00 03 10"
        );
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        /*
         * connection suivante avec 1 2 et 3
         * TODO: esque quand ils disent : "la première liaison d'une course ayant l'index 0" si c'est informatif ou à implémenter
         */
        byte[] succbytes = hexFormat.parseHex(
                "00 00 00 01 00 00 00 02 00 00 00 03"
        );
        ByteBuffer succBuffer = ByteBuffer.wrap(succbytes);


        connections = new BufferedConnections(buffer, succBuffer);
    }

    @Test
    void size_returnsCorrectSize() {
        assertEquals(3, connections.size());
    }

    @Test
    void depStopId_returnsCorrectDepartureStationId() {
        assertEquals(1, connections.depStopId(0));
        assertEquals(3, connections.depStopId(1));
        assertEquals(5, connections.depStopId(2));
    }

    @Test
    void depMins_returnsCorrectDepartureMinutes() {
        assertEquals(16, connections.depMins(0));
        assertEquals(32, connections.depMins(1));
        assertEquals(48, connections.depMins(2));
    }

    @Test
    void arrStopId_returnsCorrectArrivalStationId() {
        assertEquals(2, connections.arrStopId(0));
        assertEquals(4, connections.arrStopId(1));
        assertEquals(6, connections.arrStopId(2));
    }

    @Test
    void arrMins_returnsCorrectArrivalMinutes() {
        assertEquals(21, connections.arrMins(0));
        assertEquals(37, connections.arrMins(1));
        assertEquals(64, connections.arrMins(2));
    }

    @Test
    void tripId_returnsCorrectTripId() {
        assertEquals(1, connections.tripId(0));
        assertEquals(2, connections.tripId(1));
        assertEquals(3, connections.tripId(2));
    }

    @Test
    void tripPos_returnsCorrectTripPosition() {
        assertEquals(5, connections.tripPos(0));
        assertEquals(8, connections.tripPos(1));
        assertEquals(16, connections.tripPos(2));
    }

    @Test
    void nextConnectionId_returnsCorrectNextConnection() {
        assertEquals(1, connections.nextConnectionId(0));
        assertEquals(2, connections.nextConnectionId(1));
        assertEquals(3, connections.nextConnectionId(2)); 
    }

    @Test
    void depStopId_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.depStopId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.depStopId(3));
    }

    @Test
    void depMins_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.depMins(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.depMins(3));
    }

    @Test
    void arrStopId_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.arrStopId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.arrStopId(3));
    }

    @Test
    void arrMins_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.arrMins(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.arrMins(3));
    }

    @Test
    void tripId_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.tripId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.tripId(3));
    }

    @Test
    void tripPos_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.tripPos(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.tripPos(3));
    }

    @Test
    void nextConnectionId_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> connections.nextConnectionId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> connections.nextConnectionId(3));
    }
}
