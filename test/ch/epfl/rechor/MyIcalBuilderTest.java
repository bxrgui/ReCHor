package ch.epfl.rechor;

import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyIcalBuilderTest {

    private IcalBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new IcalBuilder();
    }

    @Test
    void testAddStringValue() {
        builder.add(IcalBuilder.Name.SUMMARY, "Réunion importante");
        String expected = "SUMMARY:Réunion importante\r\n";
        assertEquals(expected, builder.build());
    }

    @Test
    void testAddDateTimeValue() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 2, 18, 16, 13);
        builder.add(IcalBuilder.Name.DTSTART, dateTime);
        String expected = "DTSTART:20250218T161300\r\n";
        assertEquals(expected, builder.build());
    }

    @Test
    void testBeginAndEndComponent() {
        builder.begin(IcalBuilder.Component.VCALENDAR)
               .begin(IcalBuilder.Component.VEVENT)
               .end()
               .end();
        String expected = "BEGIN:VCALENDAR\r\nBEGIN:VEVENT\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n";
        assertEquals(expected, builder.build());
    }

    @Test
    void testEndWithoutBeginThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> builder.end());
    }

    @Test
    void testBuildWithUnclosedComponentThrowsException() {
        builder.begin(IcalBuilder.Component.VCALENDAR);
        assertThrows(IllegalArgumentException.class, () -> builder.build());
    }

    //TODO: verifier avec de plus long pliage 
    //TODO: comprendre si les retours à lignes compte comme des characteres
    //TODO: un truc que j'ai oublié 
    @Test
    void testLineFolding() {
        String longSummary = "Ce texte dépasse les 75 caractères pour tester le pliage de ligne automatique dans la norme iCalendar.";
        builder.add(IcalBuilder.Name.DESCRIPTION, longSummary);

        String expected = "DESCRIPTION:Ce texte dépasse les 75 caractères pour tester le pliage de lig\r\n ne automatique dans la norme iCalendar.\r\n";
        assertEquals(expected, builder.build());
    }

    @Test
    void testAdd() {

    }

    @Test
    void testAdd2() {

    }

    @Test
    void testBegin() {

    }

    @Test
    void testBuild() {

    }

    @Test
    void testEnd() {

    }
}
