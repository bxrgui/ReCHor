package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.Connections;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

/**
 * Implémentation de l'interface Connections permettant d'accéder à une table de liaisons et aux liaisons suivantes représentées de manière aplatie.
 *
 * @author Eliot Gugler
 */
public final class BufferedConnections implements Connections {
    private final static int DEP_STOP_ID = 0;
    private final static int DEP_MINUTES = 1;
    private final static int ARR_STOP_ID = 2;
    private final static int ARR_MINUTES = 3;
    private final static int TRIP_POS_ID = 4;
    // Définition de la structure
    private static final Structure CONNECTION_STRUCTURE = new Structure(
            Structure.field(DEP_STOP_ID, Structure.FieldType.U16),
            Structure.field(DEP_MINUTES, Structure.FieldType.U16),
            Structure.field(ARR_STOP_ID, Structure.FieldType.U16),
            Structure.field(ARR_MINUTES, Structure.FieldType.U16),
            Structure.field(TRIP_POS_ID, Structure.FieldType.S32)
    );
    private final StructuredBuffer buffer; // Liaison
    private final IntBuffer succBuffer; // Liaison suivante


    /**
     * Construit une instance de BufferedConnections en utilisant deux buffers pour les liaisons et les liaisons suivantes.
     *
     * @param buffer     Le tableau d'octets contenant les liaisons aplaties
     * @param succBuffer Le tableau d'octets contenant les liaisons suivantes aplaties
     */
    public BufferedConnections(ByteBuffer buffer, ByteBuffer succBuffer) {
        this.buffer = new StructuredBuffer(CONNECTION_STRUCTURE, buffer);
        this.succBuffer = succBuffer.asIntBuffer();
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


    /**
     * Retourne l'identifiant de l'arrêt de départ pour la liaison spécifiée avec l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return L'identifiant de l'arrêt de départ
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int depStopId(int id) {
        return buffer.getU16(DEP_STOP_ID, id);
    }


    /**
     * Retourne l'heure en minutes de départ pour la liaison spécifiée avec l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return L'heure en minutes du départ
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int depMins(int id) {
        return buffer.getU16(DEP_MINUTES, id);
    }


    /**
     * Retourne l'identifiant de l'arrêt d'arrivée pour la liaison spécifiée par l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return L'identifiant de l'arrêt d'arrivée
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int arrStopId(int id) {
        return buffer.getU16(ARR_STOP_ID, id);
    }


    /**
     * Retourne l'heure en minutes d'arrivée pour la liaison spécifiée par l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return L'heure en minutes de l'arrivée
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int arrMins(int id) {
        return buffer.getU16(ARR_MINUTES, id);
    }


    /**
     * Retourne l'identifiant du trajet associé à la liaison avec l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return L'identifiant du trajet
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int tripId(int id) {
        int target = buffer.getS32(TRIP_POS_ID, id);
        return Bits32_24_8.unpack24(target);
    }


    /**
     * Retourne l'identifiant de la course du trajet associé à la liaison avec l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return La position du trajet
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int tripPos(int id) {
        int target = buffer.getS32(TRIP_POS_ID, id);
        return Bits32_24_8.unpack8(target);
    }


    /**
     * Retourne l'identifiant de la liaison suivante pour la liaison avec l'identifiant donné.
     *
     * @param id L'identifiant de la liaison
     * @return L'identifiant de la liaison suivante
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int nextConnectionId(int id) {
        return succBuffer.get(id);
    }
}
