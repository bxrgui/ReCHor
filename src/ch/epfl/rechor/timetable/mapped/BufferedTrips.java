package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Trips;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Représente un ensemble indexé de courses de transport public.
 *
 * @author Anas Bergui
 */
public class BufferedTrips implements Trips {
    private final static int ROUTE_ID = 0;
    private final static int DESTINATION_ID = 1;
    private static final Structure TRIPS_STRUCTURE = new Structure(
            Structure.field(0, Structure.FieldType.U16),
            Structure.field(1, Structure.FieldType.U16)
    );
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * Construit une instance donnant accès aux données aplaties disponibles dans le tableau buffer, en utilisant la
     * table de chaînes stringTable pour déterminer la valeur des chaînes référencées par ces données
     *
     * @param stringTable la table des string
     * @param buffer      le ByteBuffer contenant les données aplaties
     */
    public BufferedTrips(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(TRIPS_STRUCTURE, buffer);
    }

    /**
     * Retourne l'index de la ligne à laquelle la course d'index donné appartient
     *
     * @param id l'index de la course
     * @return l'index de la ligne à laquelle la course d'index donné appartient
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    public int routeId(int id) {
        return buffer.getU16(ROUTE_ID, id);
    }

    /**
     * Retourne le nom de la destination finale de la course
     *
     * @param id l'index de la course
     * @return le nom de la destination finale de la course
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    public String destination(int id) {
        int destIndex = buffer.getU16(DESTINATION_ID, id);
        return stringTable.get(destIndex);
    }

    /**
     * Retourne la taille, c.-à-d. le nombre d'éléments, des données
     *
     * @return la taille des données
     */
    public int size() {
        return buffer.size();
    }

}
