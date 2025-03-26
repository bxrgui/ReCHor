package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.StationAliases;
import java.nio.ByteBuffer;
import java.util.List;

/**
 * Implémentation de l'interface StationAliases permettant d'accéder à une table de noms alternatifs de gares représentée de manière aplatie.
 * Cette classe permet d'utiliser une table de chaînes pour interpréter les données aplaties stockées dans 
 * un tableau d'octets, et implemente les méthodes abstraites de StationAliases.
 *
 * @author Eliot Gugler
 */
public final class BufferedStationAliases implements StationAliases {

    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    
    private final int ALIAS_ID = 0;
    private final int ALIAS_NAME_ID = 1;

    // Définition de la structure (deux champs de type U16)
    private static final Structure ALIAS_STRUCTURE = new Structure(
            Structure.field(0, Structure.FieldType.U16),
            Structure.field(1, Structure.FieldType.U16)
    );


    /**
     * Construit une instance de BufferedStationAliases en utilisant la table table de noms alternatifs et le buffer de données aplaties.
     *
     * @param stringTable La table des chaînes, utilisée pour déterminer les noms des gares et alias
     * @param buffer Le tableau d'octets contenant les données aplaties
     */
    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(ALIAS_STRUCTURE,buffer);
    }


    /**
     * Retourne le nom alternatifs d'une gares.
     *
     * @param id L'identifiant de la gares.
     * @return Le nom alternatifs de la gares.
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public String alias(int id) {
        int nameIndex = buffer.getU16(ALIAS_ID,id);
        return stringTable.get(nameIndex);
    }


    /**
     * Retourne le nom de la station associé à l'identifiant donné.
     *
     * @param id L'identifiant de la station
     * @return Le nom de la station correspondant
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public String stationName(int id) {
        int nameIndex = buffer.getU16(ALIAS_NAME_ID,id);
        return stringTable.get(nameIndex);
    }

    /**
     * Retourne la taille de la table des données aplaties.
     *
     * @return Le nombre d'éléments dans la table des données aplaties.
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
