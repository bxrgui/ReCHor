package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;
import java.nio.ByteBuffer;
import java.util.List;

public final class BufferedPlatforms implements Platforms {
    private final List<String> stringTable;
    private final ByteBuffer buffer;

    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = List.copyOf(stringTable); 
        this.buffer = buffer; 
    }

    @Override
    public String name(int id) {
        if (id < 0 || id >= size()){
            throw new IndexOutOfBoundsException();
        }
        // extrait de l'élement NAME_ID en multipliant par 4 soit le nombre d'octets pour un élement
        int target = buffer.getShort(id * 4);
        // avec l'id de la station on trouve la corespondance dans le stringTable
        return stringTable.get(target);
    }

    @Override
    public int stationId(int id) {
        if (id < 0 || id >= size()){
            throw new IndexOutOfBoundsException();
        }
        // on multiplie par le nombre d'octet et on ajoute +2 pour extraire STATION_ID
        return buffer.getShort(id * 4 + 2);
    }

    @Override
    public int size() {
        // on divise par le nombre d'octets que prend un élement donc 4
        return buffer.capacity() / 4;
    }

}
