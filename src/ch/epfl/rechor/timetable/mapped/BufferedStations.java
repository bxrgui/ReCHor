package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * Représente un ensemble indexé de gares de transport public sous forme de données aplaties.
 *
 * @author Anas Bergui
 */
public final class BufferedStations implements Stations {

    private final static int NAME_ID = 0;
    private final static int LONGITUTDE_ID = 1;
    private final static int LATITUDE_ID = 2;
    private static final Structure STATION_STRUCTURE = new Structure(
            Structure.field(0, Structure.FieldType.U16),
            Structure.field(1, Structure.FieldType.S32),
            Structure.field(2, Structure.FieldType.S32)
    );
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * Construit une instance donnant accès aux données aplaties disponibles dans le tableau buffer, en utilisant la
     * table de chaînes stringTable pour déterminer la valeur des chaînes référencées par ces données
     *
     * @param stringTable la table des chaînes permettant d'obtenir les noms de gare
     * @param buffer      le ByteBuffer contenant les données aplaties
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(STATION_STRUCTURE, buffer);
    }

    /**
     * Retourne le nom de la gare d'index donné
     *
     * @param id l'index de la gare
     * @return le nom de la gare d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    @Override
    public String name(int id) {
        int nameIndex = buffer.getU16(NAME_ID, id);
        return stringTable.get(nameIndex);
    }

    /**
     * Retourne la longitude, en degrés, de la gare d'index donné
     *
     * @param id index de la gare
     * @return Retourne la longitude, en degrés, de la gare d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    @Override
    public double longitude(int id) {
        int rawLongitude = buffer.getS32(LONGITUTDE_ID, id);
        return rawLongitude * (360.0 / 4294967296.0);
    }

    /**
     * Retourne la latitude, en degrés, de la gare d'index donné
     *
     * @param id index de la gare
     * @return Retourne la latitude, en degrés, de la gare d'index donné
     * @throws IndexOutOfBoundsException si l'index est invalide
     */
    @Override
    public double latitude(int id) {
        int rawLatitude = buffer.getS32(LATITUDE_ID, id);
        return rawLatitude * (360.0 / 4294967296.0);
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
