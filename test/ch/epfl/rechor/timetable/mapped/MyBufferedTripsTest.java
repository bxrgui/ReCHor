package ch.epfl.rechor.timetable.mapped;
import ch.epfl.rechor.timetable.Routes;
import ch.epfl.rechor.timetable.Trips;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.sql.Array;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MyBufferedTripsTest {

    private Trips createTrips(int size) {
        List<String> stringTable = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            stringTable.add("Destination" + i);
        }

        ByteBuffer buffer = ByteBuffer.allocate(size * 4);

        for (int i = 0; i < size; i++) {
            buffer.putShort((short) i);
            buffer.putShort((short) i);
        }

        buffer.flip();
        return new BufferedTrips(stringTable, buffer);
    }

    @Test
    void testEmptyTrip() {
        Trips trips = createTrips(0);
        assertEquals(0,trips.size());
        assertThrows(IndexOutOfBoundsException.class, () -> trips.routeId(0));
        assertThrows(IndexOutOfBoundsException.class, () -> trips.destination(0));
    }

    @Test
    void testMultipleTrips() {
        final int numberOfEntries = 101;
        Trips trips = createTrips(numberOfEntries);
        assertEquals(numberOfEntries, trips.size());
        for (int i = 0; i < numberOfEntries; i++) {
            assertEquals(i, trips.routeId(i));
            assertEquals("Destination" + i, trips.destination(i));
        }
    }
 }
