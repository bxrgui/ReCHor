package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;
import ch.epfl.rechor.timetable.StationAliases;

import java.nio.ByteBuffer;
import java.util.List;

public final class BufferedStationAliases implements StationAliases {

    private final List<String> stringTable;
    private final StructuredBuffer buffer;
    private final int ALIAS_ID = 0;
    private final int ALIAS_NAME_ID = 1;

    private static final Structure ALIAS_STRUCTURE = new Structure(
            Structure.field(0, Structure.FieldType.U16),
            Structure.field(1, Structure.FieldType.U16)
    );

    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(ALIAS_STRUCTURE,buffer);
    }


    @Override
    public String alias(int id) {
        int nameIndex = buffer.getU16(ALIAS_ID,id);
        return stringTable.get(nameIndex);
    }

    @Override
    public String stationName(int id) {
        int nameIndex = buffer.getU16(ALIAS_NAME_ID,id);
        return stringTable.get(nameIndex);
    }

    @Override
    public int size() {
        return buffer.size();
    }
}
