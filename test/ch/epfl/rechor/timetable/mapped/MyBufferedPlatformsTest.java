package ch.epfl.rechor.timetable.mapped;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



public class MyBufferedPlatformsTest {
    private BufferedPlatforms platforms;
    
    @BeforeEach
    void setUp() {
        // Création de la table de chaînes avec des référence aux noms de stations
        List<String> stringTable = List.of("A", "B", "1AB", "70");
        
        
        // Création du buffer en hexadécimal
        HexFormat hexFormat = HexFormat.ofDelimiter(" ");
        /*
         * deux élement
         * element 1 :  00 00 00 04  
         *   -> NAMEID = 00 00  donc l'id 0 du tableau qui est "A"
         *   -> STATION_ID = 00 04  l'id de station qui est 4
         * 
         * element 2 :  00 02 00 03  
         *   -> NAMEID = 00 02  id du tableau qui est "1AB"
         *   -> STATION_ID = 00 03 id de la station qui 3
         * 
         */
        byte[] bytes = hexFormat.parseHex("00 00 00 04 00 02 00 03");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        
        // Initialisation de BufferedPlatforms
        platforms = new BufferedPlatforms(stringTable, buffer);
    }
    
    /*
     * on a deux élement donc on doit obtenir 2
     */
    @Test
    void size_returnsCorrectSize() {
        assertEquals(2, platforms.size());
    }
    
    /*
     * selon la coresspondance des id de NAMEID on doit obtenir :
     *               A qui est le premier élement du tableau donc NAMEID = 0 pour la première station
     *               1AB qui est le troisieme élement du tableau donc NAMEID = 2 pour la deuxième station
     */              
    @Test
    void name_returnsCorrectPlatformName() {
        assertEquals("A", platforms.name(0)); // NAME_ID = 0 dans stringTable
        assertEquals("1AB", platforms.name(1)); // NAME_ID = 2 dans stringTable
    }
    
    /*
     * Pareil on doit obtenir pour STATION_ID:
     *               1 qui est la valeurs pour la première station
     *               3 qui est aussi la valeurs pour la deuxième station
     * 
     */
    @Test
    void stationId_returnsCorrectStationIndex() {
        assertEquals(4, platforms.stationId(0)); // STATION_ID = 1
        assertEquals(3, platforms.stationId(1)); // STATION_ID = 3
    }
    
    /*
     * lance une erreur vue qu'on rentre un id négatif ou qu'on rentre un id supérieur au nombre de stations dans la list pour son NAMEID
     */
    @Test
    void name_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.name(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.name(2));
    }
    
    /*
     * lance une erreur vue qu'on rentre un id négatif ou qu'on rentre un id supérieur au nombre de stations dans la list pour son STATION_ID
     */
    @Test
    void stationId_throwsExceptionForInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.stationId(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> platforms.stationId(2));
    }

    @Test   
    void debugTest(){

    }
}
