package ch.epfl.rechor;

import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class MyIcalBuilderTest {

    @Test
    public void testIcalBuilder() {
        IcalBuilder builder = new IcalBuilder();
        
        builder.begin(IcalBuilder.Component.VCALENDAR)
               .add(IcalBuilder.Name.VERSION, "2.0")
               .add(IcalBuilder.Name.PRODID, "ReCHor")
               .begin(IcalBuilder.Component.VEVENT)
               .add(IcalBuilder.Name.UID, "bbff399f-d276-4052-8798-9c2f227353de")
               .add(IcalBuilder.Name.DTSTAMP, LocalDateTime.of(2025, 2, 16, 18, 27, 50))
               .add(IcalBuilder.Name.DTSTART, LocalDateTime.of(2025, 2, 18, 16, 13, 0))
               .add(IcalBuilder.Name.DTEND, LocalDateTime.of(2025, 2, 18, 17, 57, 0))
               .add(IcalBuilder.Name.SUMMARY, "Ecublens VD, EPFL → Gruyères")
               .add(IcalBuilder.Name.DESCRIPTION, 
                    "16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\n" +
                    "trajet à pied (3 min)\n" +
                    "16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\n" +
                    "changement (5 min)\n" +
                    "16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\n" +
                    "changement (3 min)\n" +
                    "17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\n" +
                    "changement (3 min)\n" +
                    "17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)")
               .end()
               .end();

        String expectedIcal = 
            "BEGIN:VCALENDAR\r\n" +
            "VERSION:2.0\r\n" +
            "PRODID:ReCHor\r\n" +
            "BEGIN:VEVENT\r\n" +
            "UID:bbff399f-d276-4052-8798-9c2f227353de\r\n" +
            "DTSTAMP:20250216T182750\r\n" +
            "DTSTART:20250218T161300\r\n" +
            "DTEND:20250218T175700\r\n" +
            "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
            "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\n" +
            " trajet à pied (3 min)\n" +
            " 16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\n" +
            " changement (5 min)\n" +
            " 16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\n" +
            " changement (3 min)\n" +
            " 17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\n" +
            " changement (3 min)\n" +
            " 17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n" +
            "END:VEVENT\r\n" +
            "END:VCALENDAR\r\n";

        assertEquals(expectedIcal, builder.build());
    }

    @Test
    public void testEndWithoutBeginThrowsException() {
        IcalBuilder builder = new IcalBuilder();
        assertThrows(IllegalArgumentException.class, builder::end);
    }

    @Test
    public void testBuildWithoutClosingThrowsException() {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VCALENDAR);
        assertThrows(IllegalArgumentException.class, builder::build);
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
