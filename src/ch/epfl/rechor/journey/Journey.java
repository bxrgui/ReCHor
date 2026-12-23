package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;


/**
 * Représente un voyage composé de plusieurs étapes (Legs).
 * Peut inclure des trajets en transport ou à pied.
 *
 * @author Eliot Gugler
 * @author Anas Bergui
 */
public record Journey(List<Leg> legs) {

    /**
     * Constructeur pour créer un voyage à partir d'une liste d'étapes.
     *
     * @param legs la liste des étapes du voyage
     * @throws IllegalArgumentException si la liste des étapes est vide ou si les étapes ne respectent pas les règles d'alternance
     */
    public Journey {
        Objects.requireNonNull(legs);
        Preconditions.checkArgument(!legs.isEmpty());
        legs = List.copyOf(legs);
        Leg lastLeg = legs.getFirst();
        for (int i = 1; i < legs.size(); i++) {
            Leg currentLeg = legs.get(i);
            // Vérification alternance transport/marche
            Preconditions.checkArgument(!(currentLeg instanceof Leg.Transport && lastLeg instanceof Leg.Transport));
            Preconditions.checkArgument(!(currentLeg instanceof Leg.Foot && lastLeg instanceof Leg.Foot));
            // Chaque étape part de là où la précédente s'est arrêtée, et pas avant son arrivée
            Preconditions.checkArgument(!currentLeg.depTime().isBefore(lastLeg.arrTime()));
            Preconditions.checkArgument(lastLeg.arrStop().equals(currentLeg.depStop()));
            lastLeg = currentLeg;
        }
    }

    /**
     * Retourne l'arrêt de départ du voyage (celui de la première étape).
     *
     * @return l'arrêt de départ du voyage
     */
    public Stop depStop() {
        return legs.getFirst().depStop();
    }

    /**
     * Retourne l'arrêt d'arrivée du voyage (celui de la dernière étape).
     *
     * @return l'arrêt d'arrivée du voyage
     */
    public Stop arrStop() {
        return legs.getLast().arrStop();
    }

    /**
     * Retourne date/heure de début du voyage (celle de la première étape).
     *
     * @return date/heure de début du voyage
     */
    public LocalDateTime depTime() {
        return legs.getFirst().depTime();
    }

    /**
     * Retourne date/heure de fin du voyage (celle de la dernière étape).
     *
     * @return date/heure de fin du voyage
     */
    public LocalDateTime arrTime() {
        return legs.getLast().arrTime();
    }

    /**
     * Retourne la durée totale du voyage (celle séparant la date/heure de fin de celle de début).
     *
     * @return la durée totale du voyage
     */
    public Duration duration() {
        return Duration.between(depTime(), arrTime());
    }

    /**
     * Interface scellée et imbriquée représentant une étape d'un voyage.
     * Les étapes peuvent être de deux types : en transport ou à pied.
     */
    public sealed interface Leg {
        /**
         * Retourne l'arrêt de départ de cette étape.
         *
         * @return l'arrêt de départ
         */
        Stop depStop();

        /**
         * Retourne date/heure de départ de cette étape.
         *
         * @return date/heure de départ
         */
        LocalDateTime depTime();

        /**
         * Retourne l'arrêt d'arrivée de cette étape.
         *
         * @return l'arrêt d'arrivée
         */
        Stop arrStop();

        /**
         * Retourne date/heure d'arrivée de cette étape.
         *
         * @return date/heure d'arrivée
         */
        LocalDateTime arrTime();

        /**
         * Retourne les arrêts intermédiaires de cette étape.
         *
         * @return la liste des arrêts intermédiaires
         */
        List<IntermediateStop> intermediateStops();

        /**
         * Retourne la durée de cette étape.
         *
         * @return la durée de l'étape
         */
        default Duration duration() {
            return Duration.between(depTime(), arrTime());
        }

        /**
         * Enregistrement imbriqué qui représente un arrêt intermédiaire dans une étape.
         */
        record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {
            /**
             * Constructeur pour créer un arrêt intermédiaire.
             *
             * @param stop    l'arrêt intermédiaire (doit être non nul)
             * @param arrTime date/heure d'arrivée à l'arrêt
             * @param depTime date/heure de départ de l'arrêt
             * @throws NullPointerException     si l'arrêt intermédiaire est nul
             * @throws IllegalArgumentException si l'heure de départ est avant l'heure d'arrivée
             */
            public IntermediateStop {
                Objects.requireNonNull(stop);
                Preconditions.checkArgument(!depTime.isBefore(arrTime));
            }
        }

        /**
         * Représente une étape effectuée en transport public entre deux arrêts, avec éventuellement des arrêts intermédiaires.
         */
        record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime,
                         List<IntermediateStop> intermediateStops, Vehicle vehicle, String route,
                         String destination) implements Leg {
            /**
             * Constructeur pour créer un trajet en transport.
             *
             * @param depStop           l'arrêt de départ (doit être non nul)
             * @param depTime           l'heure de départ (doit être non nul)
             * @param arrStop           l'arrêt d'arrivée (doit être non nul)
             * @param arrTime           l'heure d'arrivée (doit être non nul)
             * @param intermediateStops les arrêts intermédiaires pendant le trajet
             * @param vehicle           le véhicule utilisé pour le transport (doit être non nul)
             * @param route             le nom de la ligne ou du trajet (doit être non nul)
             * @param destination       la destination du trajet (doit être non nul)
             * @throws NullPointerException     si une entrée autre que les arrêts intermédiaires est nulle
             * @throws IllegalArgumentException si l'heure d'arrivée est avant l'heure de départ
             */
            public Transport {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(arrTime);
                Objects.requireNonNull(vehicle);
                Objects.requireNonNull(route);
                Objects.requireNonNull(destination);
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
                intermediateStops = List.copyOf(intermediateStops);
            }
        }

        /**
         * Représente une étape à pied entre deux arrêts.
         */
        record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg {
            /**
             * Constructeur pour créer une étape à pied.
             *
             * @param depStop l'arrêt de départ (doit être non nul)
             * @param depTime l'heure de départ (doit être non nul)
             * @param arrStop l'arrêt d'arrivée (doit être non nul)
             * @param arrTime l'heure d'arrivée (doit être non nul)
             * @throws NullPointerException     si l'heure d'arrivée, l'arrêt d'arrivée, l'heure de départ ou l'arrêt de départ est nul
             * @throws IllegalArgumentException si l'heure d'arrivée est avant l'heure de départ
             */
            public Foot {
                Objects.requireNonNull(depStop);
                Objects.requireNonNull(depTime);
                Objects.requireNonNull(arrStop);
                Objects.requireNonNull(arrTime);
                Preconditions.checkArgument(!arrTime.isBefore(depTime));
            }

            /**
             * Retourne la liste des arrêts intermédiaires pour cette étape à pied qui est toujours vide
             * car une étape à pied ne comporte jamais d'arrêts intermédiaires.
             *
             * @return une liste vide
             */
            @Override
            public List<IntermediateStop> intermediateStops() {
                return List.of();
            }

            /**
             * Vérifie si cette étape est un changement au sein de la même gare.
             *
             * @return true si l'étape est un changement, false sinon
             */
            public boolean isTransfer() {
                return depStop.name().equals(arrStop.name());
            }
        }
    }
}
