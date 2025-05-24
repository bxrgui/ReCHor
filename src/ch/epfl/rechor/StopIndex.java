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
 * @author Anas Bergui
 */
public class StopIndex {

    private final List<String> name;
    private final Map<String, String> altName;

    /**
     * Normalise le text pour une meilleur correspondance
     * @param text le texte à normaliser.
     * @return le texte normalisé.
     */
    private String normalizeText(String text) {
        if (text == null) return "";
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }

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
            throw new NullPointerException("Query cannot be null.");
        }

        if ( maxStation < 0){
            throw new IllegalArgumentException("maxStation cannot be negative.");
        }

        if (query.isBlank()){
            return List.of();
        }

        // Sépare un mot en une liste délimitée par ses espaces
        String[] subQueryParts = query.trim().split("\\s+");

        // Utilisation d'un Stream pour effectuer la recherche
        return  Stream.concat(this.name.stream(), this.altName.keySet().stream())
                // Évite les doublons
                .distinct()
                // Filtre les noms selon les critères de recherche
                .filter( (stopName) -> {
                    String normalizedStopName = normalizeText(stopName);
                    // Compare si tous les éléments du mot séparé sont équivalents au nom recherché
                    return  Arrays.stream(subQueryParts).allMatch((sq) ->{
                        String normalizedSq = normalizeText(sq);
                        if (normalizedSq.isEmpty()) return true;

                        int currentFlags = Pattern.UNICODE_CASE;
                        if (sq.equals(sq.toLowerCase(java.util.Locale.ROOT))) {
                            currentFlags |= Pattern.CASE_INSENSITIVE;
                        }
                        Pattern pattern = Pattern.compile(Pattern.quote(normalizedSq), currentFlags);
                        // Vérifie si une partie du mot recherché est équivalente au nom des stations
                        return pattern.matcher(normalizedStopName).find();
                    });
                })
                // Transformation en Map pour le score, avec utilisation d'une LinkedHashMap pour conserver l'ordre d'insertion
                .collect(Collectors.toMap(
                        stopName -> stopName,
                        stopName -> Score(subQueryParts, stopName), // Pass original subQueryParts
                        (a, b) -> a, LinkedHashMap::new))
                // Trie des noms en fonction du score
                .entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .map(stopName -> {
                    // Si le nom est dans altName, remplace le nom par sa valeur
                    if (this.altName.containsKey(stopName)) {
                        return this.altName.get(stopName);
                    }
                    return stopName;
                })
                .distinct()
                //limit selon le nombre de station recherché
                .limit(maxStation)
                // renvoie sous forme de list
                .toList();
    }

    /**
     * Calcule un score de correspondance entre un nom d'arrêt et une requête.
     * Le score est basé sur la fréquence d'apparition des sous-requêtes dans le nom,
     * leur position au début ou à la fin. Il est utilisé pour trier
     * les résultats par pertinence.
     *
     * @param subQueryParts les sous-chaînes de la requête de recherche (découpées, original case)
     * @param stopName le nom d'arrêt à évaluer (original case)
     * @return un score de pertinence pour le nom donné
     */
    private int Score(String[] subQueryParts, String stopName) {
        String normalizedStopName = normalizeText(stopName);
        int totalScore = 0;

        // Parcours chaque sous-requête
        for (String sq : subQueryParts) {
            String normalizedSq = normalizeText(sq);
            if (normalizedSq.isEmpty()) continue;

            int currentFlags = Pattern.UNICODE_CASE;
            if (sq.equals(sq.toLowerCase(java.util.Locale.ROOT))) {
                currentFlags |= Pattern.CASE_INSENSITIVE;
            }
            Pattern pattern = Pattern.compile(Pattern.quote(normalizedSq), currentFlags);

            int scoreBase = 0;
            Matcher matcher = pattern.matcher(normalizedStopName);
            // Compte le nombre de fois où la sous-requête apparaît
            while (matcher.find()) {
                scoreBase++;
            }

            if (scoreBase == 0) continue;

            // Calcul du score de base
            int score = (normalizedStopName.isEmpty()) ? 0 : (int) ((scoreBase * 100.0) / normalizedStopName.length());


            // Vérifie si la sous-requête est au début
            if (pattern.matcher(normalizedStopName).lookingAt()) {
                score *= 4; // Facteur pour le début
            }

            // Vérifie si la sous-requête est à la fin
            Matcher endMatcher = Pattern.compile(Pattern.quote(normalizedSq) + "$", currentFlags).matcher(normalizedStopName);
            if (endMatcher.find()) {
                score *= 2;
            }

            totalScore += score;
        }

        return totalScore;
    }

}
