package ch.epfl.rechor.timetable;

public interface Platforms {
    /**
     * Retourne le nom de la voie (p. ex. 70) ou du quai (p. ex. A)
     * @param id l'index de la voie/quaie
     * @return le nom de la voie ou du quai (peut être vide)
     */
    String name(int id);

    /**
     * Retourne l'index de la gare à laquelle cette voie ou ce quai appartient
     * @param id l'index de la voie/quaie
     * @return l'index de la gare à laquelle cette voie ou ce quai appartient
     */
    int stationId(int id);
}
