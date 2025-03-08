package ch.epfl.rechor.timetable.mapped;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyStructuredBufferTest {
    private StructuredBuffer buffer;
    private static final int ALIAS_ID = 0;
    private static final int STATION_NAME_ID = 1;
    private static final Structure STRUCTURE = new Structure(
            new Structure.Field(ALIAS_ID, Structure.FieldType.U16),
            new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16)
    );

    @BeforeEach
    void setUp() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        buffer = new StructuredBuffer(STRUCTURE, byteBuffer);
    }

    @Test
    void testSize() {
        assertEquals(2, buffer.size());
    }

    @Test
    void testGetU16_ValidValues() {
        assertEquals(5, buffer.getU16(ALIAS_ID, 0));
        assertEquals(4, buffer.getU16(STATION_NAME_ID, 0));
        assertEquals(2, buffer.getU16(ALIAS_ID, 1));
        assertEquals(3, buffer.getU16(STATION_NAME_ID, 1));
    }

    @Test
    void testGetU16_OutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(ALIAS_ID, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(STATION_NAME_ID, -1));
    }

    @Test
    void testGetU8_ValidValues() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("05 04 02 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        StructuredBuffer smallBuffer = new StructuredBuffer(new Structure(
                new Structure.Field(ALIAS_ID, Structure.FieldType.U8),
                new Structure.Field(STATION_NAME_ID, Structure.FieldType.U8)
        ), byteBuffer);
        
        assertEquals(5, smallBuffer.getU8(ALIAS_ID, 0));
        assertEquals(4, smallBuffer.getU8(STATION_NAME_ID, 0));
        assertEquals(2, smallBuffer.getU8(ALIAS_ID, 1));
        assertEquals(3, smallBuffer.getU8(STATION_NAME_ID, 1));
    }

    @Test
    void testGetU8_OutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU8(ALIAS_ID, 2));
    }

    @Test
    void testGetS32_ValidValues() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 05 00 00 00 04 00 00 00 02 00 00 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        StructuredBuffer s32Buffer = new StructuredBuffer(new Structure(
                new Structure.Field(ALIAS_ID, Structure.FieldType.S32),
                new Structure.Field(STATION_NAME_ID, Structure.FieldType.S32)
        ), byteBuffer);
        
        assertEquals(5, s32Buffer.getS32(ALIAS_ID, 0));
        assertEquals(4, s32Buffer.getS32(STATION_NAME_ID, 0));
        assertEquals(2, s32Buffer.getS32(ALIAS_ID, 1));
        assertEquals(3, s32Buffer.getS32(STATION_NAME_ID, 1));
    }

    @Test
    void testGetS32_OutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getS32(ALIAS_ID, 2));
    }
}
