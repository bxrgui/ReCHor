package ch.epfl.rechor.journey;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.IntermediateStop;
import ch.epfl.rechor.timetable.Connections;
import ch.epfl.rechor.timetable.Platforms;
import ch.epfl.rechor.timetable.Routes;
import ch.epfl.rechor.timetable.Stations;
import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.Transfers;
import ch.epfl.rechor.timetable.Trips;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class JourneyExtractor {
    private JourneyExtractor(){}

    private ArrayList<Journey> list = new ArrayList<>();

    /*
     * profile contient toute les frontières pareto pour arriver à une gare voulue dans son constructeur
     * donc il suffit de regarder la gare de départ pour trouver notre itinéraire A -> E 
     */
    public List<Journey> journeys(Profile profile, int depStationId){

        ParetoFront pf = profile.forStation(depStationId);

        int arrStationId = profile.arrStationId();

        Connections connections = profile.connections();
        Trips trips = profile.trips();
        TimeTable timeTable = profile.timeTable();
        Transfers transfers = timeTable.transfers();
        Platforms platforms = timeTable.platforms();
        Routes routes = timeTable.routes();
        Stations stations = timeTable.stations();


        //TODO: voir si on va avoir besoin de tout se qui est Trips Transfers Routes Platforms ect... et voir comment ils s'utilise
        //TODO: J'imagine qu'ils s'utilisent pour initialiser une instance de Leg mais à voir

        pf.forEach((long criteria) -> {
            ArrayList<Leg> legs = new ArrayList<>();
            List<IntermediateStop> intermediateStops = new ArrayList<>();
            
            //TODO: voir la difference entre depMins et dep Time ainsi que arrTime et arrMins
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            int change = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);

            int connectionId  = PackedRange.startInclusive(payload);
            int intermediateStopsCount  = PackedRange.length(payload);

            int depStopId = profile.connections().depStopId(connectionId); // par exemple Ecublens VD, EPFL
            int depMins = profile.connections().depMins(connectionId); // par exemple 15h55
            
            int arrStopId = profile.connections().arrStopId(connectionId); // par exemple Ecublens VD, Bassenges
            int arrMins = profile.connections().arrMins(connectionId); // par exemple 15h56 

            int tripId = profile.connections().tripId(connectionId); // id de la course utile pour savoir si on change de course (par exemple on sort de la course du m1)
            int tripPos = profile.connections().tripPos(connectionId); // position dans la course TODO: a voir à quoi ca sert

            // on itère pour skip le nombre de fois qu'il y a d'arrêts intermédiaires (dans l'exemple ca serai 4 fois)
            int nextConnectionId = profile.connections().nextConnectionId(connectionId);
            for (int i = 0; i < intermediateStopsCount; i++) {  
                nextConnectionId = profile.connections().nextConnectionId(nextConnectionId);

                //TODO: verifier la fiabilité du bloc
                ParetoFront next_profile = profile.forStation(nextConnectionId);
                long tuple = next_profile.get(arrTime, change);

                int NextDepTime = PackedCriteria.depMins(tuple);
                int NextArrTime = PackedCriteria.arrMins(tuple);

                Stop nextDepStop = new Stop(stations.name(nextConnectionId), platforms.name(nextConnectionId), stations.longitude(nextConnectionId), stations.latitude(nextConnectionId));
                LocalDateTime LocalNextDepTime = profile.date().atStartOfDay().plusMinutes(NextDepTime);
                LocalDateTime LocalNextArrTime = profile.date().atStartOfDay().plusMinutes(NextArrTime);
                intermediateStops.add(new IntermediateStop(nextDepStop, LocalNextArrTime, LocalNextDepTime));
            }
            


            // TODO: ajouter à legs une étape INITIAL à pied si besoin
            if (tripId != profile.connections().tripPos(nextConnectionId)){
                // ajoute à legs une étape à pied si on doit aller dans une autre gare
            }
            

            //TODO: voir si tripId est la bonne utilisation 
            //-------------------------------------------[Bloc qui ajout une itinériare]----------------------------------------------------------------
            Stop depStop = new Stop(stations.name(depStopId), platforms.name(depStopId), stations.longitude(depStopId), stations.latitude(depStopId));
            LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(depMins);
            Stop arrStop = new Stop(stations.name(arrStopId), platforms.name(arrStopId), stations.longitude(arrStopId), stations.latitude(arrStopId));
            LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);
            Vehicle vehicle = routes.vehicle(tripId);
            String route = routes.name(tripId);
            String destination = trips.destination(tripId);

            Leg transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
            legs.add(transport);
            //--------------------------------------------------------------------------------------------------------------------------------------------

            // refaire le même processus pour chaque changement
            while (change > 0){
                change--;
                connectionId = nextConnectionId;
                Stop FootDepStop = arrStop;
                LocalDateTime FootLocalDepTime = LocalArrTime;
                
                //-------------------------------------[Bloc pour mettre à jours les information depuis la nouvelle gare]---------------------------------------
                /*
                 * dans la frontière pareto du profile de la gare suivante on cherche le tuple qui correspond 
                 * avec le changement et l'heure d'arrivé
                 */
                ParetoFront actual_profile = profile.forStation(connectionId);
                long tuple = actual_profile.get(arrTime, change); // peut lancer une excepetion

                // On recommence le processuse avec cette fois un tuple depuis cette gare là
                payload = PackedCriteria.payload(tuple);
                connectionId  = PackedRange.startInclusive(payload);
                intermediateStopsCount  = PackedRange.length(payload);

                // on reprend les informations nécessaire avec 
                depStopId = profile.connections().depStopId(connectionId);
                depMins = profile.connections().depMins(connectionId); 
                arrStopId = profile.connections().arrStopId(connectionId); 
                arrMins = profile.connections().arrMins(connectionId); 
                tripId = profile.connections().tripId(connectionId); 
                tripPos = profile.connections().tripPos(connectionId); 
                //--------------------------------------------------------------------------------------------------------------------------------------------

                


                for (int i = 0; i < intermediateStopsCount; i++) {  
                    nextConnectionId = profile.connections().nextConnectionId(nextConnectionId);

                    // TODO: ajouter le reste ...
                }

                //-------------------------------------[Bloc qui ajout un itinériare à pied et en Vehicule]----------------------------------------------------
                depStop = new Stop(stations.name(depStopId), platforms.name(depStopId), stations.longitude(depStopId), stations.latitude(depStopId));
                LocalDepTime = profile.date().atStartOfDay().plusMinutes(depTime);
                arrStop = new Stop(stations.name(arrStopId), platforms.name(arrStopId), stations.longitude(arrStopId), stations.latitude(arrStopId));
                LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrTime);
                vehicle = routes.vehicle(tripId);
                route = routes.name(tripId);
                destination = trips.destination(tripId);

                // on ajoute les PIED !
                Stop FootArrStop = depStop;
                LocalDateTime FootLocalArrTime = LocalDepTime;
                Leg PIED = new Leg.Foot(FootDepStop, FootLocalDepTime, FootArrStop, FootLocalArrTime);
                legs.add(PIED);

                // ajouter à legs la nouvel étape de depStopId -> arrStopId
                transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
                legs.add(transport);
                //--------------------------------------------------------------------------------------------------------------------------------------------
            }

            // TODO: ajouter à legs une étape FINAL à pied si besoin
            if (tripId != profile.connections().tripPos(nextConnectionId)){
                // ajoute à legs une étape à pied si on doit aller dans une autre gare
            }

            Journey journey = new Journey(legs);
            list.add(journey);
        });

        list.sort(Comparator
                    .comparing(Journey::depTime)
                    .thenComparing(Journey::arrTime));

        return list;
    }
}


