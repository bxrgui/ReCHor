package ch.epfl.rechor.timetable.mapped;
import static org.junit.jupiter.api.Assertions.*;

import ch.epfl.rechor.timetable.StationAliases;
import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;


public class MyBufferedStationAliasesTest {

    @Test
    void testBufferedStationAliases() {
        List<String> stringTable = List.of("Losanna","Lausanne");

        ByteBuffer buffer = ByteBuffer.allocate(4);

        buffer.putShort((short) 0);
        buffer.putShort((short) 1);
        buffer.flip();

        StationAliases aliases = new BufferedStationAliases(stringTable,buffer);

        assertEquals(1,aliases.size(), "La taille devrait être 1");
        assertEquals("Losanna",aliases.alias(0),"L'alias doit être 'Losanna'");
        assertEquals("Lausanne",aliases.stationName(0),"Le nom de gare doit être 'Lausanne'");
    }

    @Test
    void testMultipleEntries() {
        final int size = 101;

        List<String> stringTable = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            stringTable.add("alias" + i);
        }

        for (int i = 0; i < size; i++) {
            stringTable.add("station" + i);
        }

        ByteBuffer buffer = ByteBuffer.allocate(size * 4);
        for (int i = 0; i < size; i++) {
            buffer.putShort((short)i);
            buffer.putShort((short) (i + size));
        }
        buffer.flip();

        StationAliases aliases = new BufferedStationAliases(stringTable,buffer);

        assertEquals(size,aliases.size(), "La taille doit être " + size + ".");

        for(int i = 0; i < size; i++) {
            String expectedAlias = "alias" + i;
            String expectedStationName = "station" + i;

            assertEquals(expectedAlias, aliases.alias(i));
            assertEquals(expectedStationName, aliases.stationName(i));
        }

        assertThrows(IndexOutOfBoundsException.class, () -> aliases.alias(size));
        assertThrows(IndexOutOfBoundsException.class, () -> aliases.stationName(size));
    }
}
