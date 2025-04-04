package ch.epfl.rechor.timetable;

import java.util.NoSuchElementException;

/**
 * Représente des changements indexés
 *
 * @author Anas Bergui
 */
public interface Transfers extends Indexed{

    /**
     * Retourne l'index de la gare de départ du changement d'index donné
     * @param id l'index du changement
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     * @return l'index de la gare de départ du changement d'index donné
     */
    int depStationId(int id);

    /**
     * Retourne la durée, en minutes, du changement d'index donné
     * @param id l'index du changement
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     * @return la durée du changement d'index donné
     */
    int minutes(int id);

    /**
     * Retourne l'intervalle empaqueté, selon la convention utilisée par PackedRange, des index des changements dont la
     * gare d'arrivée est celle d'index donné
     * @param stationId l'index de la gare
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     * @return l'intervalle empaqueté des index des changements entre la garre d'arrivée et celle d'index donné
     */
    int arrivingAt(int stationId);

    /**
     * Retourne la durée, en minutes, du changement entre les deux gares d'index donnés.
     * @param depStationId l'index de la gare de départ
     * @param arrStationId l'index de la gare d'arrivée
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     * @throws NoSuchElementException  si aucun changement n'est possible entre ces deux gares
     * @return retourne la durée, en minutes, du changement entre les deux gares d'index donnés
     */
    int minutesBetween(int depStationId, int arrStationId);
}
