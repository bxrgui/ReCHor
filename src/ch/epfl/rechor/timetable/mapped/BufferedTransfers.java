package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Transfers;
import java.nio.ByteBuffer;
import java.util.NoSuchElementException;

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

    public BufferedTransfers(ByteBuffer buffer){
        this.buffer = new StructuredBuffer(TRANSFER_STRUCTURE, buffer);

        /*
         * Trouve la gare avec l'index le plus grand
         */
        int maxStationId = 0;  
        for (int i = 0; i < size(); i++) {
            maxStationId = Math.max(maxStationId, this.buffer.getU16(ARR_STATION_ID, i));
        }
        
        // Crée le tableau des plages empaquetées
        gareChange = new int[maxStationId + 1];

        /*
         * Remplit le tableau gareChange avec les intervalles empaquetés
         */
        int start = 0;  // Index du premier changement pour une gare
        int currentGare = (size() > 0) ? this.buffer.getU16(ARR_STATION_ID, 0) : -1; //TODO: a voir si nécessaire

        for (int i = 0; i < size(); i++) {
            int nextGare = this.buffer.getU16(ARR_STATION_ID, i);

            if (nextGare != currentGare) {
                // Empaqueter l'intervalle des changements pour la gare courante
                gareChange[currentGare] = PackedRange.pack(start, i);
                start = i; 
                currentGare = nextGare;
            }
        }

        // Empaqueter le dernier intervalle 
        if (currentGare != -1) {
            gareChange[currentGare] = PackedRange.pack(start, size());
        }

        
    }

    @Override
    public int size() {
        return buffer.size();
    }

    @Override
    public int depStationId(int id) {
        return buffer.getU16(DEP_STATION_ID, id);
    }

    @Override
    public int minutes(int id) {
        return buffer.getU16(TRANSFER_MINUTES, id);
    }

    @Override
    public int arrivingAt(int stationId) {
        return gareChange[stationId];
    }

    @Override
    public int minutesBetween(int depStationId, int arrStationId) {
        for (int i = 0; i < size(); i++) {
            int dep = buffer.getU16(DEP_STATION_ID, i);
            int arr = buffer.getU16(ARR_STATION_ID, i);
            // en parcourant le tableau si on trouve la correspondance de depart et d'arrivé on return le temps entre deux
            if (dep == depStationId && arr == arrStationId){
                return buffer.getU8(TRANSFER_MINUTES, i);
            }
        }
        // si on trouve aucun element on lance alors l'exception
        throw new NoSuchElementException("womp womp pas de transfer pour toi + ratio");
    }

}
