package ch.epfl.rechor.timetable.mapped;
import ch.epfl.rechor.timetable.Stations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class MyBufferedStationsTest {

    @Test
    void testMultipleEntries() {
        final int size = 101;

        List<String> stringTable = new ArrayList<>();

        for(int i = 0; i < size; i++) {
            stringTable.add("Station" + i);
        }

        ByteBuffer buffer = ByteBuffer.allocate(size * 10);

        for(int i = 0; i < size; i++) {
            buffer.putShort((short)i);
            buffer.putInt(i);
            buffer.putInt(i*2);
        }

        buffer.flip();

        Stations stations = new BufferedStations(stringTable,buffer);

        assertEquals(size, stations.size());

        double tol = 1e-6;

        for (int i = 0; i < size; i++) {
            String expectedName = "Station" + i;
            assertEquals(expectedName,stations.name(i));

            double expectedLongitude = 360 * Math.scalb(i,-32);
            double expectedLatitude = 360 * Math.scalb(2 * i, -32);

            assertEquals(expectedLongitude, stations.longitude(i),tol);
            assertEquals(expectedLatitude, stations.latitude(i),tol);
        }

        assertThrows(IndexOutOfBoundsException.class,() -> stations.name(size));
        assertThrows(IndexOutOfBoundsException.class,() -> stations.longitude((size)));
        assertThrows(IndexOutOfBoundsException.class, () -> stations.latitude(size));
    };
}
