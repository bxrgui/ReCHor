package ch.epfl.rechor.journey;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

/**
 * Classe utilitaire représentant une frontière de Pareto pour le traitement
 * de données de voyage compressées sous forme de tuples.
 *
 * @author Anas Bergui
 * @author Eliot Gugler
 */
public final class ParetoFront {
    public static final ParetoFront EMPTY = new ParetoFront(new long[0]);
    private final long[] tuples;


    /**
     * Constructeur privé pour initialiser la frontière de Pareto.
     *
     * @param tuples les tuples de la frontière
     */
    private ParetoFront(long[] tuples) {
        this.tuples = tuples;
    }

    /**
     * Retourne la taille de la frontière de Pareto.
     *
     * @return la taille de la frontière
     */
    public int size() {
        return tuples.length;
    }

    /**
     * Retourne le tuple de la frontière de Pareto correspondant aux critères donnés.
     *
     * @param arrMins les minutes depuis minuit
     * @param changes le nombre de changements
     * @return le tuple correspondant
     */
    public long get(int arrMins, int changes) {
        for (long t : tuples) {
            if (PackedCriteria.arrMins(t) == arrMins
                    && PackedCriteria.changes(t) == changes) {
                return t;
            }
        }
        throw new NoSuchElementException();
    }

    /**
     * Applique une action à chaque tuple de la frontière de Pareto.
     *
     * @param action l'action à appliquer
     */
    public void forEach(LongConsumer action) {
        for (long t : tuples) action.accept(t);
    }

    /**
     * Classe interne pour construire une frontière de Pareto.
     */
    public static final class Builder {
        private static final int INITIAL_CAPACITY = 2;

        private long[] frontiere;
        private int size;

        /**
         * Constructeur pour initialiser la frontière de Pareto.
         */
        public Builder() {
            frontiere = new long[INITIAL_CAPACITY];
            size = 0;
        }

        /**
         * Constructeur pour initialiser la frontière de Pareto.
         *
         * @param that la frontière de Pareto à copier
         */
        public Builder(Builder that) {
            this.size = that.size;
            this.frontiere = Arrays.copyOf(that.frontiere,
                    that.frontiere.length);
        }

        /**
         * Vérifie si la frontière de Pareto est vide.
         *
         * @return true si la frontière est vide, false sinon
         */
        public boolean isEmpty() {
            return size == 0;
        }

        /**
         * Réinitialise et renvoie un nouveau builder comme dans la version corrigée.
         *
         * @return le nouveau builder
         */
        public Builder clear() {
            size = 0;
            this.frontiere = new long[INITIAL_CAPACITY];
            return new Builder(this);
        }

        /**
         * Ajoute un tuple si, et seulement si, aucun tuple existant ne le domine.
         *
         * @param packedTuple le tuple à ajouter
         * @return le builder
         */
        public Builder add(long packedTuple) {

            /* 1) Un tuple déjà présent qui domine (ou ==) -> on abandonne. */
            for (int i = 0; i < size; i++)
                if (PackedCriteria.dominatesOrIsEqual(frontiere[i], packedTuple))
                    return this;

            /* 2) Éliminer les tuples dominés par le nouveau. */
            int newSize = 0;
            for (int i = 0; i < size; i++)
                if (!PackedCriteria.dominatesOrIsEqual(packedTuple,
                        frontiere[i]))
                    frontiere[newSize++] = frontiere[i];
            size = newSize;

            /* 3) Assurer la capacité (si size + 1 > length). */
            if (size + 1 > frontiere.length) {
                frontiere = Arrays.copyOf(frontiere,
                        (int) (frontiere.length * 1.5));
            }

            /* 4) Ajouter puis trier la partie utile du tableau. */
            frontiere[size++] = packedTuple;

            // Tri à bulles des tuples selon nos critères
            for (int i = 0; i < size - 1; i++) {
                for (int j = 0; j < size - i - 1; j++) {
                    long a = frontiere[j];
                    long b = frontiere[j + 1];

                    int arrComp = Integer.compare(PackedCriteria.arrMins(a), PackedCriteria.arrMins(b));
                    if (arrComp > 0 || (arrComp == 0 && PackedCriteria.changes(a) > PackedCriteria.changes(b)) ||
                            (arrComp == 0 && PackedCriteria.changes(a) == PackedCriteria.changes(b) &&
                                    PackedCriteria.hasDepMins(a) && PackedCriteria.hasDepMins(b) &&
                                    PackedCriteria.depMins(a) < PackedCriteria.depMins(b))) {
                        // Échanger les éléments
                        long temp = frontiere[j];
                        frontiere[j] = frontiere[j + 1];
                        frontiere[j + 1] = temp;
                    }
                }
            }

            return this;
        }

        /**
         * Ajoute un tuple avec les critères donnés.
         *
         * @param arrMins les minutes depuis minuit
         * @param changes le nombre de changements
         * @param payload la charge utile
         * @return le builder
         */
        public Builder add(int arrMins, int changes, int payload) {
            return add(PackedCriteria.pack(arrMins, changes, payload));
        }

        /**
         * Ajoute tous les tuples utiles d'un autre builder.
         *
         * @param that le builder à ajouter
         * @return le builder
         */
        public Builder addAll(Builder that) {
            for (int i = 0; i < that.size; i++)  // seulement la partie active
                this.add(that.frontiere[i]);
            return this;
        }

        /**
         * Vérifie si la frontière de Pareto en cours domine complètement celle donnée.
         *
         * @param that    la frontière à vérifier
         * @param depMins la minute de départ
         * @return true si la frontière en cours domine complètement celle donnée, false sinon
         */
        public boolean fullyDominates(Builder that, int depMins) {
            for (int i = 0; i < that.size; i++) {
                long toDominate =
                        PackedCriteria.withDepMins(that.frontiere[i], depMins);
                boolean dominated = false;
                for (int j = 0; j < this.size && !dominated; j++)
                    dominated = PackedCriteria.dominatesOrIsEqual(
                            this.frontiere[j], toDominate);
                if (!dominated) return false;
            }
            return true;
        }

        /**
         * Applique une action à chaque tuple de la frontière en cours.
         *
         * @param action l'action à appliquer
         */
        public void forEach(LongConsumer action) {
            for (int i = 0; i < size; i++) action.accept(frontiere[i]);
        }

        /**
         * Construit la frontière de Pareto à partir des tuples de la frontière en construction.
         *
         * @return la frontière de Pareto construite
         */
        public ParetoFront build() {
            return new ParetoFront(Arrays.copyOf(frontiere, size));
        }
    }
}
