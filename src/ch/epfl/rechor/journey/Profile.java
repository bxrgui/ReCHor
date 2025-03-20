package ch.epfl.rechor.journey;

import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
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
}
