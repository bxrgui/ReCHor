package ch.epfl.rechor;

/**
 * Classe utilitaire fournissant des méthodes pour vérifier les préconditions des arguments.
 * Cette classe ne peut pas être instanciée.
 *
 * @author Eliot Gugler
 */
public final class Preconditions {
    /**
     * Constructeur privé pour empêcher l'instanciation de la classe.
     */
    private Preconditions() {}

    /**
     * Vérifie qu'une condition est vraie ; sinon, lève une exception IllegalArgumentException.
     *
     * @param shouldBeTrue condition devant être vraie
     * @throws IllegalArgumentException si la condition est fausse
     */
    public static void checkArgument(boolean shouldBeTrue){
        if (!shouldBeTrue){
            throw new IllegalArgumentException("Erreur de Preconditions");
        }
    }

    public static void checkArgument(boolean shouldBeTrue, String str){
        if (!shouldBeTrue){
            throw new IllegalArgumentException(str);
        }
    }
}


