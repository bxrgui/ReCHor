package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

public class PackedCriteria {
    private PackedCriteria(){}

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

    public static boolean hasDepMins(long criteria){
        long mask = 0b111111111111L << 51; 
        // return false si l'information à l'emplacement des 62 à 51 bits est vide
        return (criteria & mask) != 0b0L; 
    }

    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));

        long mask = 0b111111111111L << 51;
        // on extrait les bits de l'emplacement de l'heure de départ et on les décales pour les faire correspondre à un int
        long heure = (criteria & mask) >> 51;
        long ComplementHeure = 4095 - heure;
        return (int)(ComplementHeure-240); 
    }

    public static int arrMins(long criteria){
        long mask = 0b111111111111L << 39; 
        // on extrait les bits de l'emplacement de l'heure d'arrivé et on les décales pour les faire correspondre à un int
        long heure = (criteria & mask) >>> 39; // changement en >>> car problème de sign avant
        return (int)(heure-240) ; 
    }

    public static int changes(long criteria){
        long mask = 0b1111111L << 32; 
        long changement = (criteria & mask) >> 32;
        return (int)(changement); 
    }

    public static int payload(long criteria){
        long mask = 0b11111111111111111111111111111111L;
        long chargeUtile = (criteria & mask);
        return (int)(chargeUtile); 
    }

    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){

        boolean hasDep1 = hasDepMins(criteria1);
        boolean hasDep2 = hasDepMins(criteria2);

        //"lève une IllegalArgumentException l'un des ensembles de critères possède une heure de départ mais l'autre pas,"
        Preconditions.checkArgument(!(hasDep1 ^ hasDep2));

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

        //2.2.2. Critères d'optimisation
        return  (d1 >= d2) && (a1 <= a2) && (c1 <= c2);
    }

    public static long withoutDepMins(long criteria){
        long mask = ~(0b111111111111L << 51); // fait l'inverse d'un mask pour suprimer seulement les bits de dep
        return (mask & criteria);
    }

    public static long withDepMins(long criteria, int depMins1){
        Preconditions.checkArgument(depMins1 < 2880);
        Preconditions.checkArgument(depMins1 >= -240);

        long ComplementdepMins1 = 4095 - (depMins1+240); 
        // retirer les minutes de criteria et en faisant le mask toute en translatant 
        long mask = (long) (ComplementdepMins1) << 51;
        return (withoutDepMins(criteria) | mask);
    }

    public static long withAdditionalChange(long criteria){
        // on décale les bits pour correspondre à la fenetre des bits de changement et on ajoute
        long bitForChange = 0b1L << 32;
        long mask = 0b1111111L << 32; // mask pour étre sur d'etre sur 7 bits
        
        return (criteria + bitForChange) & mask;
    }

    public static long withPayload(long criteria, int payload1) {
        long mask = ~0xFFFFFFFFL; // correction du mask 
        return (criteria & mask) | ((long) payload1 & 0xFFFFFFFFL);
    }
    
}
