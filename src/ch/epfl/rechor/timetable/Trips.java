package ch.epfl.rechor.timetable;

/**
 * Représente des courses de transport public indexées
 *
 * @author Anas Bergui
 */
public interface Trips extends Indexed {

    /**
     * Retourne l'index de la ligne à laquelle la course d'index donné appartient
     *
     * @param id l'index de la course
     * @return l'index de la ligne à laquelle la course d'index donné appartient
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    int routeId(int id);

    /**
     * Retourne le nom de la destination finale de la course
     *
     * @param id l'index de la course
     * @return le nom de la destination finale de la course
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    String destination(int id);
}
