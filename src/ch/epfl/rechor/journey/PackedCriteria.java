package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

public class PackedCriteria {
    private PackedCriteria(){}

    //TODO: peut étre verifier si les entrée ou retourn d'heure sont correcte au format entre -240 (inclus) et 2880 (exclu)

    public static long pack(int arrMins, int changes, int payload){
        Preconditions.checkArgument(arrMins < 2880);
        Preconditions.checkArgument(arrMins >= -240);
        Preconditions.checkArgument(changes < (1<<7));

        arrMins += 240; // on le rend positifs sinon problème avec la manipulation de bits

        long contenu = 0b0000000000000000000000000000000000000000000000000000000000000000;
        contenu = (contenu | (long) arrMins << 39);
        contenu = (contenu | (long) changes << 32);
        contenu = (contenu | (long) payload);
        return contenu;
    }

    //TODO: verifier les masks et la manipulation de bits

    public static boolean hasDepMins(long criteria){
        long mask = 0b111111111 << 51; 
        // return false si l'information à l'emplacement des 62 à 51 bits est vide
        return (criteria & mask) != 0; 
    }

    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));

        long mask = 0b11111111111 << 51;
        // on extrait les bits de l'emplacement de l'heure de départ et on les décales pour les faire correspondre à un int
        long heure = (criteria & mask) >> 51;
        return (int)(heure); //TODO: peut étre ajouter -240
    }

    public static int arrMins(long criteria){
        long mask = 0b11111111111 << 39;
        // on extrait les bits de l'emplacement de l'heure d'arrivé et on les décales pour les faire correspondre à un int
        long heure = (criteria & mask) >> 39;
        return (int)(heure); //TODO: peut étre ajouter -240
    }

    public static int changes(long criteria){
        long mask = 0b111111 << 32;
        long changement = (criteria & mask) >> 32;
        return (int)(changement); 
    }

    public static int payload(long criteria){
        long mask = 0b111111111;
        long chargeUtile = (criteria & mask);
        return (int)(chargeUtile); 
    }

    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){

        //"lève une IllegalArgumentException l'un des ensembles de critères possède une heure de départ mais l'autre pas,"
        //TODO: à voir si il veulent une bicondition donc inverse de xor ou si il veulent  
        Preconditions.checkArgument(!(hasDepMins(criteria1) ^ hasDepMins(criteria2)));

        // triplet 1
        int d1 = depMins(criteria1);
        int a1 = depMins(criteria1);
        int c1 = changes(criteria1);

        // triplet 2
        int d2 = depMins(criteria2);
        int a2 = depMins(criteria2);
        int c2 = changes(criteria2);

        //2.2.2. Critères d'optimisation
        return  (d1 >= d2) && (a1 <= a2) && (c1 <= c2);
    }

    public static long withoutDepMins(long criteria){
        long mask = 0b11111111111 << 51;
        return (mask & criteria);
    }

    public static long withDepMins(long criteria, int depMins1){
        // retirer les minutes de criteria et en faisant le mask toute en translatant 
        long mask = (long) (depMins1+240) << 51;
        return (withoutDepMins(criteria) | mask);
    }

    public static long withAdditionalChange(long criteria){
        // on s'assure qu'il dépasse pas la charge 
        //TODO: voir si nécessair
        Preconditions.checkArgument(changes(criteria)+1 < 128);
        // on peut eventuelement utiliser un mask mais je ne sais pas si c'est nécessair
        return criteria+1;
    }

    public static long withPayload(long criteria, int payload1){
        long mask = 0b0000000;
        // on suprime le payload de crtieria avec un mask et on rajoute celui de payload1
        return (criteria & mask) | ((long) payload1);
    }
}
