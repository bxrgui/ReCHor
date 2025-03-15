package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public final class BufferedConnections implements Connections {
    private final StructuredBuffer buffer; // Liaison
    private final IntBuffer succBuffer; // Liaison suivante

    private final static  int DEP_STOP_ID = 0;
    private final static int DEP_MINUTES = 1;
    private final static int ARR_STOP_ID = 2;
    private final static int ARR_MINUTES = 3;
    private final static int TRIP_POS_ID = 4;

    private static final Structure CONNECTION_STRUCTURE = new Structure(
            Structure.field(DEP_STOP_ID, Structure.FieldType.U16),
            Structure.field(DEP_MINUTES, Structure.FieldType.U16),
            Structure.field(ARR_STOP_ID, Structure.FieldType.U16),
            Structure.field(ARR_MINUTES, Structure.FieldType.U16),
            Structure.field(TRIP_POS_ID, Structure.FieldType.S32)
    );

    public BufferedConnections(ByteBuffer buffer, ByteBuffer succBuffer){
        this.buffer = new StructuredBuffer(CONNECTION_STRUCTURE, buffer);
        this.succBuffer = succBuffer.asIntBuffer();
    }

    @Override
    public int size() {
        return  buffer.size();
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int depStopId(int id) {
        return buffer.getU16(DEP_STOP_ID, id);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int depMins(int id) {
        return buffer.getU16(DEP_MINUTES, id);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int arrStopId(int id) {
        return buffer.getU16(ARR_STOP_ID, id);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int arrMins(int id) {
        return buffer.getU16(ARR_MINUTES, id);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int tripId(int id) {
        int target = buffer.getS32(TRIP_POS_ID, id);
        return PackedRange.endExclusive(target);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int tripPos(int id) {
        int target = buffer.getS32(TRIP_POS_ID, id);
        return PackedRange.startInclusive(target);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé par les méthode get de StructuredBuffer
    @Override
    public int nextConnectionId(int id) {
        return succBuffer.get(id);
    }
}
