package ch.epfl.rechor.timetable.mapped;
import ch.epfl.rechor.journey.Vehicle;
import ch.epfl.rechor.timetable.Routes;
import org.junit.jupiter.api.Test;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MyBufferedRoutesTest {

    @Test
    void testEmptyRoutes() {
        List<String> stringTable = new ArrayList<>();

        ByteBuffer buffer = ByteBuffer.allocate(0);

        Routes routes = new BufferedRoutes(stringTable,buffer);
        assertEquals(0,routes.size());
        assertThrows(IndexOutOfBoundsException.class, () -> routes.vehicle(0));
        assertThrows(IndexOutOfBoundsException.class, () -> routes.name(0));
    }

    @Test
    void testSingleEntry() {
        List<String> stringTable = new ArrayList<>();
        stringTable.add("Route0");

        int vehicleCode = Vehicle.TRAIN.ordinal();
        int nameIndex = 0;

        ByteBuffer buffer = ByteBuffer.allocate(3);
        buffer.put((byte)vehicleCode);
        buffer.putShort((short) nameIndex);
        buffer.flip();

        Routes route = new BufferedRoutes(stringTable, buffer);
        assertEquals(1, route.size());
        assertEquals(Vehicle.TRAIN,route.vehicle(0));
        assertEquals("Route0", route.name(0));
    }

    private Routes createRoute(int size) {
        List<String> stringTable = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            stringTable.add("Route" + i);
        }
        ByteBuffer buffer = ByteBuffer.allocate(size * 3);
        for (int i = 0; i < size; i++) {
            int vehicleCode = i % Vehicle.values().length;
            buffer.put((byte) vehicleCode);
            buffer.putShort((short) i);
        }

        buffer.flip();
        return new BufferedRoutes(stringTable, buffer);
    }
    @Test
    void testMultipleEntries() {
        final int size = 100;
        Routes route = createRoute(size);
        assertEquals(size,route.size());

        for (int i = 0; i < size; i++) {
            int expectedCode = i % Vehicle.values().length;
            Vehicle expectedVehicle = Vehicle.values()[expectedCode];
            String name = "Route" + i;
            assertEquals(expectedVehicle,route.vehicle(i));
            assertEquals(name,route.name(i));
        }
    }

    @Test
    void testOutOfBoundAccess() {
        final int size = 50;
        Routes route = createRoute(50);

        assertThrows(IndexOutOfBoundsException.class, () -> route.vehicle(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> route.name(-1));

        assertThrows(IndexOutOfBoundsException.class, () -> route.vehicle(size));
        assertThrows(IndexOutOfBoundsException.class, () -> route.name(size));
    }
 }
