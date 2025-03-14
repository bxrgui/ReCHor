package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;
import java.nio.ByteBuffer;
import java.util.List;

public final class BufferedPlatforms implements Platforms {
    private final List<String> stringTable;
    private final StructuredBuffer structuredBuffer;
    private final int NAME_ID = 0;
    private final int STATION_ID = 1;

    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = List.copyOf(stringTable); 
        final Structure structure = new Structure(
            new Structure.Field(NAME_ID, Structure.FieldType.U16),
            new Structure.Field(STATION_ID, Structure.FieldType.U16) );
        this.structuredBuffer = new StructuredBuffer(structure, buffer);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé
    @Override
    public String name(int id) {
        if (id < 0 || id >= size()){
            throw new IndexOutOfBoundsException();
        }
        // on cherche l'id corespondant dans le structure et on donne ca corespondance dans la stringTable
        int target = structuredBuffer.getU16(NAME_ID, id);
        return stringTable.get(target);
    }

    // throw new IndexOutOfBoundsException() automatiquement lancé
    @Override
    public int stationId(int id) {
        if (id < 0 || id >= size()){
            throw new IndexOutOfBoundsException();
        }
        // on cherche l'id corespondant dans la structure
        return structuredBuffer.getU16(STATION_ID, id);
    }

    @Override
    public int size() {
        return structuredBuffer.size();
    }

}
