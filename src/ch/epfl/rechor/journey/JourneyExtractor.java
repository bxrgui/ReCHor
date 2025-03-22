package ch.epfl.rechor.journey;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.IntermediateStop;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Trips;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class JourneyExtractor {
    private JourneyExtractor(){}

    private ArrayList<Journey> list = new ArrayList<>();

    public List<Journey> journeys(Profile profile, int depStationId){

        ParetoFront pf = profile.forStation(depStationId);

        Connections connections = profile.connections();
        Trips trips = profile.trips();
        TimeTable timeTable = profile.timeTable();


        pf.forEach((long criteria) -> {
            ArrayList<Leg> legs = new ArrayList<>();

            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            int change = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);

            int connectionId  = PackedRange.startInclusive(payload);
            int intermediateStopsCount  = PackedRange.length(payload);



            String destination = trips.destination(connectionId);
            String route = timeTable.routes().name(connectionId);
            Vehicle vehicle = timeTable.routes().vehicle(connectionId);
            
            List<IntermediateStop> intermediateStops = new ArrayList<>();

            Stop arrStop = new Stop(destination, route, criteria, depStationId);
            Stop depStop = new Stop(destination, route, criteria, depStationId);


            Leg leg1 = new Leg.Foot(depStop, depTime, arrStop, arrTime);
            Leg leg2 = new Leg.Transport(depStop, depTime, arrStop, arrTime, intermediateStops, vehicle, route, destination);
            Leg leg3 = new Leg.IntermediateStop(stop, arrTime, depTime);

            Journey journey = new Journey(legs);
            list.add(journey);
        });

        list.sort(Comparator
                    .comparing(Journey::depTime)
                    .thenComparing(Journey::arrTime));

        return list;
    }
}
