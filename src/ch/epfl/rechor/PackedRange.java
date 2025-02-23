package ch.epfl.rechor;

public class PackedRange {
    private PackedRange(){}

    public static int pack(int startInclusive, int endExclusive){
        int softBit = endExclusive - startInclusive;
        int hardBit = startInclusive;

        // s'assurer que la borne inferieur est représenter sur 8 bit
        Preconditions.checkArgument(softBit < (1 << 8));
        Preconditions.checkArgument(softBit >= 0);
        // s'assurer que la borne supérieur est représenter sur 24bit
        Preconditions.checkArgument(hardBit < (1 << 24));
        Preconditions.checkArgument(hardBit >= 0);


        return  (hardBit << 8) | softBit; // egal à faire hardBit * 256 + softBit
    }

    // on fait un mask pour obtenir les 8 premié bit corespondant à la portée
    public static int length(int interval) {
        int mask = 0xFF;
        return (interval & mask);
    }

    // on décale les bit pour écraser la portée qui nous permet d'obtenir la borne inferieur
    public static int startInclusive(int interval){
        int hardBit = interval >> 8;
        return  hardBit & 0xFFFFFF; // mask de 24 bits pour éviter qu'il garde son sign
    }

    // on peut simplement utiliser les méthode existante en addition la porté et la borne inférieur pour trouver la borne superieur
    public static int endExclusive(int interval){
        return length(interval) + startInclusive(interval);
    }
}
