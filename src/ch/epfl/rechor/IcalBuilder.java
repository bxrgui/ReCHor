package ch.epfl.rechor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public final class IcalBuilder {

    private final ArrayList<Component> ComopnentList = new ArrayList<>();
    private final StringBuilder text = new StringBuilder();

    public enum Component{
        VCALENDAR,
        VEVENT;
    }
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

    public IcalBuilder add(Name name, String value){
        // ajout des lignes de text "plié" 
        text.append(plieText(name.name() + ":" + value))
        .append("\r\n");
        // return l'instance de construction
        return this;
    }

    public IcalBuilder add(Name name, LocalDateTime dateTime){
        // permet d'écrire la suite de charactère selon le pattern comme exigé dans la consign
        String formattedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"));

        // ajouter au text et retur l'instance de construction
        text.append(name.name()).append(":").append(formattedDate)
        .append("\r\n");
        return this;
    }

    public IcalBuilder begin(Component component){
        // simnple ajout de Begin et du Composant
        text.append(Name.BEGIN.name()).append(":").append(component.name())
        .append("\r\n");

        // ajout des composants commencé pour la méthode end
        ComopnentList.add(component);
        return this;
    }

    public IcalBuilder end(){
        // s'assure que la list contient un composant begin
        Preconditions.checkArgument(!ComopnentList.isEmpty());
        // ajout de begin avec le dernier composant ajouter donc le plus récent
        text.append(Name.BEGIN.name()).append(":").append(ComopnentList.getLast().name())
        .append("\r\n");
        // enlever le composant qui a été terminer de la list 
        ComopnentList.remove(ComopnentList.size());
        // return l'instance de construction
        return this;
    }

    public String build(){
        // s'assure qu'il n'y a plus d'evement commencé par Begin
        Preconditions.checkArgument(ComopnentList.isEmpty());
        return text.toString();
    }

    // méthode rajouter 
    // "plie" les lignes de text comme demandé dans la consignes du 3.1
    private String plieText(String textLine){
        StringBuilder stock = new StringBuilder();
        // tant que la ligne dépasse les 75 character on reitère
        while (textLine.length() > 75){
            // on ajoute les premier 75 charactère et on fait un retour à la ligne
            stock.append(textLine, 0, 75).append("\r\n ");
            //on enlève les 75 charactère ajouté pour pas les répéter
            textLine.substring(75);
        }
        // rajout d'un retour à la ligne
        return stock.toString();

    }
}
