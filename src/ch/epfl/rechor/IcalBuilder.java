package ch.epfl.rechor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Classe représentant un bâtisseur d'événements suivant le format iCalendar.
 * Permet de construire des chaînes de caractères conformes au format iCalendar
 * en ajoutant des composants, des champs et des valeurs, tout en respectant une
 * limite de 75 caractères par lignes.
 * 
 * @author Eliot Gugler
 */
public final class IcalBuilder {

    private final ArrayList<Component> ComopnentList = new ArrayList<>();
    private final StringBuilder text = new StringBuilder();

    /**
     * Enumération des composants iCalendar possibles
     */
    public enum Component{
        VCALENDAR,
        VEVENT;
    }

    /**
     * Enumération des noms de champs iCalendar
     */
    public enum Name{
        BEGIN, 
        END, 
        PRODID, 
        VERSION, 
        UID, 
        DTSTAMP, 
        DTSTART, 
        DTEND, 
        SUMMARY, 
        DESCRIPTION;
    }

    /**
     * Ajoute une ligne avec un nom et une valeur de champ, en respectant une limite de 75 caractères par ligne.
     * 
     * @param name Nom du champ
     * @param value Valeur du champ
     * @return L'instance actuelle d'IcalBuilder 
     */
    public IcalBuilder add(Name name, String value){
        // ajout des lignes de text "plié"
        text.append(plieText(name.name() + ":" + value))
        .append("\r\n");
        // return l'instance de construction
        return this;
    }

    /**
     * Ajoute une ligne avec un nom de champ et une valeur de type LocalDateTime, formatée selon les spécifications de iCalendar.
     * 
     * @param name Nom du champ
     * @param dateTime Valeur de la date/heure
     * @return L'instance actuelle d'IcalBuilder
     */
    public IcalBuilder add(Name name, LocalDateTime dateTime){
        // permet d'écrire la suite de charactère selon le pattern comme exigé dans la consign
        String formattedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"));

        // ajouter au text et retur l'instance de construction
        text.append(name.name()).append(":").append(formattedDate)
        .append("\r\n");
        return this;
    }

    /**
     * Commence un composant de iCalendar.
     * 
     * @param component Composant à commencer 
     * @return L'instance actuelle d'IcalBuilder 
     */
    public IcalBuilder begin(Component component){
        // simnple ajout de Begin et du Composant
        text.append(Name.BEGIN.name()).append(":").append(component.name())
        .append("\r\n");

        // ajout des composants commencé pour la méthode end
        ComopnentList.add(component);
        return this;
    }

    /**
     * Termine le dernier composant commencé.
     * 
     * @return L'instance actuelle d'IcalBuilder 
     * @throws IllegalArgumentException Si aucun composant n'a été commencé
     */
    public IcalBuilder end(){
        // s'assure que la list contient un composant begin
        Preconditions.checkArgument(!ComopnentList.isEmpty());
    
        // enlever le composant qui a été terminer de la list 
        Component lastComponent = ComopnentList.removeLast();
    
        // ajout de End avec le dernier composant ajouter donc le plus récent
        text.append(Name.END.name()).append(":").append(lastComponent.name()).append("\r\n");
    
        return this;
    }
    

    /**
     * Construit la chaîne de iCalendar finale.
     * 
     * @return Chaîne de caractères iCalendar générée
     * @throws IllegalArgumentException Si des composants n'ont pas été correctement terminés
     */
    public String build(){
        // s'assure qu'il n'y a plus d'evement commencé par Begin
        Preconditions.checkArgument(ComopnentList.isEmpty());
        return text.toString();
    }

    /**
     * Coupe les lignes de texte en respectant la limite de 75 caractères, en ajoutant des retours à la ligne pliés.
     * 
     * @param textLine Ligne de texte à formater
     * @return Texte plié conformément aux règles de iCalendar
     */
    private String plieText(String textLine) {
        StringBuilder stock = new StringBuilder();
        int countSpace = 0; //

        // tant que la ligne dépasse 75 caractères
        while (textLine.length() + countSpace > 75) {

            stock.append(textLine, 0, 75-countSpace).append("\r\n ");
            textLine = textLine.substring(75 - countSpace); // soustrait les ligne
            countSpace = 1; // on met à 1 pour prendre en compte l'éspace après le retour à la ligne
        }

        // Ajoute la fin du texte restant
        stock.append(textLine);

        return stock.toString();
    }
}
