package ch.epfl.rechor;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Représente un index de noms d'arrêts permettant des recherches approximatives.
 *
 * Cette classe immuable permet d'effectuer des recherches floues ou partielles
 * parmi une liste d'arrêts, en tenant compte des noms alternatifs. Les résultats
 * sont triés par pertinence décroissante et limités à un nombre maximal spécifié.
 *
 * Les noms alternatifs sont transparents pour l'utilisateur, mais seuls
 * les noms principaux apparaissent dans la liste de résultats.
 *
 * @author Eliot Gugler
 */
public class StopIndex {

    private List<String> name;
    private Map<String, String> altName;

    // table pour le regex
    private static final Map<Character, String> EQUIVALENCES = Map.of(
            'a', "[aáàâä]",
            'e', "[eéèêë]",
            'i', "[iíìîï]",
            'o', "[oóòôö]",
            'u', "[uúùûü]",
            'c', "[cç]"
    );

    /**
     * Construit un index de noms d'arrêts à partir d'une liste de noms principaux
     * et d'une table de noms alternatifs.
     *
     * @param name la liste des noms d'arrêts principaux à indexer
     * @param altName une table associant les noms alternatifs aux noms principaux
     */
    public StopIndex(List<String> name, Map<String, String> altName) {
        this.name = List.copyOf(name);
        this.altName = Map.copyOf(altName);
    }

    /**
     * Retourne la liste des noms d'arrêts correspondant à une requête donnée,
     * triés par pertinence décroissante et sans doublons.
     * Les noms alternatifs sont pris en compte dans la recherche, mais seuls les
     * noms principaux sont présents dans la liste retournée.
     *
     * @param query la requête de recherche (texte saisi par l'utilisateur)
     * @param maxStation le nombre maximum de noms d'arrêts à retourner
     * @return la liste des noms d'arrêts correspondant à la requête, sans doublons
     * @throws IllegalArgumentException si maxStation est strictement négatif
     * @throws NullPointerException si query est null
     */
    public List<String> stopsMatching(String query, int maxStation){
        if (query == null){
            throw new NullPointerException();
        }

        if ( maxStation < 0){
            throw new IndexOutOfBoundsException();
        }

        if (query.isBlank()){
            return List.of();
        }


        // Index binaire pour la méthode Pattern
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

        // Sépare un mot en une liste délimitée par ses espaces
        String[] subQuery = query.trim().split("\\s+");

        // Utilisation d'un Stream pour effectuer la recherche
        return  Stream.concat(name.stream(), altName.keySet().stream())
                // Évite les doublons
                .distinct()
                // Filtre les noms selon les critères de recherche
                .filter( (nom) -> {
                    // Compare si tous les éléments du mot séparé sont équivalents au nom recherché
                    return  Arrays.stream(subQuery).allMatch((sq) ->{
                        // Transforme la partie du mot itéré pour ignorer la sensibilité aux caractères spéciaux
                        Pattern pattern = Pattern.compile(patternAccent(sq), flags);
                        // Vérifie si une partie du mot recherché est équivalente au nom des stations
                        return pattern.matcher(nom).find();
                    });
                })
                // Transformation en Map pour le score, avec utilisation d'une LinkedHashMap pour conserver l'ordre d'insertion
                .collect(Collectors.toMap(nom -> nom, nom -> Score(subQuery, nom), (a, b) -> a, LinkedHashMap::new))
                // Trie des noms en fonction du score
                .entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .map(nom -> {
                    // Si le nom est dans altName, remplace le nom par sa valeur
                    if (altName.containsKey(nom)) {
                        return altName.get(nom);
                    }
                    return nom;
                })
                .distinct()
                //limit selon le nombre de station recherché
                .limit(maxStation)
                // renvoie sous forme de list
                .collect(Collectors.toList());
    }

    /**
     * Calcule un score de correspondance entre un nom d'arrêt et une requête.
     * Le score est basé sur la fréquence d'apparition des sous-requêtes dans le nom,
     * leur position au début ou à la fin. Il est utilisé pour trier
     * les résultats par pertinence.
     *
     * @param subQuery les sous-chaînes de la requête de recherche (découpées)
     * @param nom le nom d'arrêt à évaluer
     * @return un score de pertinence pour le nom donné
     */
    private int Score(String[] subQuery, String nom) {
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        int totalScore = 0;

        // Parcours chaque sous-requête
        for (String querry : subQuery) {
            Pattern pattern = Pattern.compile(patternAccent(querry), flags);
            int scoreBase = 0;

            Matcher matcher = pattern.matcher(nom);
            // Compte le nombre de fois où la sous-requête apparaît
            while (matcher.find()) {
                scoreBase++;
            }

            // Calcul du score de base
            int score = (int) ((scoreBase * 100) / nom.length());

            // Vérifie si la sous-requête est au début
            if (pattern.matcher(nom).lookingAt()) {
                score *= 4; // Facteur pour le début
            }

            // Vérifie si la sous-requête est à la fin
            if (pattern.matcher(nom).find(nom.length() - querry.length())) {

                score *= 2; // Facteur pour la fin
            }

            totalScore += score;
        }

        return totalScore;
    }

    /**
     * Transforme une chaîne de caractères en une expression régulière tolérante aux accents.
     *
     * @param s la chaîne à transformer
     * @return une expression régulière représentant la chaîne avec prise en compte des accents
     */
    private String patternAccent(String s){
        String normalizer = Normalizer.normalize(s, Normalizer.Form.NFD);
        s = normalizer.replaceAll("\\p{M}", "");

        StringBuilder regex = new StringBuilder();

        for (char c : s.toLowerCase().toCharArray()) {
            if (EQUIVALENCES.containsKey(c)) {
                regex.append(EQUIVALENCES.get(c));
            } else {
                regex.append(Pattern.quote(String.valueOf(c)));
            }
        }

        return regex.toString();
    }

}
