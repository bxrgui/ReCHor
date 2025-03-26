package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;
import java.nio.ByteBuffer;

/**
 * Représente un tableau d'octets structuré. Cette classe permet d'accéder 
 * à des données aplaties stockées dans un tableau d'octets, dont la structure 
 * est décrite par une instance de Structure.
 *
 * @author Eliot Gugler
 */
public class StructuredBuffer {
    private final Structure structure;
    private final ByteBuffer buffer;

    /**
     * Construit un tableau structuré dont les éléments ont la structure donnée,
     * et dont les octets sont stockés dans le tableau buffer.
     *
     * @param structure La structure décrivant l'agencement des données
     * @param buffer Le tableau d'octets contenant les données
     * @throws IllegalArgumentException Si la taille du tableau buffer n'est pas un multiple de la taille totale de la structure
     */
    public StructuredBuffer(Structure structure, ByteBuffer buffer){
        // on s'assure que le nombre d'octets du tableau buffer est un multiple de la taille totale de la structure
        // buffer doit étre un multiple car (je crois) va servir à stocker les donné présente dans structure
        Preconditions.checkArgument(buffer.capacity() % structure.totalSize()   == 0);
        this.structure = structure;
        this.buffer = buffer;
    }

    /**
     * Retourne le nombre d'éléments contenus dans le tableau structuré.
     * 
     * @return Le nombre d'éléments dans le tableau structuré
     */
    public int size(){
        // on divise la taille du tableau par le nombre d'élement
        return  buffer.capacity() / structure.totalSize();
    }


    /**
     * Retourne la valeur d'un champ de type U8 d'une longueur d'un octet pour un élément donné du tableau structuré.
     *
     * @param fieldIndex L'index du champ à récupérer
     * @param elementIndex L'index de l'élément dans le tableau
     * @return La valeur du champ U8 à l'index spécifié
     * @throws IndexOutOfBoundsException Si l'un des indices est invalide
     */
    public int getU8(int fieldIndex, int elementIndex){
        // utilisation de la méthode de structure et on convertie en unsigned
        int target = structure.offset(fieldIndex, elementIndex);
        return Byte.toUnsignedInt(buffer.get(target));   
    }

    /**
     * Retourne la valeur d'un champ de type U16 d'une longueur de deux octets pour un élément donné du tableau structuré.
     *
     * @param fieldIndex L'index du champ à récupérer
     * @param elementIndex L'index de l'élément dans le tableau
     * @return La valeur du champ U16 à l'index spécifié
     * @throws IndexOutOfBoundsException Si l'un des indices est invalide
     */
    public int getU16(int fieldIndex, int elementIndex){
        // utilisation de la méthode de structure et on convertie en unsigned
        int target = structure.offset(fieldIndex, elementIndex);
        return Short.toUnsignedInt(buffer.getShort(target));
    }

    /**
     * Retourne la valeur d'un champ de type S32 d'une longueur de quatre octets pour un élément donné du tableau structuré.
     *
     * @param fieldIndex L'index du champ à récupérer
     * @param elementIndex L'index de l'élément dans le tableau
     * @return La valeur du champ S32 à l'index spécifié
     * @throws IndexOutOfBoundsException Si l'un des indices est invalide
     */
    public int getS32(int fieldIndex, int elementIndex){
        // utilisation de la méthode de structure
        int target = structure.offset(fieldIndex, elementIndex);
        return buffer.getInt(target);
    }
}
