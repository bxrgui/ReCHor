package ch.epfl.rechor;

/**
 * Classe utilitaire finale et non instanciable pour empaqueter deux valeurs dans un entier 32 bits,
 * en utilisant 24 bits pour la valeur supérieure et 8 bits pour la valeur inférieure, et pour en extraire
 * les composantes.
 *
 * @author Anas Bergui
 */
public class Bits32_24_8 {

    /**
     * Constructeur privé pour empêcher l'instanciation de la classe.
     */
    private Bits32_24_8() {
    }

    /**
     * Empaquette deux entiers, l'un contenant 24 bits de poids fort et l'autre 8 bits de poids faible,
     * en un seul entier de 32 bits.
     *
     * @param bits24 les 24 bits de poids fort (doit tenir sur max 24 bits)
     * @param bits8  les 8 bits de poids faible (doit tenir sur max 8 bits)
     * @return un entier 32 bits combinant les 24 bits de poids fort et les 8 bits de poids faible
     * @throws IllegalArgumentException si bits24 dépasse 24 bits ou si bits8 dépasse 8 bits
     */
    public static int pack(int bits24, int bits8) {
        Preconditions.checkArgument((bits24 >> 24) == 0);
        Preconditions.checkArgument((bits8 >> 8) == 0);
        return (bits24 << 8) | bits8;
    }

    /**
     * Extrait les 24 bits de poids fort d'un entier de 32 bits.
     *
     * @param bits32 un entier de 32 bits
     * @return les 24 bits de poids fort sous forme d'entier
     */
    public static int unpack24(int bits32) {
        return bits32 >>> 8;
    }

    /**
     * Extrait les 8 bits de poids faible d'un entier de 32 bits.
     *
     * @param bits32 un entier de 32 bits
     * @return les 8 bits de poids faible sous forme d'entier
     */
    public static int unpack8(int bits32) {
        return bits32 & 0xFF;
    }
}
