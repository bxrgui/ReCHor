package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;
import java.util.Objects;

/**
 * Représente la structure d'un enregistrement de données aplaties.
 *
 * @author Anas Bergui
 */
public class Structure {

    private final int[] fieldOffsets;
    private final int totalSize;


    //TODO verifie avec la consign les cas d'excpetion et ajoute les au javadoc avec @throws 

    /**
     * Construit une nouvelle structure à partir des champs donnés.
     * Les champs doivent être fournis dans l'ordre croissant de leur indice.
     * @param fields les champs constituant la structure 
     */
    public Structure(Field... fields) {
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            Preconditions.checkArgument(field.index == i);
        }

        fieldOffsets = new int[fields.length];
        int offset = 0;
        for (int i = 0; i < fields.length; i++) {
            fieldOffsets[i] = offset;
            switch (fields[i].type()) {
                case U8 -> offset += 1;
                case U16 -> offset += 2;
                case S32 -> offset += 4;
            }
        }
        totalSize = offset;
    }

    /**
     * Retourne la taille totale, en octets, de la structure
     * @return la taille totale, en octets, de la structure
     */
    public int totalSize() {
        return totalSize;
    }

    /**
     * Retourne l'index, dans le tableau d'octets contenant les données aplaties, du premier octet du champ d'index
     * fieldIndex de l'élément d'index elementIndex
     * @param fieldIndex index du champs en question
     * @param elementIndex index de l'élement en question
     * @return l'index, dans le tableau d'octets contenant les données aplaties du premier octet du champ d'index
     * fieldIndex
     */
    public int offset(int fieldIndex, int elementIndex) {
        return elementIndex * totalSize + fieldOffsets[fieldIndex];
    }

    /**
     * Représente les trois types de champs possibles
     */
    public enum FieldType {
        U8,U16,S32
    }

    /**
     * Retourne une instance de Field avec les attributs donnés
     * @param index l'index du champ dans la structure
     * @param type type du champ
     * @return un Field avec les attributs donnés
     */
    public static Field field(int index, FieldType type) {
        return new Field(index,type);
    }


    /**
     * Représente un champ
     * @param index l'index du champ dans la structure
     * @param type type du champ
     */
    public record Field(int index, FieldType type) {
        public Field {
            Objects.requireNonNull(type);
        }
    }
}
