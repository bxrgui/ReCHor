package ch.epfl.rechor;

import java.util.List;
import java.util.Map;


/**
 * Représente un élément JSON.
 * Cette interface peut représenter un tableau, un objet, une chaîne ou un nombre JSON.
 * 
 * @author Eliot Gugler
 */
public sealed interface Json {

    /**
     * Représente un tableau JSON.
     *
     * @param list la liste des éléments JSON contenus dans le tableau
     */
    public record JArray(List<Json> list) implements Json{
        /**
         * Retourne une représentation textuelle JSON du tableau.
         * @return une chaîne représentant le tableau JSON
         */
        @Override
        public final String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append('[');
            boolean first = true;
            for (Json json : list) {
                if (!first) {
                    stringBuilder.append(',');
                }
                first = false;
                stringBuilder.append(json.toString());
            }
            stringBuilder.append(']');
            return stringBuilder.toString();
        }
    }
    
    /**
     * Représente un objet JSON.
     *
     * @param map la table de hachage associant une clé (chaîne) à une valeur JSON
     */
    record JObject(Map<String, Json> map) implements Json {

        /**
         * Retourne une représentation textuelle JSON de l'objet.
         * @return une chaîne représentant l'objet JSON
         */
        @Override
        public final String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("{");
            boolean first = true;
            for (Map.Entry<String, Json> entry : map.entrySet()) {
                if (!first) {
                    stringBuilder.append(",");
                }
                first = false;
                stringBuilder.append('"').append(entry.getKey()).append('"')
                             .append(":")
                             .append(entry.getValue().toString());
            }
            stringBuilder.append("}");
            return stringBuilder.toString();
        }
    }

    /**
     * Représente une chaîne JSON.
     *
     * @param jsonString la chaîne de caractères JSON
     */
    record JString(String jsonString) implements Json {
        /**
         * Retourne une représentation textuelle JSON de la chaîne.
         * @return une chaîne représentant la chaîne JSON
         */
        @Override
        public final String toString() {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append('"').append(jsonString).append('"');
            return stringBuilder.toString();
        }
    }

    /**
     * Représente un nombre JSON.
     *
     * @param jsonDouble le nombre représenté sous forme de Double
     */
    record JNumber(Double jsonDouble) implements Json {
        /**
         * Retourne une représentation textuelle JSON du nombre.
         * @return une chaîne représentant le nombre JSON
         */
        @Override
        public final String toString() {
            return Double.toString(jsonDouble);
        }
    }
}
