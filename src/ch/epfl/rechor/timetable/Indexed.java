package ch.epfl.rechor.timetable;

/**
 * Interface destinée à être étendue par toutes les interfaces représentant des données indexées. Par «données indexées»*
 * on entend toutes les données de l'horaire qui, conceptuellement en tout cas, sont stockées dans un tableau et
 * identifiées par un index allant de 0 (inclus) à la taille du tableau (exclue)
 *
 * @author Anas Bergui
 */
public interface Indexed {
    /**
     * Retourne la taille, c.-à-d. le nombre d'éléments, des données
     *
     * @return la taille des données
     */
    int size();
}
