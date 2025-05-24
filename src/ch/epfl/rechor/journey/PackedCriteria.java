package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

/**
 * Classe utilitaire pour le traitement et la manipulation des critères
 * dans une représentation compacte utilisant des opérations sur les bits.
 * Permet de empaqueter et de dépaqueter des informations comme les minutes d'arrivée,
 * les changements, et la charge utile.
 *
 * @author Eliot Gugler
 * @author Anas Bergui
 */
public final class PackedCriteria {
    private static final int MINUTES_OFFSET = 240;
    private static final int MAX_ARRIVAL = 2880;
    private static final int MAX_CHANGES = 0x7F;
    private static final long DEP_MINS_MASK = 0x7FF8_0000_0000_0000L;
    private static final int DEP_SHIFT = 51;
    private static final int ARR_MINS_SHIFT = 39;
    private static final int CHANGES_SHIFT = 32;
    private static final long ARR_MINS_MASK = 0x0007_FF80_0000_0000L;
    private static final long CHANGES_MASK = 0x7F;
    private static final long PAYLOAD_MASK = 0x0000_0000_FFFF_FFFFL;
    private static final long INVALID_DEP = 0;
    private static final int COMPLEMENT = 4095;

    /**
     * Constructeur privé pour empêcher l'instanciation de cette classe utilitaire.
     */
    private PackedCriteria() {
    }

    /**
     * Sert à empaqueter les informations des minutes d'arrivée, du nombre de changements
     * et de la charge utile dans une valeur de type long sur 32 bits.
     *
     * @param arrMins le nombre de minutes d'arrivée, compris entre -240 et 2879 inclus
     * @param changes le nombre de changements, compris entre 0 et 127 inclus
     * @param payload la charge utile, un entier qui sera stocké dans les 32 bits de poids faible
     * @return un long représentant la combinaison des informations données
     * @throws IllegalArgumentException si les paramètres sont hors des limites acceptables
     */
    public static long pack(int arrMins, int changes, int payload) {
        Preconditions.checkArgument(arrMins >= -MINUTES_OFFSET && arrMins < MAX_ARRIVAL && changes >= 0 && changes <= MAX_CHANGES);
        return (((long) (arrMins + MINUTES_OFFSET)) << ARR_MINS_SHIFT) |
                (((long) changes) << CHANGES_SHIFT) |
                (Integer.toUnsignedLong(payload) & PAYLOAD_MASK);
    }


    /**
     * Vérifie si le critère empaqueté contient une heure de départ.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @return true si les minutes de départ sont présentes dans le critère, false sinon
     */
    public static boolean hasDepMins(long criteria) {
        return (criteria & DEP_MINS_MASK) != INVALID_DEP;
    }


    /**
     * Extrait les minutes de départ à partir d'un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @return les minutes de départ, ajustées selon le format
     * @throws IllegalArgumentException si le critère empaqueté n'inclut pas une heure de départ
     */
    public static int depMins(long criteria) {
        Preconditions.checkArgument(hasDepMins(criteria));
        return (int) ((COMPLEMENT - (criteria >> DEP_SHIFT)) - MINUTES_OFFSET);
    }


    /**
     * Extrait les minutes d'arrivée à partir d'un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @return les minutes d'arrivée ajustées selon le format
     */
    public static int arrMins(long criteria) {
        return (int) (((criteria & ARR_MINS_MASK) >>> ARR_MINS_SHIFT) - MINUTES_OFFSET);
    }


    /**
     * Extrait le nombre de changements à partir d'un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @return le nombre de changements
     */
    public static int changes(long criteria) {
        return (int) ((criteria >>> CHANGES_SHIFT) & CHANGES_MASK);
    }


    /**
     * Extrait la charge utile à partir d'un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @return la charge utile
     */
    public static int payload(long criteria) {
        return (int) (criteria & PAYLOAD_MASK);
    }


    /**
     * Compare deux critères empaquetés et retourne vrai si le premier critère domine ou est égal au second.
     * Un critère domine ou est égal si :
     * -> l'heure de départ du premier critère empaqueté est supérieure ou égale à celle du second
     * -> l'heure d'arrivée du premier critère empaqueté est inférieure ou égale à celle du second
     * -> le nombre de changements du premier critère est inférieur ou égal à celui du second
     *
     * @param criteria1 le premier critère empaqueté sous forme de long
     * @param criteria2 le second critère empaqueté sous forme de long
     * @return true si le premier critère empaqueté domine ou est égal au second
     * @throws IllegalArgumentException si un critère contient des informations sur une heure de départ et l'autre non
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2) {
        Preconditions.checkArgument(hasDepMins(criteria1) == hasDepMins(criteria2));

        // Si les critères sont identiques, ils sont considérés comme égaux
        if (criteria1 == criteria2) {
            return true;
        }

        return (!hasDepMins(criteria1) || depMins(criteria1) >= depMins(criteria2))
                && arrMins(criteria1) <= arrMins(criteria2)
                && changes(criteria1) <= changes(criteria2)
                && arrMins(criteria1) <= arrMins(criteria2)
                && changes(criteria1) <= changes(criteria2);
    }


    /**
     * Supprime l'heure de départ d'un critère empaqueté.
     *
     * @param criteria le critère sous forme de long
     * @return un nouveau critère empaqueté identique à celui donné, mais sans l'heure de départ
     */
    public static long withoutDepMins(long criteria) {
        return criteria & ~DEP_MINS_MASK;
    }


    /**
     * Ajoute l'heure de départ donnée à un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @param depMins1 les minutes de départ à ajouter
     * @return un nouveau critère empaqueté avec l'information sur les minutes de départ modifiée
     * @throws IllegalArgumentException si les minutes de départ sont hors des limites acceptables
     */
    public static long withDepMins(long criteria, int depMins1) {
        Preconditions.checkArgument(depMins1 >= (-MINUTES_OFFSET) && depMins1 < COMPLEMENT);
        long newCriteria = withoutDepMins(criteria);
        int translatedDepMins1 = depMins1 - (-MINUTES_OFFSET);
        int complementDepMin1 = COMPLEMENT - translatedDepMins1;
        return newCriteria | (((long) complementDepMin1) << DEP_SHIFT);
    }


    /**
     * Ajoute un changement supplémentaire dans un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @return un nouveau critère empaqueté avec un changement supplémentaire
     */
    public static long withAdditionalChange(long criteria) {
        return pack(arrMins(criteria), changes(criteria) + 1, payload(criteria));
    }

    /**
     * Ajoute une charge utile donnée à un critère empaqueté.
     *
     * @param criteria le critère empaqueté sous forme de long
     * @param payload1 la charge utile à ajouter
     * @return un nouveau critère empaqueté avec la charge utile ajoutée
     */
    public static long withPayload(long criteria, int payload1) {
        return (criteria & ~PAYLOAD_MASK) | (Integer.toUnsignedLong(payload1) & PAYLOAD_MASK);
    }
}
