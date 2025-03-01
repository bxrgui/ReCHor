package ch.epfl.rechor.timetable;

public interface StationAliases extends Indexed{
    /**
     * Retourne le nom alternatif d'index donné (p. ex. Losanna)
     * @param id l'index du nom alternatif
     * @return le nom alternatif d'index donné
     */
    String alias(int id);

    /**
     * Retourne le nom de la gare à laquelle correspond le nom alternatif d'index donné
     * @param id l'index du nom alternatif
     * @return le nom de la gare à laquelle correspond le nom alternatif d'index donné
     */
    String stationName(int id);
}
