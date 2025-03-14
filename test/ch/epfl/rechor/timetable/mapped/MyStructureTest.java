package ch.epfl.rechor.timetable.mapped;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MyStructureTest {

    @Test
    void testTotalSize() {
        Structure s = new Structure(
                Structure.field(0, Structure.FieldType.U8),
                Structure.field(1,Structure.FieldType.U16),
                Structure.field(2, Structure.FieldType.S32)
        );
        assertEquals(7,s.totalSize(),"La taille totale doit être de 7 octets");
    }

    @Test
    void testOffsetCalculation() {
        Structure s = new Structure(
                Structure.field(0, Structure.FieldType.U8),
                Structure.field(1,Structure.FieldType.U16),
                Structure.field(2, Structure.FieldType.S32)
        );

        assertEquals(0, s.offset(0,0));
        assertEquals(1,s.offset(1,0));
        assertEquals(3,s.offset(2,0));

        assertEquals(14, s.offset(0,2));
        assertEquals(14 + 1, s.offset(1,2));
        assertEquals(14 + 3, s.offset(2,2));
    }

    @Test
    void testInvalidFieldOrder() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Structure(
                    Structure.field(1, Structure.FieldType.U8),
                    Structure.field(0,Structure.FieldType.U16)
            );
        });
    }

    @Test
    void testFieldCreationNullType() {
        assertThrows(NullPointerException.class, () -> {
            new Structure(
                    Structure.field(0,null)
            );
        });
    }


}
