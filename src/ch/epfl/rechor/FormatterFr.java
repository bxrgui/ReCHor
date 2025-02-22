package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final  class FormatterFr {
    private FormatterFr(){}

    public static String formatDuration(Duration duration){
        long hours = duration.toHours();  
        long minutes = duration.minusHours(hours).toMinutes();
        StringBuilder text = new StringBuilder();

        if (hours != 0){
            text.append(hours).append(" h ");
        }

        text.append(minutes).append(" min");

        // fonctionne peut etre ou peut etre pas stay tuned chat
        return text.toString();
    }

    public static String formatTime(LocalDateTime dateTime){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H'h'mm");  // on va dire que c'est le plus élégant comme manière de faire
        return dateTime.format(formatter);  
    }

    public static String formatPlatformName(Stop stop){
        if (stop.platformName() == null || stop.platformName().isEmpty()){ // return chain vide si c'est une gare ou si voie/quaie est vide
            return "";
        }

        // doit return voie si premier character est un chiffre ou quai si il n'est pas suivit du nom du quai/voie 
        return (Character.isDigit(stop.platformName().charAt(0)) ? "voie " : "quai ") + stop.platformName();
    }

    public static String formatLeg(Journey.Leg.Foot footLeg){
        StringBuilder text = new StringBuilder();
        text
        .append(footLeg.isTransfer() ? "changement " : "trajet à pied ")
        .append('(')
        .append(formatDuration(footLeg.duration()))
        .append(')');
        
        return text.toString();
    }

    public static String formatLeg(Journey.Leg.Transport leg){
        StringBuilder text = new StringBuilder();

        // nom de la gare de départ
        text
        .append(formatTime(leg.depTime()))
        .append(' ')
        .append(leg.depStop().name());

        // si il y a une voie ou quai de depart
        if (!(formatPlatformName(leg.depStop()).isEmpty())){
            text
            .append(" (")
            .append(formatPlatformName(leg.depStop()))
            .append(')')
            ;
        }

        //flèche et nom de la gare d'arriver
        text
        .append(" → ")
        .append(leg.arrStop().name());

        // si il y a une voie ou quai d'arriver
        if (!(formatPlatformName(leg.arrStop()).isEmpty())){
            text
            .append(" (arr. ")
            .append(formatTime(leg.arrTime()))
            .append(' ')
            .append(formatPlatformName(leg.arrStop()))
            .append(')')
            ;
        }

        // sinon just l'heure d'arriver 
        else{
            text
            .append(" (arr. ")
            .append(formatTime(leg.arrTime()))
            .append(')');
        }

        return text.toString();
    }

    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        StringBuilder text = new StringBuilder();

        text
        .append(transportLeg.route())
        .append(" Direction ")
        .append(transportLeg.destination());

        return text.toString();
    }
}
