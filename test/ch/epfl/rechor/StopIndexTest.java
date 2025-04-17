package ch.epfl.rechor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StopIndexTest {

    // Test data
    private static final List<String> MAIN_STOPS = List.of(
        "Mézières FR, village",
        "Mézières VD, village",
        "Mézery-près-Donneloye, village",
        "Charleville-Mézières",
        "Lausanne",
        "Renens VD",
        "Genève"
    );
    
    private static final Map<String, String> ALTERNATE_NAMES = Map.of(
        "Losanna", "Lausanne",
        "Geneve", "Genève",
        "Renens", "Renens VD"
    );

    private final StopIndex stopIndex = new StopIndex(MAIN_STOPS, ALTERNATE_NAMES);

    
    @Test
    public void testExactMatch() {
        List<String> results = stopIndex.stopsMatching("Lausanne", 5);
        assertEquals(List.of("Lausanne"), results);
    }

    @Test
    public void testAlternateName() {
        List<String> results = stopIndex.stopsMatching("Losanna", 5);
        assertEquals(List.of("Lausanne"), results);
    }

    @Test
    public void testCaseInsensitive() {
        List<String> results = stopIndex.stopsMatching("lausanne", 5);
        assertEquals(List.of("Lausanne"), results);
    }

    @Test
    public void testAccentInsensitive() {
        List<String> results = stopIndex.stopsMatching("Mezieres", 5);
        assertTrue(results.contains("Mézières FR, village"));
        assertTrue(results.contains("Mézières VD, village"));
        assertTrue(results.contains("Charleville-Mézières"));
    }

    @Test
    public void testPartialQuery() {
        List<String> results = stopIndex.stopsMatching("mez vil", 10);
        assertEquals(4, results.size());
        // Should be sorted by relevance
        assertEquals("Mézières FR, village", results.get(0));
        assertEquals("Mézières VD, village", results.get(1));
        assertEquals("Mézery-près-Donneloye, village", results.get(2));
        assertEquals("Charleville-Mézières", results.get(3));
    }

    @Test
    public void testQueryOrderDoesNotMatter() {
        List<String> results1 = stopIndex.stopsMatching("mez vil", 10);
        List<String> results2 = stopIndex.stopsMatching("vil mez", 10);
        assertEquals(results1, results2);
    }

    @Test
    public void testCaseSensitiveWhenUpperCasePresent() {
        List<String> results = stopIndex.stopsMatching("MeZ", 10);
        // Should not match "méz" because of the uppercase Z in query
        assertFalse(results.contains("Mézières FR, village"));
    }

    @Test
    public void testAccentSensitiveWhenAccentPresent() {
        List<String> results = stopIndex.stopsMatching("mèz", 10);
        // Should not match "méz" because query has è specifically
        assertFalse(results.contains("Mézières FR, village"));
    }

    @Test
    public void testLimitResults() {
        List<String> results = stopIndex.stopsMatching("mez", 2);
        assertEquals(2, results.size());
    }

    @Test
    public void testNoDuplicates() {
        // Both main name and alternate name point to same stop
        List<String> results = stopIndex.stopsMatching("Renens", 10);
        assertEquals(1, results.size());
        assertEquals("Renens VD", results.get(0));
    }

    @Test
    public void testNoMatch() {
        List<String> results = stopIndex.stopsMatching("xyz", 10);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testEmptyQuery() {
        List<String> results = stopIndex.stopsMatching("", 10);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testSpecialCharacters() {
        // Test with a stop containing special characters
        StopIndex specialStopIndex = new StopIndex(
            List.of("St-Gingolph", "St-Légier"),
            Map.of()
        );
        
        List<String> results1 = specialStopIndex.stopsMatching("ging", 10);
        assertEquals(List.of("St-Gingolph"), results1);
        
        List<String> results2 = specialStopIndex.stopsMatching("leg", 10);
        assertEquals(List.of("St-Légier"), results2);
    }
}
