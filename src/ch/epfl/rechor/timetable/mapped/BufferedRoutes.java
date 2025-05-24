package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import ch.epfl.rechor.timetable.Routes;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Représente un ensemble indexé de lignes de transport public.
 * Les données sont stockées dans un StructuredBuffer selon la structure définie.
 *
 * @author Anas Bergui
 */
public class BufferedRoutes implements Routes {

    private final static int VEHICLE_ID = 1;
    private final static int NAME_ID = 0;
    private static final Structure ROUTE_STRUCTURE = new Structure(
            Structure.field(NAME_ID, Structure.FieldType.U16),
            Structure.field(VEHICLE_ID, Structure.FieldType.U8)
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
    public BufferedRoutes(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(ROUTE_STRUCTURE, buffer);
    }

    /**
     * Retourne le type de véhicule desservant la ligne d'index donné
     *
     * @param id l'index de la ligne
     * @return le type de véhicule desservant la ligne d'index donné
     */
    public Vehicle vehicle(int id) {
        int vehicleIndex = buffer.getU8(VEHICLE_ID, id);
        return Vehicle.ALL.get(vehicleIndex);
    }

    /**
     * Retourne le nom de la ligne d'index donné (p. ex. IR 15)
     *
     * @param id l'index de la ligne
     * @return le nom de la ligne d'index donné
     */
    public String name(int id) {
        int nameIndex = buffer.getU16(NAME_ID, id);
        return stringTable.get(nameIndex);
    }

    /**
     * Retourne la taille, c.-à-d. le nombre d'éléments, des données
     *
     * @return la taille des données
     */
    @Override
    public int size() {
        return buffer.size();
    }

}
