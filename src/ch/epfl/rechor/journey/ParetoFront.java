package ch.epfl.rechor.journey;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;

// doit étre immuable
//TODO: bien verifier l'immuabilité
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





    /*
     * Class imbriqué
     * 
     */
    public static class Builder {
        private long[] frontiere;
        

        ArrayList<Long> maList = new ArrayList<>();

        public Builder(){
            frontiere = new long[0]; // doit étre vide
        }

        // copy
        public Builder(Builder that){
            this.frontiere = new long[that.frontiere.length];
            System.arraycopy(that.frontiere, 0, frontiere, 0, frontiere.length);
        }

        public boolean isEmpty(){
            return frontiere.length == 0;
        }

        public Builder clear(){
            frontiere = new long[0];
            return this;
        }



        public Builder add(long packedTuple){
            //prendre on compte le fait que si on copie le tableau il faut garder une trace de la liste
            maList.clear();
            for (long l : frontiere) {
                maList.add(l);
            }
            int insertionPoint = maList.size();

            for (int i = 0; i < maList.size(); i++) {
                
                // tuple sans le payload
                long packedTupleNP1 = PackedCriteria.withPayload(packedTuple, 0);
                long packedTupleNP2 = PackedCriteria.withPayload(maList.get(i), 0);

                // si le tuple à inserer se fait dominer ou est equal alors on arrete tout 
                if (PackedCriteria.dominatesOrIsEqual(maList.get(i), packedTuple)) { // si le tuple qu'on veut ajouter se fait dominer ou égal
                    return this;
                }

                // si l'ordre lexcicographique correspond on garde en mémoire la position
                if (packedTupleNP1 < packedTupleNP2){
                    insertionPoint = i;
                    break;
                }
            }
            

            // on ajoute le tuple à inserer à l'emplacement
            maList.add(insertionPoint, packedTuple);

            // on suprime tout les tuple qui se font dominer par celui qu'on insere en faisant attention à pas suprimer celui qu'on a ajouté vue qu'il est equal à lui même
            for (int i = maList.size() - 1; i >= 0; i--){
                if (PackedCriteria.dominatesOrIsEqual(packedTuple, maList.get(i)) && i != insertionPoint) { // si le tuple qu'on veut ajouter se fait dominer ou égal
                    maList.remove(i);
                }
            }

            // conversion en frontier long[]
            frontiere = new long[maList.size()];
            for (int i = 0; i < frontiere.length; i++) {
                frontiere[i] = maList.get(i);
            }

            return this;
        }



        public Builder add(int arrMins, int changes, int payload){
            return add(PackedCriteria.pack(arrMins, changes, payload));
        }

        public Builder addAll(Builder that){
            for (long l : that.frontiere) {
                this.add(l);
            }
            return this;
        }

        /*
         * on pourrait aussi utiliser un stream pour cette méthode mais à voir
         */
        public boolean fullyDominates(Builder that, int depMins){
            // preserve l'imuabilité
            Builder builder = new Builder(that);

            // conversion 
            for (int i = 0; i < builder.frontiere.length; i++) {
                builder.frontiere[i] = PackedCriteria.withDepMins(that.frontiere[i], depMins);
            }

            // on prend tout les tuple de that
            for (long l : builder.frontiere) {
                boolean dominated = false;

                // on prend tout les tuples de this
                for (long m : this.frontiere) {
                    System.out.println("that " + PakctoString(l)+ " est comparer avec " + "this " + PakctoString(m));
                    // si au moins un tuple de this domine un tuple de that alors on arrete l'iteration et on prend le suivant
                    if (PackedCriteria.dominatesOrIsEqual(m, l)){
                        System.out.println("this " + PakctoString(m) + " domine " + "that " + PakctoString(l) );
                        dominated = true;
                        break;
                    }
                }

                // si on a trouvé aucun tuple qui se fait dominer alors on retourne directement false
                if(!dominated){
                    System.out.println(PakctoString(l) + " ne se fait dominer par aucun tuple");
                    return false;
                }
            }

            // si toutes les itérations se sont bien passé on retourne vrai
            return  true;
        }



        public void forEach(LongConsumer action){
            for (long value : frontiere) {
                action.accept(value);
            }
        }

        public ParetoFront build(){
            return new ParetoFront(frontiere.clone());
        }

        @Override
        public String toString() { 
            StringBuilder sg = new StringBuilder();
            sg.append("[ ");
            
            for (int i = 0; i < frontiere.length; i++) {
                sg.append(PakctoString(frontiere[i]));
            }

            sg.append("]");

            return sg.toString();
        }


        /*
         * méthode rajouter pour débbugage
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

        // TODO : Débuggage uniquement ( à enlever )
        public long[] getFrontier() {
            return frontiere;
        }
    } 
}
