package ch.epfl.rechor.timetable;

import ch.epfl.rechor.journey.Vehicle;

/**
 * Représente des lignes de transport public indexées
 *
 * @author Anas Bergui
 */
public interface Routes extends Indexed{

    /**
     * Retourne le type de véhicule desservant la ligne d'index donné
     * @param id l'index de la ligne
     * @return le type de véhicule desservant la ligne d'index donné
     */
    Vehicle vehicle(int id);

    /**
     * Retourne le nom de la ligne d'index donné (p. ex. IR 15)
     * @param id l'index de la ligne
     * @return le nom de la ligne d'index donné
     */
    String name(int id);
}
