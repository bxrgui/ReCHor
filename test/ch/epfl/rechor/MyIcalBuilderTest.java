package ch.epfl.rechor;

import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyIcalBuilderTest {

    private IcalBuilder builder;

    // se lance avant chaque test
    @BeforeEach
    void setUp() {
        builder = new IcalBuilder();
    }

    /*
     * test si le format add fonctionne avec les mot clé
     */
    @Test
    void testAddStringValue() {
        builder.add(IcalBuilder.Name.SUMMARY, "Réunion importante");
        String expected = "SUMMARY:Réunion importante\r\n";
        assertEquals(expected, builder.build());
    }

    /*
     * test si le format de date fonctionne comme dans le 2.1.6
     */
    @Test
    void testAddDateTimeValue() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 2, 18, 16, 13);
        builder.add(IcalBuilder.Name.DTSTART, dateTime);
        String expected = "DTSTART:20250218T161300\r\n";
        assertEquals(expected, builder.build());
    }

    /*
     * test si le forma begin cloturer par end fonctionne
     */
    @Test
    void testBeginAndEndComponent() {
        builder.begin(IcalBuilder.Component.VCALENDAR)
               .begin(IcalBuilder.Component.VEVENT)
               .end()
               .end();
        String expected = "BEGIN:VCALENDAR\r\nBEGIN:VEVENT\r\nEND:VEVENT\r\nEND:VCALENDAR\r\n";
        assertEquals(expected, builder.build());
    }

    /*
     * test si on fait la fonction end alors qu'il n'y a pas eu de begin alors une erreur doit étre lancé
     */
    @Test
    void testEndWithoutBeginThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> builder.end());
    }

    /*
     * test si une erreur est lancé alors qu'un appel à begin n'a pas été cloturer par un appel à end
     */
    @Test
    void testBuildWithUnclosedComponentThrowsException() {
        builder.begin(IcalBuilder.Component.VCALENDAR);
        assertThrows(IllegalArgumentException.class, () -> builder.build());
    }

    /*
     * test si le pliage se fait 1 foirs arpès 75 caractère
     */
    @Test
    void testLineFolding() {
        String longSummary = "Ce texte dépasse les 75 caractères pour tester le pliage de ligne automatique dans la norme iCalendar.";
        builder.add(IcalBuilder.Name.DESCRIPTION, longSummary);

        String expected = "DESCRIPTION:Ce texte dépasse les 75 caractères pour tester le pliage de lig\r\n ne automatique dans la norme iCalendar.\r\n";
        assertEquals(expected, builder.build());
    }

    /*
     * test si le pliage fonctionne quand il y a moins de 75 caractères
     */
    @Test
    void testNoNeedToLineFolding() {
        String longSummary = "Ce texte fait moins de 75 caractères";
        builder.add(IcalBuilder.Name.DESCRIPTION, longSummary);

        String expected = "DESCRIPTION:Ce texte fait moins de 75 caractères\r\n";
        assertEquals(expected, builder.build());
    }

    /*
     * test si le pliage fonctionne plusieur fois sur des texts plus longs
     */
    @Test
    void testLineFoldingLarger() {
        String longSummary = "Ce texte dépasse deux fois les 75 caractères pour tester le pliage de ligne automatique dans la norme iCalendar pour verifier si le pliage ce fait sur des texts plus longs.";
        builder.add(IcalBuilder.Name.DESCRIPTION, longSummary);

        String expected = "DESCRIPTION:Ce texte dépasse deux fois les 75 caractères pour tester le pli\r\n age de ligne automatique dans la norme iCalendar pour verifier si le pliag\r\n e ce fait sur des texts plus longs.\r\n";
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
