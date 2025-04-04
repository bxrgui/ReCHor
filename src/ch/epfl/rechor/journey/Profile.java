package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente un profil de recherche de voyages pour une station.
 * Prenant en compte la frontière de Pareto de chaque gare du réseau,
 * permettant d'atteindre la destination choisie.
 *
 * @author Anas Bergui
 * @author Eliot Gugler
 */
public record Profile(TimeTable timeTable, LocalDate date, int arrStationId, List<ParetoFront> stationFront) {

    /**
     * Construit un Profile.
     * 
     * @param stationFront Les frontières de Pareto des stations du réseau.
     */
    public Profile {
        stationFront = List.copyOf(stationFront);
    }

    
    /**
     * Retourne les liaisons correspondant au profil, c'est-à-dire celles de l'horaire à la date donnée.
     *
     * @return les liaisons actives pour la date du profil
     */
    public Connections connections() {
        return timeTable.connectionsFor(date);
    }


    /**
     * Retourne les courses correspondant au profil, c'est-à-dire celles de l'horaire à la date donnée.
     *
     * @return les courses actives pour la date du profil
     */
    public Trips trips() {
        return timeTable.tripsFor(date);
    }


    /**
     * Retourne la frontière de Pareto pour la gare d'index donné.
     *
     * @param stationId l'index de la gare
     * @return la frontière de Pareto associée à la gare
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    public ParetoFront forStation(int stationId) {
        return stationFront.get(stationId);
    }


    /**
     * Classe statique imbriquée, publique et finale, représentant
     * un bâtisseur de profil. Stocke les frontières de Pareto en construction
     * des gares ainsi que des courses.
     */
    public final static class Builder{
        private final TimeTable timeTable;
        private final LocalDate date;
        private final int arrStationId;

        private final ParetoFront.Builder[] frontiereStation;
        private final ParetoFront.Builder[] frontiereTrip;
     
        /**
         * Constructeur du bâtisseur de profil.
         * 
         * @param timeTable L'horaire des transport public, utilisé pour déterminer les stations et les courses disponibles.
         * @param date La date du voyage pour lequel le profil est construit.
         * @param arrStationId L'ID de la gare de destination, utilisée pour associer un profil spécifique à cette gare.
         */
        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;

            frontiereStation = new ParetoFront.Builder[timeTable.stations().size()];
            frontiereTrip = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        /**
         * Retourne le bâtisseur de la frontière de Pareto pour la gare d'index donné.
         * 
         * @param stationId L'index de la gare.
         * @return Le bâtisseur de la frontière de Pareto pour la gare spécifiée.
         * @throws IndexOutOfBoundsException Si l'index de la gare est invalide.
         */
        public ParetoFront.Builder forStation(int stationId){
            if (stationId > frontiereStation.length){
                throw new IndexOutOfBoundsException();
            }
            return frontiereStation[stationId];
        }

        /**
         * Associe un bâtisseur d'une frontière de Pareto à une gare d'index donné.
         * 
         * @param stationId L'index de la gare.
         * @param builder Le bâtisseur de la frontière de Pareto à associer à la gare spécifiée.
         * @throws IndexOutOfBoundsException Si l'index de la gare est invalide.
         */
        public void setForStation(int stationId, ParetoFront.Builder builder){
            frontiereStation[stationId] = builder;
        }

        /**
         * Retourne le bâtisseur de la frontière de Pareto pour la course d'index donné.
         * 
         * @param tripId L'index de la course.
         * @return Le bâtisseur de la frontière de Pareto pour la course spécifiée.
         * @throws IndexOutOfBoundsException Si l'index de la course est invalide.
         */
        public ParetoFront.Builder forTrip(int tripId){
            if (tripId > frontiereTrip.length){
                throw new IndexOutOfBoundsException();
            }
            return frontiereTrip[tripId];
        }

        /**
         * Associe un bâtisseur de la frontière de Pareto à une course d'index donné.
         * 
         * @param tripId L'index de la course.
         * @param builder Le bâtisseur de la frontière de Pareto à associer à la course spécifiée.
         * @throws IndexOutOfBoundsException Si l'index de la course est invalide.
         */
        public void setForTrip(int tripId, ParetoFront.Builder builder){
            frontiereTrip[tripId] = builder;
        }

        /**
         * Construit un profil à partir des informations du bâtisseur.
         * Cette méthode crée un profil simple en utilisant les informations stockées dans le bâtisseur, y compris l'horaire, 
         * la date et l'ID de la gare de destination. Elle assemble également les frontières Pareto pour chaque gare.
         * Définie une frontière de  Pareto vide si aucune frontière de Pareto n'a été définie pour une gare.
         * 
         * @return Un Profile représentant le profil construit, avec les frontières Pareto des gares spécifiées.
         */
        public Profile build(){
            List<ParetoFront> paretoFrontiere = new ArrayList<>();

            for (ParetoFront.Builder e : frontiereStation) {
                if (e == null){
                    paretoFrontiere.add(ParetoFront.EMPTY);
                }
                else{
                    paretoFrontiere.add(e.build());
                }
            }
            return new Profile(timeTable, date, arrStationId, paretoFrontiere);
        }
    }
}
