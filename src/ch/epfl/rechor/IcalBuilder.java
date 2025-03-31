package ch.epfl.rechor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Classe représentant un bâtisseur d'événements suivant le format iCalendar.
 * Permet de construire des chaînes de caractères conformes au format iCalendar
 * en ajoutant des composants, des champs et des valeurs, tout en respectant une
 * limite de 75 caractères par ligne.
 * 
 * @author Eliot Gugler
 */
public final class IcalBuilder {

    private final ArrayList<Component> ComponentList = new ArrayList<>();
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
        // Ajout des lignes de texte "plié"
        text
            .append(plieText(name.name() + ":" + value))
            .append("\r\n");
        // Retourne l'instance de construction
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
        // Permet d'écrire la suite de caractères selon le pattern comme exigé dans la consigne
        String formattedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"));

        // Ajouter au texte et retourner l'instance de construction
        text
            .append(name.name())
            .append(":")
            .append(formattedDate)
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
        // Simple ajout de Begin et du Composant
        text
            .append(Name.BEGIN.name())
            .append(":")
            .append(component.name())
            .append("\r\n");

        // Ajout des composants commencés pour la méthode end
        ComponentList.add(component);
        return this;
    }


    /**
     * Termine le dernier composant commencé.
     * 
     * @return L'instance actuelle d'IcalBuilder 
     * @throws IllegalArgumentException Si aucun composant n'a été commencé
     */
    public IcalBuilder end(){
        // S'assure que la liste contient un composant begin
        Preconditions.checkArgument(!ComponentList.isEmpty());
        
        // Enlève le composant qui a été terminé de la liste 
        Component lastComponent = ComponentList.removeLast();
        
        // Ajout de End avec le dernier composant ajouté, donc le plus récent
        text
            .append(Name.END.name())
            .append(":")
            .append(lastComponent.name())
            .append("\r\n");
        
        return this;
    }


    /**
     * Construit la chaîne de iCalendar finale.
     * 
     * @return Chaîne de caractères iCalendar générée
     * @throws IllegalArgumentException Si des composants n'ont pas été correctement terminés
     */
    public String build(){
        // S'assure qu'il n'y a plus d'événement commencé par Begin
        Preconditions.checkArgument(ComponentList.isEmpty());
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
        int countSpace = 0; 

        // Tant que la ligne dépasse 75 caractères
        while (textLine.length() + countSpace > 75) {
            stock
                .append(textLine, 0, 75 - countSpace)
                .append("\r\n ");
            
            textLine = textLine.substring(75 - countSpace); // Soustrait les lignes
            countSpace = 1; // Prend en compte l'ajout d'un espace après le retour à la ligne
        }

        // Ajoute la fin du texte restant
        stock.append(textLine);

        return stock.toString();
    }

}
