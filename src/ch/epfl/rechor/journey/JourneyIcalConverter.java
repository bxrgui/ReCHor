package ch.epfl.rechor.journey;

import ch.epfl.rechor.FormatterFr;
import ch.epfl.rechor.IcalBuilder;
import ch.epfl.rechor.IcalBuilder.Name;

import java.time.LocalDateTime;
import java.util.StringJoiner;
import java.util.UUID;

/**
 * Convertit un voyage en une chaîne de caractères au format iCalendar.
 *
 * @author Anas Bergui
 */
public class JourneyIcalConverter {

    /**
     * Constructeur privé pour empêcher l'instanciation de la classe.
     */
    private JourneyIcalConverter() {
    }

    /**
     * Retourne une chaîne de caractères au format iCalendar représentant l'événement qui correspond au voyage donné
     *
     * @param journey Le voyage donné
     * @return une chaîne de caractères au format iCalendar représentant l'événement
     */
    public static String toIcalendar(Journey journey) {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VCALENDAR)
                .add(Name.VERSION, "2.0")
                .add(Name.PRODID, "ReCHor")
                .begin(IcalBuilder.Component.VEVENT)
                .add(Name.UID, UUID.randomUUID().toString())
                .add(Name.DTSTAMP, LocalDateTime.now())
                .add(Name.DTSTART, journey.depTime())
                .add(Name.DTEND, journey.arrTime())
                .add(Name.SUMMARY, journey.legs().getFirst().depStop().name() + " → " +
                        journey.legs().getLast().arrStop().name());

        // Ajout de DESCRIPTION : génération puis ajout de la description
        StringJoiner j = new StringJoiner("\\n");

        for (Journey.Leg leg : journey.legs()) {
            switch (leg) {
                case Journey.Leg.Foot f -> {
                    j.add(FormatterFr.formatLeg(f));
                }
                case Journey.Leg.Transport t -> {
                    j.add(FormatterFr.formatLeg(t));
                }
            }
        }

        builder.add(Name.DESCRIPTION, j.toString())
                .end()
                .end();

        return builder.build();
    }
}
