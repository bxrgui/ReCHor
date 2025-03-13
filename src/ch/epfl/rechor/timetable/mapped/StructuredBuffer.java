package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;
import java.nio.ByteBuffer;

public class StructuredBuffer {
    private final Structure structure;
    private final ByteBuffer buffer;

    // structure contient l'arrengement de donné
    // buffer contient les donné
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


    /*
     * en utilisant offset on trouve ou commence l'octet recherché par exemple (fieldINdex = 0, elementIndex = 2) va permettre de trouver 
     * le type de donné dans le premier champ de l'élement indexé à 2 donc le troisième élement de la list
     * Ensuite on utilisant un type d'extraction d'octet voulue selon U8 U16 et S32 pour le type de champ qu'on cherche dans la liste
     * 
     */
    // elementIndex est un tableau 
    // fieldIndex est la partie de caractère d'un élement du tableau elementIndex

    // get getShot et getINt lèvent toutes les trois une IndexOutOfBoundsException si l'index qu'on leur donne est invalide,
    public int getU8(int fieldIndex, int elementIndex){
        // utilisation de la méthode de structure et on convertie en unsigned
        int target = structure.offset(fieldIndex, elementIndex);
        return Byte.toUnsignedInt(buffer.get(target));   
    }

    public int getU16(int fieldIndex, int elementIndex){
        // utilisation de la méthode de structure et on convertie en unsigned
        int target = structure.offset(fieldIndex, elementIndex);
        return Short.toUnsignedInt(buffer.getShort(target));
    }

    public int getS32(int fieldIndex, int elementIndex){
        // utilisation de la méthode de structure
        int target = structure.offset(fieldIndex, elementIndex);
        return buffer.getInt(target);
    }
}
