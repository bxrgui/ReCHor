package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Transfers;
import java.nio.ByteBuffer;
import java.util.NoSuchElementException;

/**
 * Implémentation de l'interface Transfers permettant d'accéder à une table de correspondances représentée de manière aplatie. 
 * 
 * @author Eliot Gugler
 */
public final class BufferedTransfers implements Transfers {
    private final StructuredBuffer buffer;
    private final int[] gareChange;

    private final static  int DEP_STATION_ID = 0;
    private final static int ARR_STATION_ID = 1;
    private final static int TRANSFER_MINUTES = 2;

    private static final Structure TRANSFER_STRUCTURE = new Structure(
        Structure.field(DEP_STATION_ID, Structure.FieldType.U16),
        Structure.field(ARR_STATION_ID, Structure.FieldType.U16),
        Structure.field(TRANSFER_MINUTES, Structure.FieldType.U8)
    );

    /**
     * Construit une instance de BufferedTransfers en utilisant le buffer contenant les données aplaties des correspondances.
     * Cette méthode construit également un tableau d'intervalles empaquetés des index des correspondances arrivant à une gare.
     *
     * @param buffer Le tableau d'octets contenant les données des correspondances aplaties
     */
    public BufferedTransfers(ByteBuffer buffer){
        this.buffer = new StructuredBuffer(TRANSFER_STRUCTURE, buffer);

        //Trouve la gare avec l'index le plus grand
        int maxStationId = 0;  
        for (int i = 0; i < size(); i++) {
            maxStationId = Math.max(maxStationId, this.buffer.getU16(ARR_STATION_ID, i));
        }
        
        // Crée le tableau des plages empaquetées
        gareChange = new int[maxStationId + 1];

        // Remplit le tableau gareChange avec les intervalles empaquetés
        int start = 0;  // Index du premier changement pour une gare
        int currentGare = (size() > 0) ? this.buffer.getU16(ARR_STATION_ID, 0) : -1; 

        for (int i = 0; i < size(); i++) {
            int nextGare = this.buffer.getU16(ARR_STATION_ID, i);

            if (nextGare != currentGare) {
                // Empaqueter l'intervalle des changements pour la gare courante
                gareChange[currentGare] = PackedRange.pack(start, i);
                start = i; 
                currentGare = nextGare;
            }
        }

        // Empaqueter le dernier intervalle si il n'y a pas eu d'itération
        if (currentGare != -1) {
            gareChange[currentGare] = PackedRange.pack(start, size());
        }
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
     * Retourne l'identifiant de la gare de départ pour le changement spécifié par l'identifiant donné.
     *
     * @param id L'identifiant du changement
     * @return L'identifiant de la gare de départ
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int depStationId(int id) {
        return buffer.getU16(DEP_STATION_ID, id);
    }


    /**
     * Retourne la durée en minutes du changement spécifié.
     *
     * @param id L'identifiant du changement
     * @return La durée en minutes du changement
     * @throws IndexOutOfBoundsException Si l'identifiant est en dehors des limites de la table
     */
    @Override
    public int minutes(int id) {
        return buffer.getU8(TRANSFER_MINUTES, id);
    }


    /**
     * Retourne l'intervalle empaqueté des changements dont la gare d'arrivée est celle spécifiée par l'identifiant
     * de la gare d'arrivée.
     *
     * @param stationId L'identifiant de la gare d'arrivée
     * @return L'intervalle empaqueté des changements pour la gare d'arrivée
     * @throws IndexOutOfBoundsException Si l'identifiant de la gare est en dehors des limites
     */
    @Override
    public int arrivingAt(int stationId) {
        return gareChange[stationId];
    }


    /**
     * Retourne la durée en minutes du changement entre deux gares spécifiées.
     *
     * @param depStationId L'identifiant de la gare de départ
     * @param arrStationId L'identifiant de la gare d'arrivée
     * @return La durée en minutes du changement entre les deux gares
     * @throws NoSuchElementException Si aucun changement n'existe entre les gares spécifiées
     * @throws IndexOutOfBoundsException Si l'identifiant de la gare est en dehors des limites
     */
    @Override
    public int minutesBetween(int depStationId, int arrStationId) {
        for (int i = 0; i < size(); i++) {
            int dep = buffer.getU16(DEP_STATION_ID, i);
            int arr = buffer.getU16(ARR_STATION_ID, i);
            // En parcourant le tableau, si on trouve la correspondance de départ et d'arrivée, on retourne le temps entre les deux
            if (dep == depStationId && arr == arrStationId){
                return buffer.getU8(TRANSFER_MINUTES, i);
            }
        }
        // Si aucun élément n'est trouvé, on lance alors l'exception
        throw new NoSuchElementException("Aucun transfert trouvé");
    }
}
