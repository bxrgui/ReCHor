package ch.epfl.rechor.journey;

import java.util.ArrayList;
import java.util.function.LongConsumer;

// doit étre immuable
//TODO: bien verifier l'immuabilité
public class ParetoFront {

    
    /*
     * espace pour code 3.10
     */



    public static  class Builder {
        private long[] frontiere;

        ArrayList<Long> maList = new ArrayList<>();

        public Builder(){
            frontiere = new long[0]; // doit étre vide
        }

        // copy
        public Builder(Builder that){

            this.frontiere = new long[that.frontiere.length];
            System.arraycopy(that.frontiere, 0, this.frontiere, 0, that.frontiere.length);
        }

        public boolean isEmpty(){
            return frontiere.length == 0;
        }

        public Builder clear(){
            frontiere = new long[0];
            return this;
        }



        public Builder add(long packedTuple){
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
            for (long l : that.getFrontier()) {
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
            for (int i = 0; i < builder.getFrontier().length; i++) {
                builder.getFrontier()[i] = PackedCriteria.withDepMins(that.getFrontier()[i], depMins);
            }

            // on prend tout les tuple de that
            for (long l : this.getFrontier()) {
                boolean dominated = false;

                // on prend tout les tuples de this
                for (long m : builder.getFrontier()) {
                    System.out.println(PakctoString(l)+ " est compare avec " + PakctoString(m));
                    // si au moins un tuple de this domine un tuple de that alors on arret l'iteration et on prend le suivant
                    if (PackedCriteria.dominatesOrIsEqual(l, m)){
                        System.out.println(PakctoString(l) + " domine " + PakctoString(m) );
                        dominated = true;
                        break;
                    }
                }

                // si on a trouvé aucun tuple qui se fait dominer alors on retourne directement false
                if(!dominated){
                    System.out.println(PakctoString(l) + " ne domine aucun tuple");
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
            //TODO: faire cette méthode quand 3.10 sera fait
            throw new UnsupportedOperationException("a faire après que 3.10 soit fait");
        }

        @Override
        public String toString() { 
            StringBuilder sg = new StringBuilder();
            sg.append("[ ");
            for (int i = 0; i < frontiere.length; i++) {
                sg.append(PakctoString(frontiere[i]));
            }

            sg.append("]");

            //System.out.println("Builder " + Arrays.toString(frontiere) );
            return sg.toString();
        }



        /*
         * fonction rajouter en plus
         */
        //TODO: a enlver par la suite
        public long[] getFrontier(){
            return frontiere;
        }

        //TODO: a enlver par la suite
        public int size(){
            return frontiere.length;
        }


        public String PakctoString(long pack) { 
            StringBuilder sg = new StringBuilder();
            sg.append("(");
                if(PackedCriteria.hasDepMins((pack))){
                    sg.append(String.format("%02dh%02d", (int) PackedCriteria.depMins(pack) / 60, (int) PackedCriteria.depMins(pack) % 60));
                }
                else{
                    sg.append("na");
                }
                sg.append(", ");
                sg.append(String.format("%02dh%02d", (int) PackedCriteria.arrMins(pack) / 60, (int) PackedCriteria.arrMins(pack) % 60));
                sg.append(", ");
                sg.append(PackedCriteria.changes(pack));
                sg.append("), ");


            
            return sg.toString();
        }
    } 
}
