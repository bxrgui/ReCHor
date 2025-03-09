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


    /*
     * en utilisant offset on trouve ou commence l'octet recherché par exemple (fieldINdex = 0, elementIndex = 2) va permettre de trouver 
     * le type de donné dans le premier champ de l'élement indexé à 2 donc le troisième élement de la list
     * Ensuite on utilisant un type d'extraction d'octet voulue selon U8 U16 et S32 pour le type de champ qu'on cherche dans la liste
     * 
     */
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
        if (fieldIndex < 0 || fieldIndex >= structure.totalSize()) {
        throw new IndexOutOfBoundsException("Invalid field index: " + fieldIndex);
    }
    if (elementIndex < 0 || elementIndex >= size()) {
        throw new IndexOutOfBoundsException("Invalid element index: " + elementIndex);
    }
    }
}
