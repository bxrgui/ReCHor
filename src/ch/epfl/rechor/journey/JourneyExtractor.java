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

    /*
     * profile contient toute les frontières pareto pour arriver à une gare voulue dans son constructeur
     * donc il suffit de regarder la gare de départ pour trouver notre itinéraire A -> E 
     */
    public List<Journey> journeys(Profile profile, int depStationId){

        ParetoFront pf = profile.forStation(depStationId);

        Connections connections = profile.connections();
        Trips trips = profile.trips();
        TimeTable timeTable = profile.timeTable();
        int arrStationId = profile.arrStationId();


        pf.forEach((long criteria) -> {
            ArrayList<Leg> legs = new ArrayList<>();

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
            // y a -1 car on fait déja une fois le nextConnectionId avant l'itération
            int nextConnectionId = profile.connections().nextConnectionId(connectionId);
            for (int i = 0; i < intermediateStopsCount-1; i++) {  
                nextConnectionId = profile.connections().nextConnectionId(connectionId);
            }
            
            // TODO: ajouter à legs une étape INITIAL à pied si besoin

            if (tripId != profile.connections().tripPos(nextConnectionId)){
                // ajoute à legs une étape à pied si on doit aller dans une autre gare
            }
            

            //TODO: ajouter à legs la première étape de depStopId -> arrStopId

            // refaire le même processus pour chaque changement
            while (change > 0){
                change--;
                connectionId = nextConnectionId;
                // TODO: ajouter une étape à pied entre chaque étape (demander se qu'il se passe si dans même gare ou un truc dans le genre)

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

                for (int i = 0; i < intermediateStopsCount; i++) {  
                    nextConnectionId = profile.connections().nextConnectionId(nextConnectionId);
                }

                //TODO: ajouter à legs la nouvel étape de depStopId -> arrStopId
            }

            // TODO: ajouter à legs une étape FINAL à pied si besoin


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


