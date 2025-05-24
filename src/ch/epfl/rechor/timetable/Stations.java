package ch.epfl.rechor.timetable;

/**
 * Représente des gares indexées
 *
 * @author Anas Bergui
 */
public interface Stations extends Indexed {
    /**
     * Retourne le nom de la gare d'index donné
     *
     * @param id l'index de la gare
     * @return le nom de la gare d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    String name(int id);

    /**
     * Retourne la longitude, en degrés, de la gare d'index donné
     *
     * @param id index de la gare
     * @return Retourne la longitude, en degrés, de la gare d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    double longitude(int id);

    /**
     * Retourne la latitude, en degrés, de la gare d'index donné
     *
     * @param id index de la gare
     * @return Retourne la latitude, en degrés, de la gare d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    double latitude(int id);
}
