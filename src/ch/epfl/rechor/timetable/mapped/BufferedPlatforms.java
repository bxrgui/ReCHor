package ch.epfl.rechor.timetable.mapped;

import java.nio.ByteBuffer;
import java.util.List;

import ch.epfl.rechor.timetable.Platforms;

public final class BufferedPlatforms implements Platforms {
    private List<String> stringTable;
    private ByteBuffer buffer;

    // TODO voir si on doit faire une copy pour imutable ou si c'est ok d'entrée les objet comme cela
    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer){
        this.stringTable = stringTable;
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
