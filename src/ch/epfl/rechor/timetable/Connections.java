package ch.epfl.rechor.timetable;

/**
 * Représente des liaisons indexées
 *
 * @author Anas Bergui
 */
public interface Connections extends Indexed {
    /**
     * Retourne l'index de l'arrêt de départ de la liaison d'index donné
     *
     * @param id l'index de la liaison
     * @return l'index de l'arrêt de départ de la liaison d'index donné
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int depStopId(int id);

    /**
     * Retourne l'heure de départ de la liaison d'index donné, exprimée en minutes après minuit
     *
     * @param id l'index de la liaison
     * @return l'heure de départ de la liaison d'index donné, exprimée en minutes après minuit
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int depMins(int id);

    /**
     * Retourne l'index de l'arrêt d'arrivée de la liaison d'index donné
     *
     * @param id l'index de la liaison
     * @return l'index de l'arrêt d'arrivée de la liaison d'index donné
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int arrStopId(int id);

    /**
     * Retourne l'heure d'arrivée de la liaison d'index donné, exprimée en minutes après minuit
     *
     * @param id l'index de la liaison
     * @return l'heure d'arrivée de la liaison d'index donné, exprimée en minutes après minuit
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int arrMins(int id);

    /**
     * Retourne l'index de la course à laquelle appartient la liaison d'index donné
     *
     * @param id l'index de la liaison
     * @return l'index de la course à laquelle appartient la liaison d'index donné
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int tripId(int id);

    /**
     * Retourne la position de la liaison d'index donné dans la course à laquelle elle appartient, la première liaison
     * d'une course ayant l'index 0
     *
     * @param id l'index de la liaison
     * @return la position de la liaison d'index donné dans la course à laquelle elle appartient
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int tripPos(int id);

    /**
     * Retourne l'index de la liaison suivant celle d'index donné dans la course à laquelle elle appartient, ou l'index
     * de la première liaison de la course si la liaison d'index donné est la dernière de la course
     *
     * @param id l'index de la liaison
     * @return l'index de la liaison suivant celle d'index donné dans la course à laquelle elle appartient, ou l'index
     * de la première liaison de la course si la liaison d'index donné est la dernière de la course
     * @throws IndexOutOfBoundsException si l'index qu'on leur passe est invalide
     */
    int nextConnectionId(int id);

}
