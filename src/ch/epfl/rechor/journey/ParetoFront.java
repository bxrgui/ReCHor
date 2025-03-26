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
 * @author Anas Bergui (TODO: ton sciper code)
 * @author Eliot Gugler
 */
public class ParetoFront {

    private final long[] tuples;
    public static final ParetoFront EMPTY = new ParetoFront(new long[0]);

    private ParetoFront(long[] tuples){
        this.tuples = tuples;
    };

    /**
     * Retourne la taille de la frontière de Pareto
     * @return la taille de la frontière de Pareto
     */
    public int size(){
        return tuples.length;
    }

    /**
     * Retourne les critères d'optimisation empaquetés dont l'heure d'arrivée et le nombre de changements sont ceux
     * donnés, ou lève une NoSuchElementException si ces critères ne font pas partie de la frontière
     * @param arrMins minutes d'arrivée
     * @param changes nombre de changements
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
     * Permet de construire une frontière en ajoutant des tuples 
     * tout en respectant les contraintes de dominance.
     *
     */
    public static class Builder {
        private long[] frontiere;
        private  int capacity; // la capacité d'élements que possède la list
        private  int size; // le nombre d'élements que la list contient

        /**
         * Construit un bâtisseur avec une frontière initialement vide.
         */
        public Builder(){
            frontiere = new long[2]; 
            capacity = 2;
            size = 0;
        }

        /**
         * Construit un bâtisseur en copiant les attributs d'un autre bâtisseur donné.
         *
         * @param that le bâtisseur à copier
         */
        public Builder(Builder that){
            this.frontiere = new long[that.frontiere.length];
            System.arraycopy(that.frontiere, 0, frontiere, 0, frontiere.length);
            size = that.build().size();
            capacity = that.frontiere.length;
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
        public Builder add(long packedTuple){
            int insertionPoint = size;

            for (int i = 0; i < size; i++) {
                
                // tuple sans le payload
                long packedTupleNP1 = PackedCriteria.withPayload(packedTuple, 0);
                long packedTupleNP2 = PackedCriteria.withPayload(frontiere[i], 0);

                // si le tuple à inserer se fait dominer ou est equal alors on arrete tout 
                if (PackedCriteria.dominatesOrIsEqual(frontiere[i], packedTuple)) { // si le tuple qu'on veut ajouter se fait dominer ou égal
                    return this;
                }

                // si l'ordre lexcicographique correspond on garde en mémoire la position
                if (packedTupleNP1 < packedTupleNP2){
                    insertionPoint = i;
                    break;
                }
            }
            

            // si on dépasse la limite on ajoute de la place
            if(size == capacity){
                capacity = (int) (size * 1.5);
                long[] tempFrontiere = new long[capacity];
                System.arraycopy(frontiere, 0, tempFrontiere, 0, frontiere.length);
                frontiere = tempFrontiere;
            }


            // on ajoute le tuple à inserer à l'emplacement
            int start = insertionPoint;  // Position de l'index du début du groupe à décaler
            int end = size-1;    // Position de l'index de fin du groupe à décaler
            int newStart = insertionPoint+1; // index de jusqu'à ou décaler le groupe

            // décaler les valeurs
            System.arraycopy(frontiere, start, frontiere, newStart, (end - start + 1));
            


            frontiere[insertionPoint] = packedTuple;
            size += 1;



            // on suprime tout les tuple qui se font dominer par celui qu'on insere en faisant attention à pas suprimer celui qu'on a ajouté vue qu'il est equal à lui même
            for (int i = size - 1; i >= 0; i--){
                if (PackedCriteria.dominatesOrIsEqual(packedTuple, frontiere[i]) && i != insertionPoint) { // si le tuple qu'on veut ajouter se fait dominer ou égal
                    // remplacer le tuple par -4444 car on utilise des valeurs entre -240 et 2080 donc risque de bugger avec un 0
                    frontiere[i] = -4444; 
                    size -= 1;

                }
            }


            // on réarange les terme
            int targeted = -1;
            
            for (int i = 0; i < capacity; i++) {
                
                // on cherche le première enmplacement vide
                if (frontiere[i] == -4444 && targeted == -1){
                    System.err.println(this);
                    System.err.println("esque le tuple a l'emplacement " + i +" est -4444 alors que targeted vaux " + targeted);
                    targeted = i;
                } 
                else if (targeted == -1){
                    continue;
                }

                
                if (frontiere[i] != -4444){
                    frontiere[targeted] = frontiere[i];
                    frontiere[i] = -4444;
                    targeted += 1;

                }

            }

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
            // preserve l'imuabilité
            Builder builder = new Builder(that);

            // conversion 
            for (int i = 0; i < builder.frontiere.length; i++) {
                builder.frontiere[i] = PackedCriteria.withDepMins(that.frontiere[i], depMins);
            }

            // on prend tout les tuple de that
            for (int i = 0; i < size; i++) {
                boolean dominated = false;

                // on prend tout les tuples de this
                for (int j = 0; j < size; j++) {
                    System.out.println("that " + PakctoString(builder.frontiere[i])+ " est comparer avec " + "this " + PakctoString(this.frontiere[j]));
                    // si au moins un tuple de this domine un tuple de that alors on arrete l'iteration et on prend le suivant
                    if (PackedCriteria.dominatesOrIsEqual(this.frontiere[j], builder.frontiere[i])){
                        System.out.println("this " + PakctoString(this.frontiere[j]) + " domine " + "that " + PakctoString(that.frontiere[i]) );
                        dominated = true;
                        break;
                    }
                }

                // si on a trouvé aucun tuple qui se fait dominer alors on retourne directement false
                if(!dominated){
                    System.out.println(PakctoString(that.frontiere[i]) + " ne se fait dominer par aucun tuple");
                    return false;
                }
            }

            // si toutes les itérations se sont bien passé on retourne vrai
            return  true;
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

        /**
         * Retourne une représentation en chaîne de caractères lisible de la frontière en construction.
         *
         * @return une chaîne de caractères représentant la frontière
         */
        @Override
        public String toString() { 
            StringBuilder sg = new StringBuilder();
            sg.append("[ ");
            
            for (int i = 0; i < frontiere.length; i++) {
                if (i < size){
                    sg.append(PakctoString(frontiere[i]));
                }
                else{
                    sg.append(" (empty value= ").append(frontiere[i]).append(")");
                }
                
            }

            sg.append("]");

            return sg.toString();
        }


        /**
         * Convertit un tuple empaqueté en une chaîne de caractères lisible.
         *
         * @param pack le tuple empaqueté
         * @return une représentation en chaîne de caractères du tuple
         */
        public String PakctoString(long pack) { 
            StringBuilder sg = new StringBuilder();
            sg.append("(");
            if(PackedCriteria.hasDepMins((pack))){
                sg.append(String.format("%02dh%02d", (int) PackedCriteria.depMins(pack) / 60, (int) PackedCriteria.depMins(pack) % 60));
            }
            else{
                sg.append("na");
            }
            sg
            .append(", ")
            .append(String.format("%02dh%02d", (int) PackedCriteria.arrMins(pack) / 60, (int) PackedCriteria.arrMins(pack) % 60))
            .append(", ")
            .append(PackedCriteria.changes(pack))
            .append("), ");


            
            return sg.toString();
        }
    } 

    
}
