package ch.epfl.rechor;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    public StopIndex(List<String> name, Map<String, String> altName) {
        this.name = List.copyOf(name);
        this.altName = Map.copyOf(altName);
    }
    
    public List<String> stopsMatching(String query, int maxStation){
        if (query == null){
            throw new NullPointerException();
        }
        
        if ( maxStation < 0 || maxStation > name.size()){
            throw new IndexOutOfBoundsException();
        }

        

        // Index binaire pour la méthode Pattern
        int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE; 

        // sépare un mot en une list délimité par ses éspaces
        String[] subQuery = query.trim().split("\\s+");
        
        // Stream pour faire la recherche 
        return  Stream.concat(name.stream(), altName.keySet().stream())
            // évite les doublons
            .distinct()
            // filtre les noms selon les critère de recherche
            .filter( (nom) -> {
                // compare si tout les élement de mots séparer sont équivalents au noms recherché
                return  Arrays.stream(subQuery).allMatch((sq) ->{
                    // permet de transformer la partie du mot itéré de sorte à ingorer la sensibilité au charactère spéciaux
                    Pattern pattern = Pattern.compile(patternAccent(sq), flags);
                    // fait une Condition si une partie du mot rechercher est équivalents au mot noms des stations
                    return pattern.matcher(nom).find();
                });
            })
            // transformation en Map pour le score
            .collect(Collectors.toMap(nom -> nom, nom -> Score(subQuery, nom)))
            // tri des noms en fonctions du score
            .entrySet().stream()
            .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
            .map(Map.Entry::getKey)
            .map(nom -> { 
                // Si le nom est dans altName, remplace le nom par sa valeur
                if (altName.containsKey(nom)) {
                    return altName.get(nom); // Remplace la clé par la valeur
                }
                return nom; // Si ce n'est pas une clé dans altName, laisse le nom inchangé
            })
            .distinct()
            //limit selon le nombre de station recherché
            .limit(maxStation)
            // renvoie sous forme de list
            .collect(Collectors.toList());
    }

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
            if (pattern.matcher(nom).find(0)) {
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

    // permet de transformer un mot en mot composé de regex
    private String patternAccent(String s){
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
