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
        Connections connections = profile.connections();
        Trips trips = profile.trips();

        profile.forStation(depStationId).forEach(criteria ->
                journeys.add(buildJourney(profile, depStationId, criteria, connections, trips)));

        journeys.sort(Comparator.comparing(Journey::depTime)
                .thenComparing(Journey::arrTime));
        return journeys;
    }

    /**
     * Reconstruit le voyage correspondant à un tuple de la frontière de Pareto de la gare de départ.
     * <p>
     * La charge utile du tuple désigne la première liaison à prendre et le nombre d'arrêts à laisser
     * passer. À chaque descente de véhicule, la suite du voyage est donnée par le tuple de la gare
     * atteinte ayant la même heure d'arrivée finale et un changement de moins. Suivre ces deux
     * critères (et pas seulement l'heure d'arrivée) garantit que le voyage obtenu est bien celui
     * que le tuple de départ décrit.
     *
     * @param profile       le profil de voyage
     * @param depStationId  l'identifiant de la station de départ
     * @param firstCriteria le tuple de la frontière de la gare de départ à reconstruire
     * @param connections   les liaisons du jour
     * @param trips         les courses du jour
     * @return le voyage correspondant
     */
    private static Journey buildJourney(Profile profile, int depStationId, long firstCriteria,
                                        Connections connections, Trips trips) {

        TimeTable tt = profile.timeTable();
        LocalDate date = profile.date();
        List<Journey.Leg> legs = new ArrayList<>();

        int arrTime = PackedCriteria.arrMins(firstCriteria);
        int remainingChanges = PackedCriteria.changes(firstCriteria);

        long criteria = firstCriteria;
        int currentStation = depStationId;
        int currentStop = depStationId;
        int currentTime = PackedCriteria.depMins(firstCriteria);

        while (true) {
            int connectionId = connectionId(criteria);
            int depStopId = connections.depStopId(connectionId);
            int boardingStation = tt.stationId(depStopId);

            // Une étape à pied sépare toujours deux véhicules, même au sein d'une gare ;
            // au départ, elle n'existe que si l'on embarque dans une autre gare.
            if (!legs.isEmpty() || currentStation != boardingStation)
                addFootLeg(legs, tt, date, currentStop, currentTime, depStopId);

            Journey.Leg.Transport transport = transportLeg(tt, date, connections, trips,
                    connectionId, numberOfIntermediateStops(criteria));
            legs.add(transport);

            int lastConnectionId = connectionId;
            for (int i = 0; i < numberOfIntermediateStops(criteria); i++)
                lastConnectionId = connections.nextConnectionId(lastConnectionId);
            currentStop = connections.arrStopId(lastConnectionId);
            currentStation = tt.stationId(currentStop);
            currentTime = connections.arrMins(lastConnectionId);

            if (remainingChanges == 0) break;
            remainingChanges--;
            criteria = profile.forStation(currentStation).get(arrTime, remainingChanges);
        }

        if (currentStation != profile.arrStationId())
            addFootLeg(legs, tt, date, currentStop, currentTime, profile.arrStationId());

        return new Journey(legs);
    }

    /**
     * Construit l'étape en véhicule commençant par la liaison donnée.
     *
     * @param tt                l'horaire
     * @param date              la date du voyage
     * @param connections       les liaisons du jour
     * @param trips             les courses du jour
     * @param firstConnectionId la première liaison de l'étape
     * @param stopsToSkip       le nombre d'arrêts à laisser passer avant de descendre
     * @return l'étape en véhicule
     */
    private static Journey.Leg.Transport transportLeg(TimeTable tt, LocalDate date,
                                                      Connections connections, Trips trips,
                                                      int firstConnectionId, int stopsToSkip) {
        List<Journey.Leg.IntermediateStop> intermediateStops = new ArrayList<>();
        int connectionId = firstConnectionId;

        for (int i = 0; i < stopsToSkip; i++) {
            int nextConnectionId = connections.nextConnectionId(connectionId);
            int arrival = connections.arrMins(connectionId);
            int departure = Math.max(arrival, connections.depMins(nextConnectionId));

            intermediateStops.add(new Journey.Leg.IntermediateStop(
                    createStop(tt, connections.arrStopId(connectionId)),
                    minutesToLocalDateTime(arrival, date),
                    minutesToLocalDateTime(departure, date)));
            connectionId = nextConnectionId;
        }

        int tripId = connections.tripId(firstConnectionId);
        int routeId = trips.routeId(tripId);
        return new Journey.Leg.Transport(
                createStop(tt, connections.depStopId(firstConnectionId)),
                minutesToLocalDateTime(connections.depMins(firstConnectionId), date),
                createStop(tt, connections.arrStopId(connectionId)),
                minutesToLocalDateTime(connections.arrMins(connectionId), date),
                intermediateStops,
                tt.routes().vehicle(routeId),
                tt.routes().name(routeId),
                trips.destination(tripId));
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
     */
    private static void addFootLeg(List<Journey.Leg> legs, TimeTable tt, LocalDate date,
                                   int fromStopId, int fromTime, int toStopId) {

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
}
