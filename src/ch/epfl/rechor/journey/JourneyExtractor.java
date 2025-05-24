package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Transfers;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Classe publique non instanciable permettant l'extraction et la création
 * d'un voyage à partir de données aplaties. Les voyages peuvent inclure une
 * étape à pied initiale et finale et alternent entre une étape à pied et
 * une étape en véhicule.
 *
 * @author Eliot Gugler
 * @author Anas Bergui
 */
public final class JourneyExtractor {

    private JourneyExtractor() {
    }

    /**
     * Permet la création d'une liste de voyages à partir du profil d'une station de départ
     * et de l'index d'une station d'arrivée.
     *
     * @param profile      le profil de la station de départ
     * @param depStationId l'index de la station de départ
     * @return une liste composée des différents voyages
     */
    public static List<Journey> journeys(Profile profile, int depStationId) {
        List<Journey> journeys = new ArrayList<>();
        ParetoFront initialPF = profile.forStation(depStationId);
        Connections connections = profile.connections();
        Trips trips = profile.trips();

        initialPF.forEach(criteria -> {
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            Journey journey = buildJourney(profile, depStationId, depTime, arrTime, connections, trips);
            if (journey != null) {
                journeys.add(journey);
            }
        });

        journeys.sort(Comparator.comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));
        return journeys;
    }

    /**
     * Reconstruit un trajet à partir des paramètres donnés en s'assurant que les segments de trajet alternent :
     * après le premier segment, un segment en transport est toujours précédé d'un segment à pied.
     * <p>
     * Lors de la première itération, si la station d'embarquement candidate est la même que la station de départ,
     * aucun segment à pied n'est ajouté (cela représente simplement l'attente). Lors des itérations suivantes,
     * un segment à pied est toujours inséré — même si la station est identique — pour garantir l'alternance.
     *
     * @param profile      le profil de voyage
     * @param depStationId l'identifiant de la station de départ
     * @param depTime      l'heure de départ en minutes depuis minuit
     * @param arrTime      l'heure d'arrivée cible globale (en minutes depuis minuit)
     * @param connections  les correspondances disponibles
     * @param trips        les informations sur les trajets
     * @return un trajet s'il comporte au moins un segment; null sinon.
     */
    private static Journey buildJourney(Profile profile, int depStationId, int depTime, int arrTime,
                                        Connections connections, Trips trips) {

        TimeTable tt = profile.timeTable();
        List<Journey.Leg> legs = new ArrayList<>();
        LocalDate date = profile.date();

        int currentStop = depStationId;
        int currentTime = depTime;

        while (currentTime < arrTime) {
            ParetoFront pf = profile.forStation(currentStop);
            long candidate = findNextCriteria(pf, currentTime, arrTime);

            if (candidate == -1)
                break;

            int candidateConnId = connectionId(candidate);
            int candidateDepTime = connections.depMins(candidateConnId);
            int candidateBoardingStation = tt.stationId(connections.depStopId(candidateConnId));
            int footLegToTime;
            boolean isTransfer = !legs.isEmpty() && (currentStop == candidateBoardingStation);

            if (isTransfer) {
                long earliestCandidate = findEarliestCriteria(pf, currentTime);
                if (earliestCandidate != -1) {
                    int earliestDepTime = PackedCriteria.depMins(earliestCandidate);
                    footLegToTime = Math.min(earliestDepTime, candidateDepTime);
                } else {
                    footLegToTime = candidateDepTime;
                }
            } else {
                footLegToTime = candidateDepTime;
            }

            try {
                if (legs.isEmpty()) {
                    if (currentStop != candidateBoardingStation) {
                        addFootLeg(legs, tt, date, currentStop, currentTime, candidateBoardingStation, footLegToTime);
                    }
                } else {
                    addFootLeg(legs, tt, date, currentStop, currentTime, candidateBoardingStation, footLegToTime);
                }
            } catch (IllegalArgumentException e) {
                continue;
            }

            currentStop = candidateBoardingStation;
            currentTime = candidateDepTime;

            int tripId = connections.tripId(candidateConnId);
            Stop depStop = createStop(tt, connections.depStopId(candidateConnId));

            int intermediateCount = numberOfIntermediateStops(candidate);
            List<Journey.Leg.IntermediateStop> intermediateStops = new ArrayList<>();
            int currentConnId = candidateConnId;

            for (int i = 0; i < intermediateCount; i++) {
                int arrivalConnId = currentConnId;
                int departureConnId = connections.nextConnectionId(currentConnId);

                int intermediateStopId = connections.arrStopId(arrivalConnId);
                int arrivalMinutes = connections.arrMins(arrivalConnId);
                int departureMinutes = connections.depMins(departureConnId);

                if (departureMinutes < arrivalMinutes) {
                    departureMinutes = arrivalMinutes;
                }

                Stop stop = createStop(tt, intermediateStopId);
                LocalDateTime stopArrTime = minutesToLocalDateTime(arrivalMinutes, date);
                LocalDateTime stopDepTime = minutesToLocalDateTime(departureMinutes, date);

                intermediateStops.add(new Journey.Leg.IntermediateStop(stop, stopArrTime, stopDepTime));
                currentConnId = departureConnId;
            }

            int finalConnId = currentConnId;

            int transportArrTime = connections.arrMins(finalConnId);
            int transportArrivalStation = tt.stationId(connections.arrStopId(finalConnId));
            Stop arrStop = createStop(tt, connections.arrStopId(finalConnId));
            String routeName = tt.routes().name(trips.routeId(tripId));
            Vehicle routeVehicle = tt.routes().vehicle(trips.routeId(tripId));

            Journey.Leg.Transport transportLeg = new Journey.Leg.Transport(
                    depStop,
                    minutesToLocalDateTime(currentTime, date),
                    arrStop,
                    minutesToLocalDateTime(transportArrTime, date),
                    intermediateStops,
                    routeVehicle,
                    routeName,
                    trips.destination(tripId)
            );
            legs.add(transportLeg);

            currentStop = transportArrivalStation;
            currentTime = transportArrTime;
        }

        try {
            if (currentStop != profile.arrStationId() && currentTime < arrTime) {
                addFootLeg(legs, tt, date, currentStop, currentTime, profile.arrStationId(), arrTime);
            }
            return legs.isEmpty() ? null : new Journey(legs);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Ajoute un segment à pied entre deux arrêts à la liste des segments de trajet.
     *
     * @param legs       la liste des segments de trajet
     * @param tt         l'horaire
     * @param date       la date du voyage
     * @param fromStopId identifiant de la station de départ du segment à pied
     * @param fromTime   heure de départ (en minutes depuis minuit)
     * @param toStopId   identifiant de la station d'arrivée du segment à pied
     * @param toTime     heure d'arrivée (en minutes depuis minuit)
     */
    private static void addFootLeg(List<Journey.Leg> legs, TimeTable tt, LocalDate date,
                                   int fromStopId, int fromTime, int toStopId, int toTime) {

        Transfers transfers = tt.transfers();
        int fromStationId = tt.stationId(fromStopId);
        int toStationId = tt.stationId(toStopId);

        int range = transfers.arrivingAt(toStationId);
        boolean walkingPossible = false;
        int walkingTime = 0;

        for (int t = PackedRange.startInclusive(range), end = PackedRange.endExclusive(range); t < end; t++) {
            if (transfers.depStationId(t) == fromStationId) {
                walkingPossible = true;
                walkingTime = transfers.minutes(t);
                break;
            }
        }

        if (!walkingPossible) {
            throw new IllegalArgumentException("Walking between stations " + fromStationId + " and " + toStationId + " is not possible");
        }

        Stop fromStop = createStop(tt, fromStopId);
        Stop toStop = createStop(tt, toStopId);
        Journey.Leg.Foot footLeg = new Journey.Leg.Foot(
                fromStop,
                minutesToLocalDateTime(fromTime, date),
                toStop,
                minutesToLocalDateTime(fromTime + walkingTime, date)
        );
        legs.add(footLeg);
    }

    /**
     * Crée une instance Stop à partir du nom, des coordonnées de la station (via l'identifiant station)
     * et des informations de quai (via stopId).
     *
     * @param tt     le tableau des horaires
     * @param stopId l'identifiant de l'arrêt
     * @return une instance de Stop
     */
    private static Stop createStop(TimeTable tt, int stopId) {
        int stationId = tt.stationId(stopId);
        return new Stop(
                tt.stations().name(stationId),
                tt.platformName(stopId),
                tt.stations().longitude(stationId),
                tt.stations().latitude(stationId)
        );
    }

    /**
     * Convertit des minutes (depuis minuit) en un LocalDateTime à la date spécifiée.
     *
     * @param minutes les minutes depuis minuit
     * @param date    la date du voyage
     */
    private static LocalDateTime minutesToLocalDateTime(int minutes, LocalDate date) {
        return date.atStartOfDay().plusMinutes(minutes);
    }

    /**
     * Extrait l'identifiant de correspondance à partir des critères donnés.
     *
     * @param criteria les critères donnés
     */
    private static int connectionId(long criteria) {
        return Bits32_24_8.unpack24(PackedCriteria.payload(criteria));
    }

    /**
     * Renvoie le nombre d'arrêts intermédiaires à partir des critères donnés.
     *
     * @param criteria les critères donnés
     */
    private static int numberOfIntermediateStops(long criteria) {
        return Bits32_24_8.unpack8(PackedCriteria.payload(criteria));
    }

    /**
     * Recherche dans le Pareto front le prochain candidat avec une heure de départ
     * supérieure ou égale à currentTime et une heure d'arrivée inférieure ou égale à targetArrTime.
     * En cas d'égalité des heures de départ, privilégie celui avec le moins de changements.
     *
     * @param pf            le Pareto front pour une station donnée
     * @param currentTime   l'heure de départ actuelle (en minutes)
     * @param targetArrTime l'heure d'arrivée cible globale (en minutes)
     * @return les critères sélectionnés ou -1 si aucun n'est trouvé.
     */
    private static long findNextCriteria(ParetoFront pf, int currentTime, int targetArrTime) {
        long[] bestCriteria = {-1};
        int[] bestDepTime = {Integer.MAX_VALUE};
        int[] bestChanges = {Integer.MAX_VALUE};

        pf.forEach(criteria -> {
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            int changes = PackedCriteria.changes(criteria);

            if (depTime >= currentTime && arrTime <= targetArrTime) {
                // Si on trouve un départ plus tôt, on le prend quoi qu'il arrive
                if (depTime < bestDepTime[0]) {
                    bestDepTime[0] = depTime;
                    bestChanges[0] = changes;
                    bestCriteria[0] = criteria;
                }
                // Si même heure de départ, on prend celui avec le moins de changements
                else if (depTime == bestDepTime[0] && changes < bestChanges[0]) {
                    bestChanges[0] = changes;
                    bestCriteria[0] = criteria;
                }
            }
        });
        return bestCriteria[0];
    }

    /**
     * Recherche les critères correspondant à l'heure de départ la plus proche et supérieure ou égale à currentTime.
     * En cas d'égalité des heures de départ, privilégie celui avec le moins de changements.
     *
     * @param pf          le Pareto front pour une station donnée
     * @param currentTime l'heure de départ actuelle (en minutes)
     * @return les critères sélectionnés ou -1 si aucun n'est trouvé.
     */
    private static long findEarliestCriteria(ParetoFront pf, int currentTime) {
        long[] bestCriteria = {-1};
        int[] bestDepTime = {Integer.MAX_VALUE};
        int[] bestChanges = {Integer.MAX_VALUE};

        pf.forEach(criteria -> {
            int depTime = PackedCriteria.depMins(criteria);
            int changes = PackedCriteria.changes(criteria);

            if (depTime >= currentTime) {
                // Si on trouve un départ plus tôt, on le prend quoi qu'il arrive
                if (depTime < bestDepTime[0]) {
                    bestDepTime[0] = depTime;
                    bestChanges[0] = changes;
                    bestCriteria[0] = criteria;
                }
                // Si même heure de départ, on prend celui avec le moins de changements
                else if (depTime == bestDepTime[0] && changes < bestChanges[0]) {
                    bestChanges[0] = changes;
                    bestCriteria[0] = criteria;
                }
            }
        });
        return bestCriteria[0];
    }

}


