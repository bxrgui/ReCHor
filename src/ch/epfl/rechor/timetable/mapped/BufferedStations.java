package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;

public final class BufferedStations implements Stations {

    private final List<String> stringTable;
    private final ByteBuffer buffer;
    private final static int NAME_ID = 0;
    private final static int LONGITUTDE_ID = 1;
    private final static int LATITUDE_ID = 2;

    private static final Structure STATION_STRUCTURE = new Structure(
            Structure.field(0, Structure.FieldType.U16),
            Structure.field(1, Structure.FieldType.S32),
            Structure.field(2, Structure.FieldType.S32)
    );

    /**
     * Construit une instance donnant accès aux données aplaties disponibles dans le tableau buffer, en utilisant la
     * table de chaînes stringTable pour déterminer la valeur des chaînes référencées par ces données
     * @param stringTable
     * @param buffer
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = buffer;
    }

    /**
     * Retourne le nom de la gare d'index donné
     * @param id l'index de la gare
     * @return le nom de la gare d'index donné
     */
    @Override
    public String name(int id) {
        int offset = STATION_STRUCTURE.offset(NAME_ID,id);
        int nameIndex = Short.toUnsignedInt(buffer.getShort(offset));
        return stringTable.get(nameIndex);
    }

    /**
     * Retourne la longitude, en degrés, de la gare d'index donné
     * @param id index de la gare
     * @return Retourne la longitude, en degrés, de la gare d'index donné
     */
    @Override
    public double longitude(int id) {
        int offset = STATION_STRUCTURE.offset(LONGITUTDE_ID, id);
        int rawLongitude = buffer.getInt(offset);
        return 360.0 * Math.scalb(rawLongitude, -32);
    }

    /**
     * Retourne la latitude, en degrés, de la gare d'index donné
     * @param id index de la gare
     * @return Retourne la latitude, en degrés, de la gare d'index donné
     */
    @Override
    public double latitude(int id) {
        int offset = STATION_STRUCTURE.offset(2, id);
        int rawLatitude = buffer.getInt(offset);
        return 360.0 * Math.scalb(rawLatitude, -32);
    }

    /**
     * Retourne la taille, c.-à-d. le nombre d'éléments, des données
     * @return la taille des données
     */
    @Override
    public int size() {
        return buffer.capacity() / STATION_STRUCTURE.totalSize();
    }
}
