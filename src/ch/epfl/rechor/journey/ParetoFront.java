package ch.epfl.rechor.journey;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

/**
 * Classe utilitaire représentant une frontière de Pareto pour le traitement 
 * de données de voyage compressées sous forme de tuples. 
 * Ces données sont stockées selon des critères d'optimisation 
 * et cette classe en permet l'accès.
 * 
 * @author Anas Bergui
 * @author Eliot Gugler
 */
public class ParetoFront {
    private final long[] tuples;
    public static final ParetoFront EMPTY = new ParetoFront(new long[0]);

    /**
     * Constructeur d'une frontière de Pareto.
     * 
     * 
     * @param tuples Un tableau de longs représentant les tuples associés à l'ensemble de Pareto.
     */
    private ParetoFront(long[] tuples){
        this.tuples = tuples;
    }


    /**
     * Retourne la taille de la frontière de Pareto
     * @return la taille de la frontière de Pareto
     */
    public int size(){
        return tuples.length;
    }


    /**
     * Retourne les critères d'optimisation empaquetés dont l'heure d'arrivée et le nombre de changements sont ceux
     * donnés
     * @param arrMins minutes d'arrivée
     * @param changes nombre de changements
     * @throws NoSuchElementException si ces critères ne font pas partie de la frontière
     * @return les critères d'optimisation empaquetés correspondants aux arguments
     */
    public long get(int arrMins, int changes){
        for (long tuple: tuples) { 
            if (PackedCriteria.changes(tuple) == changes && PackedCriteria.arrMins(tuple) == (arrMins)) {
                return tuple;
            }
        }
        throw new NoSuchElementException();
    }


    /**
     * Appelle la méthode accept de l'action de type LongConsumer donnée avec chacun des critères de la frontière
     * @param action l'action a effectuer sur chaqu'un des critères
     */
    public void forEach(LongConsumer action) {
        Arrays.stream(tuples).forEach(action);
    }


    /**
     * Classe représentant un bâtisseur de frontière de Pareto.
     * Permet de construire une frontière en ajoutant des tuples tout en respectant les contraintes de dominance.
     * Cette classe assure l'ajout de nouveaux éléments tout en maintenant l'intégrité de la frontière.
     */
    public static class Builder {
        private long[] frontiere;  // Tableau de longueurs représentant la frontière de Pareto
        private int capacity;      // Capacité actuelle de la frontière (nombre maximal d'éléments)
        private int size;          // Nombre d'éléments actuellement dans la frontière

        /**
         * Construit un bâtisseur avec une frontière initialement vide.
         * La capacité initiale de la frontière est de 2 éléments.
         */
        public Builder(){
            frontiere = new long[2]; // Initialisation du tableau de la frontière avec une capacité de 2 éléments
            capacity = 2;            // Capacité initiale de la frontière
            size = 0;                // Aucun élément n'a été ajouté au départ
        }

        /**
         * Construit un bâtisseur en copiant les attributs d'un autre bâtisseur donné.
         * Cette méthode crée une nouvelle instance de `Builder` qui est une copie complète de l'instance fournie.
         *
         * @param that le bâtisseur à copier, dont la frontière et les attributs sont dupliqués
         */
        public Builder(Builder that){
            this.frontiere = new long[that.frontiere.length]; // Copie du tableau de la frontière
            System.arraycopy(that.frontiere, 0, frontiere, 0, frontiere.length); // Copie des éléments de la frontière
            size = that.build().size(); // Copie du nombre d'éléments
            capacity = that.frontiere.length; // Copie de la capacité actuelle
        }


        /**
         * Indique si la frontière en cours de construction est vide.
         *
         * @return true si la frontière est vide, false sinon
         */
        public boolean isEmpty(){
            return size == 0;
        }


        /**
         * Vide la frontière en cours de construction.
         *
         * @return la frontière en construction
         */
        public Builder clear(){
            Arrays.fill(frontiere, 0);
            size = 0;
            return this;
        }


        /**
         * Ajoute un tuple empaqueté à la frontière en construction.
         * L'ajout est effectué seulement si le tuple n'est pas dominé 
         * ou égal à un tuple existant. Les tuples dominés par le nouveau 
         * sont supprimés.
         *
         * @param packedTuple le tuple empaqueté à ajouter
         * @return la frontière en construction
         */
        public Builder add(long packedTuple) {
            // Recherche de la position d'insertion
            int insertionPoint = size;
            for (int i = 0; i < size; i++) {
                long packedTupleNP1 = PackedCriteria.withPayload(packedTuple, 0);
                long packedTupleNP2 = PackedCriteria.withPayload(frontiere[i], 0);
            
                // Si le tuple à insérer est dominé ou égal à un tuple existant, on ne l'ajoute pas
                if (PackedCriteria.dominatesOrIsEqual(frontiere[i], packedTuple)) {
                    return this;
                }
            
                // on garde la position selon l'ordre lexicographique
                if (packedTupleNP1 < packedTupleNP2) {
                    insertionPoint = i;
                    break;
                }
            }
            
            // si requis on agrandit le tableau
            if (size == capacity) {
                capacity = (int) (capacity * 1.5); 
                long[] tempFrontiere = new long[capacity];
                System.arraycopy(frontiere, 0, tempFrontiere, 0, frontiere.length);
                frontiere = tempFrontiere;
            }
            
            // Décalage des éléments 
            if (insertionPoint < size) {
                System.arraycopy(frontiere, insertionPoint, frontiere, insertionPoint + 1, size - insertionPoint);
            }
            
            // Insertion du nouveau tuple
            frontiere[insertionPoint] = packedTuple;
            size++;
            
            // Suppression des éléments dominés par le tuple inséré
            int pointerIndex = 0;
            for (int i = 0; i < size; i++) {
                if (!PackedCriteria.dominatesOrIsEqual(packedTuple, frontiere[i]) || i == insertionPoint) {
                    frontiere[pointerIndex++] = frontiere[i];
                }
            }
            size = pointerIndex;
            
            return this;
        }

    
        /**
         * Ajoute un tuple avec les critères donnés à la frontière en construction.
         *
         * @param arrMins l'heure d'arrivée en minutes
         * @param changes le nombre de changements
         * @param payload la charge utile
         * @return la frontière en construction
         */
        public Builder add(int arrMins, int changes, int payload){
            return add(PackedCriteria.pack(arrMins, changes, payload));
        }


        /**
         * Ajoute tous les tuples d'un autre bâtisseur à la frontière en construction.
         *
         * @param that le bâtisseur contenant les tuples à ajouter
         * @return la frontière en construction
         */
        public Builder addAll(Builder that){
            for (long l : that.frontiere) {
                this.add(l);
            }
            return this;
        }


        /**
         * Vérifie si chaque tuple de la frontière d'un bâtisseur 
         * est dominé ou égal à au moins un tuple de la frontière actuelle.
         *
         * @param that le bâtisseur contenant la frontière à vérifier
         * @param depMins l'heure de départ à utiliser pour les tuples de l'autre bâtisseur
         * @return true si la condition est remplie, false sinon
         */
        public boolean fullyDominates(Builder that, int depMins){
            // préserve l'immuabilité
            Builder builder = new Builder(that);

            // conversion 
            for (int i = 0; i < builder.frontiere.length; i++) {
                builder.frontiere[i] = PackedCriteria.withDepMins(that.frontiere[i], depMins);
            }

            // on prend tous les tuples de that
            for (int i = 0; i < size; i++) {
                boolean dominated = false;

                // on prend tous les tuples de this
                for (int j = 0; j < size; j++) {
                    // si au moins un tuple de this domine un tuple de that alors on arrête l'itération et on prend le suivant
                    if (PackedCriteria.dominatesOrIsEqual(this.frontiere[j], builder.frontiere[i])){
                        dominated = true;
                        break;
                    }
                }

                // si on n'a trouvé aucun tuple qui se fait dominer alors on retourne directement false
                if (!dominated){
                    return false;
                }
            }

            // si toutes les itérations se sont bien passées, on retourne vrai
            return true;
        }


        /**
         * Permet de parcourir en itérant chaque élément de la frontière
         *
         * @param action l'action à appliquer à chaque tuple
         */
        public void forEach(LongConsumer action){
            for (int i = 0; i < size; i++) {
                action.accept(frontiere[i]);
            }
        }


        /**
         * Construit la frontière de Pareto à partir des tuples de la frontière en construction.
         *
         * @return la frontière de Pareto construite
         */
        public ParetoFront build() {
            long[] tempFrontier = Arrays.copyOf(frontiere, size);
            return new ParetoFront(tempFrontier.clone());
        }
    } 
}
