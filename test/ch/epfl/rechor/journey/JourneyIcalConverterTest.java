package ch.epfl.rechor.journey;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JourneyIcalConverterTest {

    @Test
    void exempleTest(){
        // création des stops
        Stop epfl = new Stop("Ecublens VD, EPFL", "",0,0);
        Stop renensGare = new Stop("Renens VD, gare","",0,0);
        Stop renensVD4 = new Stop("Renens VD","4",0,0);
        Stop Lausanne1 = new Stop("Lausanne","5",0,0);
        Stop Lausanne2 = new Stop("Lausanne","1",0,0);
        Stop Romont2 = new Stop("Romont FR","2",0,0);
        Stop Romont1 = new Stop("Romont FR","1",0,0);
        Stop Bulle2 = new Stop("Bulle","2",0,0);
        Stop Bulle4 = new Stop("Bulle","4",0,0);
        Stop Gruyères = new Stop("Gruyères","2",0,0);
        // étapes du voyage
        Journey.Leg leg1 = new Journey.Leg.Transport(epfl, LocalDateTime.of(2025,2,18,16,13),renensGare,LocalDateTime.of(2025,2,18,16,19), List.of(), Vehicle.METRO,"","Renens VD, gare");
        Journey.Leg leg2 = new Journey.Leg.Foot(renensGare,LocalDateTime.of(2025,2,18,16,19),renensVD4,LocalDateTime.of(2025,2,18,16,22));
        Journey.Leg leg3 = new Journey.Leg.Transport(renensVD4,LocalDateTime.of(2025,2,18,16,26),Lausanne1,LocalDateTime.of(2025,2,18,16,33),List.of(),Vehicle.TRAIN,"R4","Bex");
        Journey.Leg leg4 = new Journey.Leg.Foot(Lausanne1,LocalDateTime.of(2025,2,18,16,33),Lausanne2,LocalDateTime.of(2025,2,18,16,38));
        Journey.Leg leg5 = new Journey.Leg.Transport(Lausanne2,LocalDateTime.of(2025,2,18,16,40),Romont2,LocalDateTime.of(2025,2,18,17,13),List.of(),Vehicle.TRAIN,"IR 15","Luzern");
        Journey.Leg leg6 = new Journey.Leg.Foot(Romont2,LocalDateTime.of(2025,2,18,17,13),Romont1,LocalDateTime.of(2025,2,18,17,16));
        Journey.Leg leg7 = new Journey.Leg.Transport(Romont1,LocalDateTime.of(2025,2,18,17,22),Bulle2,LocalDateTime.of(2025,2,18,17,41),List.of(),Vehicle.TRAIN,"IR 15","Luzern");
        Journey.Leg leg8 = new Journey.Leg.Foot(Bulle2,LocalDateTime.of(2025,2,18,17,41),Bulle4,LocalDateTime.of(2025,2,18,17,44));
        Journey.Leg leg9 = new Journey.Leg.Transport(Bulle4,LocalDateTime.of(2025,2,18,17,50),Gruyères,LocalDateTime.of(2025,2,18,17,57),List.of(),Vehicle.TRAIN,"IR 15","Luzern");

        Journey voyage = new Journey(List.of(leg1,leg2,leg3,leg4,leg5,leg6,leg7,leg8,leg9));
        String voyageString = JourneyIcalConverter.toIcalendar(voyage);
        String[] lignes = JourneyIcalConverter.toIcalendar(voyage).split("\\r?\\n");
        assertEquals("BEGIN:VCALENDAR",lignes[0]);
        assertEquals("VERSION:2.0",lignes[1]);
        assertEquals("PRODID:ReCHor",lignes[2]);
        assertEquals("BEGIN:VEVENT",lignes[3]);
        assertEquals("DTSTART:20250218T161300",lignes[6]);
        assertEquals("DTEND:20250218T175700",lignes[7]);
        assertEquals("SUMMARY:Ecublens VD, EPFL → Gruyères",lignes[8]);
        assertEquals("DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet ",lignes[9]);
        assertEquals(" à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc",lignes[10]);
        assertEquals(" hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)",lignes[11]);
        assertEquals(" \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)",lignes[12]);
        assertEquals(" \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)",lignes[13]);
        assertEquals("END:VEVENT",lignes[14]);
        assertEquals("END:VCALENDAR",lignes[15]);
    }
}
