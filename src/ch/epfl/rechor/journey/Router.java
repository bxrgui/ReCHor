package ch.epfl.rechor.journey;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Transfers;

import java.time.LocalDate;
import java.util.concurrent.*;

/**
 * Version optimisée de Router utilisant parallélisation et structures concurrentes
 * pour accélérer l'algorithme CSA (Connection Scan Algorithm).
 */
public class Router {
    private final TimeTable timetable;
    private final Transfers moves;

    public Router(TimeTable timetable) {
        this.timetable = timetable;
        this.moves = timetable.transfers();
    }

    public Profile profile(LocalDate departureDate, int arrStationId) {
        Connections links = timetable.connectionsFor(departureDate);
        int max = links.size();
        Profile.Builder globalBuilder = new Profile.Builder(timetable, departureDate, arrStationId);

        // Concurrent maps for thread-safe accumulation
        ConcurrentMap<Integer, ParetoFront.Builder> stationMap = new ConcurrentHashMap<>();
        ConcurrentMap<Integer, ParetoFront.Builder> tripMap = new ConcurrentHashMap<>();

        int numThreads = Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        int chunk = (max + numThreads - 1) / numThreads;
        CountDownLatch latch = new CountDownLatch(numThreads);

        for (int t = 0; t < numThreads; t++) {
            final int start = t * chunk;
            final int end = Math.min(start + chunk, max);

            executor.submit(() -> {
                Profile.Builder localProf = new Profile.Builder(timetable, departureDate, arrStationId);
                ConcurrentMap<Integer, ParetoFront.Builder> localStation = new ConcurrentHashMap<>();
                ConcurrentMap<Integer, ParetoFront.Builder> localTrip = new ConcurrentHashMap<>();

                for (int id = start; id < end; id++) {
                    ParetoFront.Builder frontier = new ParetoFront.Builder();

                    int arrStopStation = timetable.stationId(links.arrStopId(id));
                    int depStopStation = timetable.stationId(links.depStopId(id));

                    // 1) marche vers la destination
                    int rangeToDest = moves.arrivingAt(arrStationId);
                    for (int r = PackedRange.startInclusive(rangeToDest), re = PackedRange.endExclusive(rangeToDest); r < re; r++) {
                        if (moves.depStationId(r) == arrStopStation) {
                            frontier.add(links.arrMins(id) + moves.minutes(r), 0,
                                    Bits32_24_8.pack(id, 0));
                            break;
                        }
                    }

                    // 2) même trip
                    ParetoFront.Builder same = localTrip.get(links.tripId(id));
                    if (same != null) frontier.addAll(same);

                    // 3) changement au station
                    ParetoFront.Builder atStat = localStation.get(arrStopStation);
                    if (atStat != null) {
                        int arrTime = links.arrMins(id);
                        int finalId = id;
                        atStat.forEach(tuple -> {
                            if (PackedCriteria.depMins(tuple) >= arrTime) {
                                frontier.add(PackedCriteria.arrMins(tuple),
                                        PackedCriteria.changes(tuple) + 1,
                                        Bits32_24_8.pack(finalId, 0));
                            }
                        });
                    }

                    // enregistrer sur trip local
                    localTrip.merge(links.tripId(id), frontier,
                            (oldF, newF) -> {
                                oldF.addAll(newF);
                                return oldF;
                            });

                    // propager vers gares amont local
                    int rangeToDep = moves.arrivingAt(depStopStation);
                    for (int r = PackedRange.startInclusive(rangeToDep), re = PackedRange.endExclusive(rangeToDep); r < re; r++) {
                        int origin = moves.depStationId(r);
                        int newDep = links.depMins(id) - moves.minutes(r);

                        int finalId1 = id;
                        frontier.forEach(tuple -> {
                            int lastCnx = Bits32_24_8.unpack24(PackedCriteria.payload(tuple));
                            int hops = links.tripPos(lastCnx) - links.tripPos(finalId1);
                            int packed = Bits32_24_8.pack(finalId1, hops);
                            long upd = PackedCriteria.withDepMins(
                                    PackedCriteria.withPayload(tuple, packed), newDep);

                            localStation.compute(origin, (k, builder) -> {
                                if (builder == null) builder = new ParetoFront.Builder();
                                builder.add(upd);
                                return builder;
                            });
                        });
                    }
                }
                // fusion locale vers global
                localStation.forEach((k, v) -> stationMap.merge(k, v,
                        (oldV, newV) -> {
                            oldV.addAll(newV);
                            return oldV;
                        }));
                localTrip.forEach((k, v) -> tripMap.merge(k, v,
                        (oldV, newV) -> {
                            oldV.addAll(newV);
                            return oldV;
                        }));
                latch.countDown();
            });
        }
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdown();
        }

        // construction finale du Profile
        stationMap.forEach(globalBuilder::setForStation);
        tripMap.forEach(globalBuilder::setForTrip);

        return globalBuilder.build();
    }
}
