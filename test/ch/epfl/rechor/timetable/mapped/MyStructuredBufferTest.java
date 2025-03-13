package ch.epfl.rechor.timetable.mapped;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.util.HexFormat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyStructuredBufferTest {
    /*
     * création d'un tableau contenant les élement de type [ALIAS_ID U16, STATION_NAME_ID U16]
     * avec donc ALIAS_ID en première position (id = 0) 
     * et STATION_NAME_ID en deuxième position (id = 1)
     * 
     */
    private StructuredBuffer buffer;
    private static final int ALIAS_ID = 0;
    private static final int STATION_NAME_ID = 1;
    private static final Structure STRUCTURE = new Structure(
            new Structure.Field(ALIAS_ID, Structure.FieldType.U16),
            new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16)
    );

    /*
     * format Hexadecimal qui permet à la création d'une list aplatie comme cela [00 05 00 04 | 00 02 00 03]
     * ou l'on a :  00 05 pour ALIAS_ID du premier élement              donc ALIAS_ID        = 5 (élement 1er)
     *              00 04 pour STATION_NAME_ID du premier élement       donc STATION_NAME_ID = 4 (élement 1er)
     *              00 02 pour ALIAS_ID du deuxième élement             ALIAS_ID             = 2 (élement 2eme)
     *              00 03 pour STATION_NAME_ID du deuxième élement      STATION_NAME_ID      = 3 (élement 2eme)
     */
    @BeforeEach
    void setUp() {
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00 04 00 02 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        buffer = new StructuredBuffer(STRUCTURE, byteBuffer);
    }

    /*
     * on a 2 élement donc on doit avoir une taille de 2 (logique)
     */
    @Test
    void testSize() {
        assertEquals(2, buffer.size());
    }

    /*
     * 
     */
    @Test
    void testGetU16_ValidValues() {
        // ALIAS_ID du 1er élement doit étre 5 et STATION_NAME_ID doit étre 4
        assertEquals(5, buffer.getU16(ALIAS_ID, 0));
        assertEquals(4, buffer.getU16(STATION_NAME_ID, 0));
        // ALIAS_ID du 2eme élement doit étre 2 et STATION_NAME_ID doit étre 3
        assertEquals(2, buffer.getU16(ALIAS_ID, 1));
        assertEquals(3, buffer.getU16(STATION_NAME_ID, 1));
    }

    /*
     *  envoie une erreur si l'id existe pas, soit parce qu'il est négatif ou trop grand
     */
    @Test
    void testGetU16_OutOfBounds() {
        // Champ ou field qui n'existe pas car on en a que deux pour ALIAS_ID = 0 et STATION_NAME_ID = 1
        final int CHAMP_QUI_NEXISTE_PAS = 2;
        final int CHAMP_QUI_NEXISTE_PAS_MAIS_NEGATIF = -2;
        // lance une erreur vue qu'il n'y a que 2 élement 
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(ALIAS_ID, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(STATION_NAME_ID, -1));
        // lance donc une erreur vue qu'un est négatif et l'autre trop grand car on a que 2 champs
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(CHAMP_QUI_NEXISTE_PAS, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> buffer.getU16(CHAMP_QUI_NEXISTE_PAS_MAIS_NEGATIF, 1));
    }


    @Test
    void testGetU8_ValidValues() {
        /*
         * ici on à 3 élements toujous pour un tableau avec 2 champs [ALIAS_ID, STATION_NAME_ID] mais en format U8 cette fois
         * donc on a : 05  pour ALIAS_ID du premier élement
         *             04  pour STATION_NAME_ID du premier élement
         *             02  pour ALIAS_ID du deuxième element
         *             03  pour STATION_NAME_ID du deuxième element
         *             06  pour ALIAS_ID du troisieme element
         *             07  pour STATION_NAME_ID du troisieme element 
         */
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("05 04 02 03 06 07");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        StructuredBuffer smallBuffer = new StructuredBuffer(new Structure(
                new Structure.Field(ALIAS_ID, Structure.FieldType.U8),
                new Structure.Field(STATION_NAME_ID, Structure.FieldType.U8)
        ), byteBuffer);
        

        // pour le premier element on doit avoir ALIAS_ID = 5 et STATION_NAME_ID = 4
        assertEquals(5, smallBuffer.getU8(ALIAS_ID, 0));
        assertEquals(4, smallBuffer.getU8(STATION_NAME_ID, 0));
        // pour le deuxieme on doit avoir ALIAS_ID = 2 et STATION_NAME_ID = 3
        assertEquals(2, smallBuffer.getU8(ALIAS_ID, 1));
        assertEquals(3, smallBuffer.getU8(STATION_NAME_ID, 1));
        // et pour le troisieme on doit avoir ALIAS_ID = 6 et STATION_NAME_IE = 7
        assertEquals(6, smallBuffer.getU8(ALIAS_ID, 2));
        assertEquals(7, smallBuffer.getU8(STATION_NAME_ID, 2));
    }

    @Test
    void testGetS32_ValidValues() {
        /*
         * ici on à 2 élements toujous pour un tableau avec 2 champs [ALIAS_ID, STATION_NAME_ID] mais en format S32 cette fois
         * donc on a : 00 00 00 05  pour ALIAS_ID du premier élement
         *             00 00 00 04  pour STATION_NAME_ID du premier élement
         *             00 00 00 02  pour ALIAS_ID du deuxième element
         *             00 00 00 03  pour STATION_NAME_ID du deuxième element
         */
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 05 00 00 00 04 00 00 00 02 00 00 00 03");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        StructuredBuffer s32Buffer = new StructuredBuffer(new Structure(
                new Structure.Field(ALIAS_ID, Structure.FieldType.S32),
                new Structure.Field(STATION_NAME_ID, Structure.FieldType.S32)
        ), byteBuffer);
        
        // donc pour le premier element on doit avoir  ALIAS_ID = 5 et  STATION_NAME_ID = 4
        assertEquals(5, s32Buffer.getS32(ALIAS_ID, 0));
        assertEquals(4, s32Buffer.getS32(STATION_NAME_ID, 0));
        // et pour le deuxieme on doit avoir ALIAS_ID = 2 et STATION_NAME_ID = 3
        assertEquals(2, s32Buffer.getS32(ALIAS_ID, 1));
        assertEquals(3, s32Buffer.getS32(STATION_NAME_ID, 1));
    }

    @Test
    void testGetALL_ValidValues() {
        final int SCOND_NAME_ID = 2;
        /*
         * ici on à 1 seul élements mais pour un tableau avec 3 champs [ALIAS_ID, STATION_NAME_ID, SCOND_NAME_ID] en U8, U16 et S32
         * donc on a : 00 00 00 05  pour ALIAS_ID du premier élement
         *             00 03        pour STATION_NAME_ID du premier élement
         *             01           pour SCOND_NAME_ID du deuxième element
         */
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 00 00 05 00 03 01");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        StructuredBuffer Buffer = new StructuredBuffer(new Structure(
                new Structure.Field(ALIAS_ID, Structure.FieldType.S32),
                new Structure.Field(STATION_NAME_ID, Structure.FieldType.U16),
                new Structure.Field(SCOND_NAME_ID, Structure.FieldType.U8)
        ), byteBuffer);
        
        // donc pour cette element on doit avoir  ALIAS_ID = 5 et  STATION_NAME_ID = 3 et SCOND_NAME_ID = 1
        assertEquals(5, Buffer.getS32(ALIAS_ID, 0));
        assertEquals(3, Buffer.getU16(STATION_NAME_ID, 0));
        assertEquals(1, Buffer.getU8(SCOND_NAME_ID, 0));

    }

    /*
     * Lance une erreur car le nombre d'élements de byteBuffer (3) n'est pas un multiple de ceux de STRUCTURE (2)
     */
    @Test
    void excpetionThrowBuilder(){
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        byte[] bytes = hexFormat.parseHex("00 05 00");
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        assertThrows(IllegalArgumentException.class, () -> buffer = new StructuredBuffer(STRUCTURE, byteBuffer));
    }

}
