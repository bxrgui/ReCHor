package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;
import java.nio.ByteBuffer;

public class StructuredBuffer {
    private final Structure structure;
    private final ByteBuffer buffer;

    // structure contient l'arrengement de donné
    // buffer contient les donné
    // TODO voir si on doit faire une copy pour imutable ou si c'est ok d'entrée les objet comme cela
    public StructuredBuffer(Structure structure, ByteBuffer buffer){
        // on s'assure que le nombre d'octets du tableau buffer est un multiple de la taille totale de la structure
        // buffer doit étre un multiple car (je crois) va servir à stocker les donné présente dans structure
        Preconditions.checkArgument(buffer.capacity() % structure.totalSize()   == 0);
        this.structure = structure;
        this.buffer = buffer;
    }

    public int size(){
        // on divise la taille du tableau par le nombre d'élement
        return  buffer.capacity() / structure.totalSize();
    }

    // elementIndex est un tableau 
    // fieldIndex est la partie de caractère d'un élement du tableau elementIndex
    public int getU8(int fieldIndex, int elementIndex){
        CheckIndex(fieldIndex, elementIndex);

        // utilisation de la méthode de structure et on convertie en unsigned
        int target = structure.offset(fieldIndex, elementIndex);
        return Byte.toUnsignedInt(buffer.get(target));   
    }

    public int getU16(int fieldIndex, int elementIndex){
        CheckIndex(fieldIndex, elementIndex);

        // utilisation de la méthode de structure et on convertie en unsigned
        int target = structure.offset(fieldIndex, elementIndex);
        return Short.toUnsignedInt(buffer.getShort(target));
    }

    public int getS32(int fieldIndex, int elementIndex){
        CheckIndex(fieldIndex, elementIndex);

        // utilisation de la méthode de structure
        int target = structure.offset(fieldIndex, elementIndex);
        return buffer.getInt(target);
    }

    /*
     * class pour faire le check sans répetition de code 
     * TODO peut étre à enlever/modifier si il faut prendre en compte le type de field
     */
    private void CheckIndex(int fieldIndex, int elementIndex){
        // TODO: à voir se qu'ils veulent dire par cas invalide si c'est simplement ca ou si il faut aussi prendre le cas qu'un autre type Field ne puisse étre sélectionner
        if (fieldIndex > structure.totalSize() || fieldIndex < 0 || elementIndex < size() || elementIndex > 0){
            throw new IndexOutOfBoundsException();
        }
    }
}
