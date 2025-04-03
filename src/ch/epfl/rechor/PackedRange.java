package ch.epfl.rechor;

/**
 * Classe utilitaire permettant de manipuler des intervalles d'entiers empaquetés dans un entier de type int.
 * Elle permet de manipuler des plages définies par une borne inférieure de 8 bits de poids faible
 * et une borne supérieure de 24 bits de poids fort.
 * 
 * @author Eliot Gugler
 */
public class PackedRange {
    /**
     * Constructeur privé pour empêcher l'instanciation de la classe.
     */
    private PackedRange(){}

    
    /**
     * Compacte un intervalle défini par une borne inférieure (incluse) et une borne supérieure (exclusive) en un entier.
     * 
     * @param startInclusive la borne inférieure de l'intervalle (incluse), doit être positive et inférieure à 2^24
     * @param endExclusive la borne supérieure de l'intervalle (exclusive), doit être inférieure à 2^8 par rapport à startInclusive
     * @return un entier compactant l'intervalle sous forme de 32 bits : 24 bits pour la borne inférieure et 8 bits pour la longueur
     * @throws IllegalArgumentException si les bornes ne respectent pas les contraintes de taille de bits
     */
    public static int pack(int startInclusive, int endExclusive){
        int softBit = endExclusive - startInclusive;
        int hardBit = startInclusive;

        // s'assurer que la borne inférieure peut étre représentée sur 8 bits
        Preconditions.checkArgument(softBit < (1 << 8));
        Preconditions.checkArgument(softBit >= 0);

        // s'assurer que la borne supérieure peut étre représentée sur 24 bits
        Preconditions.checkArgument(hardBit < (1 << 24));
        Preconditions.checkArgument(hardBit >= 0);

        return  (hardBit << 8) | softBit; 
    }


    /**
     * Extrait la longueur de l'intervalle (la portée) à partir de l'entier compacté.
     * 
     * @param interval l'entier compacté représentant un intervalle
     * @return la longueur de l'intervalle (les 8 derniers bits de l'entier)
     */
    public static int length(int interval) {
        return Bits32_24_8.unpack8(interval);
    }


    /**
     * Extrait la borne inférieure (incluse) de l'intervalle à partir de l'entier compacté.
     * 
     * @param interval l'entier compacté représentant un intervalle
     * @return la borne inférieure de l'intervalle (les 24 premiers bits décalés)
     */
    public static int startInclusive(int interval){
        return  Bits32_24_8.unpack24(interval); 
    }


    /**
     * Extrait la borne supérieure (exclusive) de l'intervalle à partir de l'entier compacté.
     * 
     * @param interval l'entier compacté représentant un intervalle
     * @return la borne supérieure de l'intervalle (la borne inférieure + la longueur)
     */
    public static int endExclusive(int interval){
        return length(interval) + startInclusive(interval);
    }

}
