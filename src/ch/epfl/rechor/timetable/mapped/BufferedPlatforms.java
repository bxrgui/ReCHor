package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;
import java.nio.ByteBuffer;
import java.util.List;

/**
 * Permettant d'accéder à une table de voies ou quais représentée de manière d'une table aplatie.
 *
 * @author Eliot Gugler
 */
public final class BufferedPlatforms implements Platforms {
    private final List<String> stringTable;
    private final StructuredBuffer structuredBuffer;
    private final int NAME_ID = 0;
    private final int STATION_ID = 1;

    /**
     * Construit une instance de BufferedPlatforms en utilisant la table de chaînes et le buffer de données aplaties.
     *
     * @param stringTable La table des chaînes, utilisée pour déterminer les noms des voies ou quais
     * @param buffer Le tableau d'octets contenant les données aplaties
     */
    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = List.copyOf(stringTable); 
        final Structure structure = new Structure(
            new Structure.Field(NAME_ID, Structure.FieldType.U16),
            new Structure.Field(STATION_ID, Structure.FieldType.U16) );
        this.structuredBuffer = new StructuredBuffer(structure, buffer);
    }

    /**
     * Retourne le nom de la voie ou du quai associé à l'identifiant donné.
     *
     * @param id L'identifiant de la voie ou du quai
     * @return Le nom de la voie ou du quai correspondant
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public String name(int id) {
        if (id < 0 || id >= size()){
            throw new IndexOutOfBoundsException();
        }
        // on cherche l'id corespondant dans le structure et on donne ca corespondance dans la stringTable
        int target = structuredBuffer.getU16(NAME_ID, id);
        return stringTable.get(target);
    }

    /**
     * Retourne l'identifiant de la station associée à l'identifiant donné.
     *
     * @param id L'identifiant de la voie ou du quai
     * @return L'identifiant de la station correspondant
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int stationId(int id) {
        if (id < 0 || id >= size()){
            throw new IndexOutOfBoundsException();
        }
        // on cherche l'id corespondant dans la structure
        return structuredBuffer.getU16(STATION_ID, id);
    }

    /**
     * Retourne la taille de la table des données aplaties.
     *
     * @return Le nombre d'éléments dans la table des données aplaties.
     */
    @Override
    public int size() {
        return structuredBuffer.size();
    }

}
