package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public record Profile(TimeTable timeTable, LocalDate date, int arrStationId, List<ParetoFront> stationFront) {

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


    public final static class Builder{
        private final TimeTable timeTable;
        private final LocalDate date;
        private final int arrStationId;

        private final ParetoFront.Builder[] frontiereStation;
        private final ParetoFront.Builder[] frontiereTrip;
     
        public Builder(TimeTable timeTable, LocalDate date, int arrStationId){
            this.timeTable = timeTable;
            this.date = date;
            this.arrStationId = arrStationId;

            frontiereStation = new ParetoFront.Builder[timeTable.stations().size()];
            frontiereTrip = new ParetoFront.Builder[timeTable.tripsFor(date).size()];
        }

        public ParetoFront.Builder forStation(int stationId){
            if (stationId > frontiereStation.length){
                throw new IndexOutOfBoundsException();
            }
            return frontiereStation[stationId];
        }

        public void setForStation(int stationId, ParetoFront.Builder builder){
            frontiereStation[stationId] = builder;
        }

        public ParetoFront.Builder forTrip(int tripId){
            if (tripId > frontiereTrip.length){
                throw new IndexOutOfBoundsException();
            }
            return frontiereTrip[tripId];
        }

        public void setForTrip(int tripId, ParetoFront.Builder builder){
            frontiereTrip[tripId] = builder;
        }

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
