package ch.epfl.rechor.timetable;

/**
 * Représente les noms alternatifs des gares
 *
 * @author Anas Bergui
 */
public interface StationAliases extends Indexed {
    /**
     * Retourne le nom alternatif d'index donné (p. ex. Losanna)
     *
     * @param id l'index du nom alternatif
     * @return le nom alternatif d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    String alias(int id);

    /**
     * Retourne le nom de la gare à laquelle correspond le nom alternatif d'index donné
     *
     * @param id l'index du nom alternatif
     * @return le nom de la gare à laquelle correspond le nom alternatif d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    String stationName(int id);
}
