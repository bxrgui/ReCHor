package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;


/**
 * Classe utilitaire pour le traitement et la manipulation des critères
 * dans une représentation compacte utilisant des opérations sur les bits.
 * Permet de packer et dépacker des informations comme les minutes d'arrivée,
 * les changements, et la charge utile.
 * 
 * @author Eliot Gugler
 */
public class PackedCriteria {
    /**
     * Constructeur privé pour empêcher l'instanciation de cette classe utilitaire.
     */
    private PackedCriteria(){}

    /**
     * Sert empaqueter les informations des minutes d'arrivée, du nombre de changements 
     * et de la charge utile dans une valeur de type long sur 32 bits.
     * 
     * @param arrMins le nombre de minutes d'arrivée, compris entre -240 et 2879 inclus
     * @param changes le nombre de changements, compris entre 0 et 127 inclus
     * @param payload la charge utile, un entier qui sera stocké dans les 32 bits de poids faible
     * @return un long représentant la combinaison des informations données
     * @throws IllegalArgumentException si les paramètres sont hors des limites acceptables
     */
    public static long pack(int arrMins, int changes, int payload){
        Preconditions.checkArgument(arrMins < 2880);
        Preconditions.checkArgument(arrMins >= -240);
        Preconditions.checkArgument(changes < (1<<7));
        Preconditions.checkArgument(changes >= 0);

        arrMins += 240; // on le rend positifs sinon problème avec la manipulation de bits

        long contenu = 0L;
        contenu = (contenu | ((long) arrMins & 0xFFF) << 39); // heure d'arrivé
        contenu = (contenu | ((long) changes & 0x7F) << 32); // changement
        contenu = (contenu | ((long) payload & 0xFFFFFFFFL)); // charge utile

        return contenu;
    }

    /**
     * Vérifie si le critère empaquetés contient une heure de départ.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @return true si les minutes de départ sont présentes dans le critère, false sinon
     */
    public static boolean hasDepMins(long criteria){
        long mask = 0b111111111111L << 51; 
        // compare si l'information à l'emplacement des 62 à 51 bits est vide
        return (criteria & mask) != 0b0L; 
    }

    /**
     * Extrait les minutes de départ à partir d'un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @return les minutes de départ, ajustées selon le format
     * @throws IllegalArgumentException si le critère empaquetés n'incluent pas une heure de départ
     */
    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));

        long mask = 0b111111111111L << 51;
        // on extrait les bits de l'emplacement de l'heure de départ et on les décales pour les faire correspondre à un int
        long heure = (criteria & mask) >> 51;
        long ComplementHeure = 4095 - heure;
        return (int)(ComplementHeure-240); 
    }

    /**
     * Extrait les minutes d'arrivée à partir d'un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @return les minutes d'arrivée ajustées selon le format
     */
    public static int arrMins(long criteria){
        long mask = 0b111111111111L << 39; 
        // on extrait les bits de l'emplacement de l'heure d'arrivé et on les décale 
        long heure = (criteria & mask) >>> 39; 
        return (int)(heure-240) ; 
    }

    /**
     * Extrait le nombre de changements à partir d'un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @return le nombre de changements
     */
    public static int changes(long criteria){
        long mask = 0b1111111L << 32; 
        long changement = (criteria & mask) >> 32;
        return (int)(changement); 
    }

    /**
     * Extrait la charge utile à partir d'un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @return la charge utile 
     */
    public static int payload(long criteria){
        long mask = 0b11111111111111111111111111111111L;
        long chargeUtile = (criteria & mask);
        return (int)(chargeUtile); 
    }

    /**
     * Compare deux critères empaquetés et retourne vrai si le premier critère domine ou est égal au second.
     * Un critère domine ou est égal si :
     *   l'heure de départ du premier critère empaquetés est supérieure ou égale à celle du second
     *   l'heure d'arrivée du premier critère empaquetés est inférieure ou égale à celle du second
     *   le nombre de changements du premier critère est inférieur ou égal à celui du second
     * 
     * @param criteria1 le premier critère empaquetés sous forme de long
     * @param criteria2 le second critère empaquetés sous forme de long
     * @return true si le premier critère empaquetés domine ou est égal au second
     * @throws IllegalArgumentException si un critère contient des informations sur une heure de départ et l'autre non
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){

        boolean hasDep1 = hasDepMins(criteria1);
        boolean hasDep2 = hasDepMins(criteria2);

        Preconditions.checkArgument(hasDep1 == hasDep2);

        // triplet 1
        int d1 = 0;
        int a1 = arrMins(criteria1);
        int c1 = changes(criteria1);

        // triplet 2
        int d2 = 0;
        int a2 = arrMins(criteria2);
        int c2 = changes(criteria2);

        // si ils ont une heure de départ alors l'ajoute
        if (hasDep1 && hasDep2){
            d1 = depMins(criteria1);
            d2 = depMins(criteria2);
        }

        return  (d1 >= d2) && (a1 <= a2) && (c1 <= c2);
    }

    /**
     * Supprime l'heure de départ d'un critère empaquetés.
     * 
     * @param criteria le critère sous forme de long
     * @return un nouveau critères empaquetés identiques à celui donnés, mais sans l'heure de départ
     */
    public static long withoutDepMins(long criteria){
        long mask = ~(0b111111111111L << 51);
        return (mask & criteria);
    }

    /**
     * Ajoute l'heure de départ donnée à un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @param depMins1 les minutes de départ à ajouter
     * @return un nouveau critère empaquetés avec l'information sur les minutes de départ modifiée
     * @throws IllegalArgumentException si les minutes de départ sont hors des limites acceptables
     */
    public static long withDepMins(long criteria, int depMins1){
        Preconditions.checkArgument(depMins1 < 2880);
        Preconditions.checkArgument(depMins1 >= -240);

        long ComplementdepMins1 = 4095 - (depMins1+240); 

        // retirer les minutes de criteria avec le mask toute en translatant 
        long mask = (long) (ComplementdepMins1) << 51;
        return (withoutDepMins(criteria) | mask);
    }

    /**
     * Ajoute un changement supplémentaire dans un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @return un nouveau critère empaquetés avec un changement supplémentaire
     */
    public static long withAdditionalChange(long criteria){
        // on décale les bits pour correspondre à la fenetre des bits de changement et on ajoute
        long bitForChange = 0b1L << 32;
        long mask = 0b1111111L << 32; // mask pour étre sur d'etre sur 7 bits
        
        return (criteria + bitForChange) & mask;
    }

    /**
     * Ajoute une charge utile donnée à un critère empaquetés.
     * 
     * @param criteria le critère empaquetés sous forme de long
     * @param payload1 la charge utile à ajouter
     * @return un nouveau critère empaquetés avec la charge utile ajoutée
     */
    public static long withPayload(long criteria, int payload1) {
        long mask = ~0xFFFFFFFFL; // correction du mask 
        return (criteria & mask) | ((long) payload1 & 0xFFFFFFFFL);
    }
    
}
