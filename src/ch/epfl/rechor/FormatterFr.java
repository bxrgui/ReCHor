package ch.epfl.rechor;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.Stop;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe utilitaire finale et non instanciable permettant de formater
 * différents types de données au format textuel.
 * 
 * @author Eliot Gugler
 */
public final  class FormatterFr {

    // Constructeur privé pour empêcher l'instanciation
    private FormatterFr(){}


    /**
     * Retourne la représentation textuelle d'une durée.
     * 
     * @param duration La durée à formater
     * @return Une chaîne de caractères représentant la durée formatée
     */
    public static String formatDuration(Duration duration){
        long hours = duration.toHours();  
        long minutes = duration.minusHours(hours).toMinutes();
        StringBuilder text = new StringBuilder();

        // Evite de convertir des minutes en heure
        if (hours != 0){
            text.append(hours).append(" h ");
        }

        text.append(minutes).append(" min");

        return text.toString();
    }


    /**
     * Retourne la représentation textuelle d'une date et d'une heure.
     *
     * @param dateTime La date et heure à formater
     * @return Une chaîne de caractères représentant la date et l'heure formatées
     */
    public static String formatTime(LocalDateTime dateTime){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H'h'mm"); 
        return dateTime.format(formatter);  
    }


    /**
     * Retourne la représentation textuelle de la voie ou du quai d'un arrêt donné.
     * Retourne une chaîne vide si l'arrêt est une gare ou si le nom de la voie/quai est vide.
     *
     * @param stop L'arrêt dont la voie ou le quai doit être formaté
     * @return Une chaîne de caractères représentant la voie ou le quai, ou une chaîne vide
     */
    public static String formatPlatformName(Stop stop){
        if (stop.platformName() == null || stop.platformName().isEmpty()){ // Retourne une chaîne vide si c'est une gare ou si voie/quai est vide
            return "";
        }

        // Doit retourner "voie" si le premier caractère est un chiffre, ou "quai" s'il n'est pas suivi du nom du quai ou de la voie 
        return (Character.isDigit(stop.platformName().charAt(0)) ? "voie " : "quai ") + stop.platformName();
    }


    /**
     * Retourne la représentation textuelle d'une étape à pied.
     *
     * @param footLeg L'étape à pied à formater
     * @return Une chaîne de caractères représentant l'étape à pied
     */
    public static String formatLeg(Journey.Leg.Foot footLeg){
        StringBuilder text = new StringBuilder();
        text
            .append(footLeg.isTransfer() ? "changement " : "trajet à pied ")
            .append('(')
            .append(formatDuration(footLeg.duration()))
            .append(')');
        
        return text.toString();
    }


    /**
     * Retourne la représentation textuelle d'une étape en transport.
     *
     * @param leg L'étape en transport à formater
     * @return Une chaîne de caractères représentant l'étape en transport
     */
    public static String formatLeg(Journey.Leg.Transport leg){
        StringBuilder text = new StringBuilder();

        // nom de la gare de départ
        text
            .append(formatTime(leg.depTime()))
            .append(' ')
            .append(leg.depStop().name());

        // s'il y a une voie ou un quai de départ l'ajoute
        if (!(formatPlatformName(leg.depStop()).isEmpty())){
            text
                .append(" (")
                .append(formatPlatformName(leg.depStop()))
                .append(')');
        }

        // nom de la gare d'arrivée
        text
            .append(" → ")
            .append(leg.arrStop().name());

        // s'il y a une voie ou un quai d'arrivée l'ajoute
        if (!(formatPlatformName(leg.arrStop()).isEmpty())){
            text
                .append(" (arr. ")
                .append(formatTime(leg.arrTime()))
                .append(' ')
                .append(formatPlatformName(leg.arrStop()))
                .append(')');
        }
        // S'il n'y a pas de voie ou de quai d'arrivée, ajoute juste l'heure d'arrivée
        else{
            text
                .append(" (arr. ")
                .append(formatTime(leg.arrTime()))
                .append(')');
        }

        return text.toString();
    }


    /**
     * Retourne la représentation textuelle d'une étape en transport.
     *
     * @param transportLeg L'étape en transport dont la ligne et la destination doivent être formatées
     * @return Une chaîne de caractères représentant la ligne et la destination
     */
    public static String formatRouteDestination(Journey.Leg.Transport transportLeg){
        StringBuilder text = new StringBuilder();

        text
            .append(transportLeg.route())
            .append(" Direction ")
            .append(transportLeg.destination());

        return text.toString();
    }
}
