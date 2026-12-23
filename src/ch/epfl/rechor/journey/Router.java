package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Transfers;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Implémente l'algorithme CSA (Connection Scan Algorithm) pour la recherche de voyages optimaux.
 * Cette classe permet de calculer un profil contenant toutes les frontières de Pareto
 * des voyages optimaux menant à une gare d'arrivée donnée, à une date donnée.
 *
 * @author Anas Bergui
 */
public record Router(TimeTable timetable) {
    private static final int UNREACHABLE = -1;

    /**
     * Calcule un profil contenant les voyages optimaux menant à la gare d'arrivée donnée,
     * à la date donnée.
     *
     * @param departureDate la date du voyage
     * @param arrStationId  l'identifiant de la gare d'arrivée
     * @return le profil contenant les voyages optimaux
     */
    public Profile profile(LocalDate departureDate, int arrStationId) {

        Profile.Builder prof = new Profile.Builder(timetable, departureDate, arrStationId);
        Connections links = timetable.connectionsFor(departureDate);
        Transfers moves = timetable.transfers();
        int[] walkToDestination = walkingMinutesTo(arrStationId);

        // Les liaisons sont triées par heure de départ décroissante.
        for (int id = 0, max = links.size(); id < max; ++id) {

            /*  ------------  Préparation de la nouvelle frontière  ------------ */
            ParetoFront.Builder frontier = new ParetoFront.Builder();

            int arrStopStation = timetable.stationId(links.arrStopId(id));
            int depStopStation = timetable.stationId(links.depStopId(id));

            /*  1)Marcher de l'arrivée de la connexion jusqu'à la destination  */
            int walkTime = walkToDestination[arrStopStation];
            if (walkTime != UNREACHABLE)
                frontier.add(links.arrMins(id) + walkTime,       // heure d'arrivée finale
                        0,                                          // 0 changement supplémentaire
                        Bits32_24_8.pack(id, 0));                   // payload

            /*  2)Poursuivre dans le même véhicule (même trip)                 */
            ParetoFront.Builder onSameTrip = prof.forTrip(links.tripId(id));
            if (onSameTrip != null) frontier.addAll(onSameTrip);

            /*  3)Changement de véhicule à la gare d'arrivée                   */
            ParetoFront.Builder atStation = prof.forStation(arrStopStation);
            if (atStation != null) {
                final int arrTime = links.arrMins(id);
                int finalId = id;
                atStation.forEach(tuple -> {
                    if (PackedCriteria.depMins(tuple) >= arrTime) {
                        frontier.add(PackedCriteria.arrMins(tuple),
                                PackedCriteria.changes(tuple) + 1,
                                Bits32_24_8.pack(finalId, 0));
                    }
                });
            }

            // Cette liaison ne mène pas à la destination : rien à propager.
            if (frontier.isEmpty()) continue;

            /*  --------  Enregistrement sur le trip courant  -------- */
            ParetoFront.Builder tripHolder = prof.forTrip(links.tripId(id));
            if (tripHolder == null) {
                prof.setForTrip(links.tripId(id), frontier);
            } else {
                tripHolder.addAll(frontier);
            }

            /*  --------  Propagation vers les gares en amont  -------- */
            int rangeToDep = moves.arrivingAt(depStopStation);
            for (int t = PackedRange.startInclusive(rangeToDep),
                 end = PackedRange.endExclusive(rangeToDep);
                 t < end; ++t) {

                int originStation = moves.depStationId(t);
                int newDepMin = links.depMins(id) - moves.minutes(t);

                int finalId1 = id;
                frontier.forEach(tuple -> {
                    int lastCnx = Bits32_24_8.unpack24(PackedCriteria.payload(tuple));
                    int hops = links.tripPos(lastCnx) - links.tripPos(finalId1);
                    int newData = Bits32_24_8.pack(finalId1, hops);

                    long updated = PackedCriteria.withDepMins(
                            PackedCriteria.withPayload(tuple, newData),
                            newDepMin);

                    ParetoFront.Builder originFront = prof.forStation(originStation);
                    if (originFront == null) {
                        prof.setForStation(originStation,
                                new ParetoFront.Builder().add(updated));
                    } else {
                        originFront.add(updated);
                    }
                });
            }
        }
        return prof.build();
    }

    /**
     * Calcule une fois pour toutes la durée de marche de chaque gare vers la destination, plutôt
     * que de parcourir la liste des changements à chaque liaison (il y en a ~2,7 millions par jour).
     *
     * @param arrStationId l'identifiant de la gare d'arrivée
     * @return un tableau indexé par gare, contenant {@link #UNREACHABLE} si la marche est impossible
     */
    private int[] walkingMinutesTo(int arrStationId) {
        Transfers transfers = timetable.transfers();
        int[] minutes = new int[timetable.stations().size()];
        Arrays.fill(minutes, UNREACHABLE);

        int range = transfers.arrivingAt(arrStationId);
        for (int t = PackedRange.startInclusive(range); t < PackedRange.endExclusive(range); ++t)
            minutes[transfers.depStationId(t)] = transfers.minutes(t);
        return minutes;
    }
}
