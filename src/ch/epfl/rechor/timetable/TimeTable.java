package ch.epfl.rechor.timetable;

import java.time.LocalDate;

/**
 * Représente un horaire de transport public
 *
 * @author Anas Bergui
 */
public interface TimeTable {

    /**
     * Retourne les gares indexées de l'horaire
     *
     * @return les gares indexées de l'horaire
     */
    Stations stations();

    /**
     * Retourne les noms alternatifs indexés des gares de l'horaire
     *
     * @return les noms alternatifs indexés des gares de l'horaire
     */
    StationAliases stationAliases();

    /**
     * Retourne les voies/quais indexées de l'horaire
     *
     * @return les voies/quais indexées de l'horaire
     */
    Platforms platforms();

    /**
     * Retourne les lignes indexées de l'horaire
     *
     * @return les lignes indexées de l'horaire
     */
    Routes routes();

    /**
     * Retourne les changements indexés de l'horaire
     *
     * @return les changements indexés de l'horaire
     */
    Transfers transfers();

    /**
     * Retourne les courses indexées de l'horaire actives le jour donné
     *
     * @param date le jour
     * @return les courses indexées de l'horaire actives le jour donné
     */
    Trips tripsFor(LocalDate date);

    /**
     * Retourne les liaisons indexées de l'horaire actives le jour donné
     *
     * @param date le jour
     * @return les liaisons indexées de l'horaire actives le jour donné
     */
    Connections connectionsFor(LocalDate date);

    /**
     * Retourne vrai si et seulement si l'index d'arrêt donné est un index de gare (et pas un index de voie ou de quai)
     *
     * @param stopId l'index de l'arrêt
     * @return vrai si et seulement si l'index d'arrêt donné est un index de gare
     */
    default boolean isStationId(int stopId) {
        return stopId < stations().size();
    }

    /**
     * Retourne vrai si et seulement si l'index d'arrêt donné est un index de voie ou de quai (et pas un index de gare)
     *
     * @param stopId l'index de l'arrêt
     * @return vrai si et seulement si l'index d'arrêt donné est un index de voie ou de quai
     */
    default boolean isPlatformId(int stopId) {
        return !(stopId < stations().size());
    }

    /**
     * Retourne l'index de la gare de l'arrêt d'index donné (qui peut être identique si l'arrêt en question est une gare)
     *
     * @param stopId l'index de l'arrêt
     * @return l'index de la gare de l'arrêt d'index donné
     */
    default int stationId(int stopId) {
        if (isStationId(stopId)) return stopId;
        else return platforms().stationId(stopId - stations().size());
    }

    /**
     * Retourne le nom de voie ou de quai de l'arrêt d'index donné, ou null si cet arrêt est une gare
     *
     * @param stopId l'index de l'arrêt
     * @return le nom de voie ou de quai de l'arrêt d'index donné, ou null si cet arrêt est une gare
     */
    default String platformName(int stopId) {
        if (isStationId(stopId)) return null;
        else return platforms().name(stopId - stations().size());
    }


}
