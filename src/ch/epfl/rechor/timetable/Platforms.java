package ch.epfl.rechor.timetable;

/**
 * Représente des voies/quais indexés
 *
 * @author Anas Bergui
 */
public interface Platforms extends Indexed {
    /**
     * Retourne le nom de la voie (p. ex. 70) ou du quai (p. ex. A)
     *
     * @param id l'index de la voie/quai
     * @return le nom de la voie ou du quai (peut être vide)
     * @throws IndexOutOfBoundsException si l'index est inférieur à 0 ou supérieur ou égal à la taille retournée par size()
     */
    String name(int id);

    /**
     * Retourne l'index de la gare à laquelle cette voie ou ce quai appartient
     *
     * @param id l'index de la voie/quai
     * @return l'index de la gare à laquelle cette voie ou ce quai appartient
     * @throws IndexOutOfBoundsException si l'index est inférieur à 0 ou supérieur ou égal à la taille retournée par size()
     */
    int stationId(int id);
}
