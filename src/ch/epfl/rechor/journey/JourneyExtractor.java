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



    /*
     * profile contient toute les frontières pareto pour arriver à une gare voulue dans son constructeur
     * donc il suffit de regarder la gare de départ pour trouver notre itinéraire A -> E
     * 
     * 1. d'abord verifier si une étape à pied initial est requis
     * 2. faire la première liaisons entre la gare de départ et la suivante
     * 3. continuer le processus pour chaque changement dans le trajet en alternant avec une étape à pied
     * 4. ajouter une étape à pied final si besoin 
     */
    public static List<Journey> journeys(Profile profile, int depStationId){
        ArrayList<Journey> list = new ArrayList<>();

        // Utilisation des différentes class pour crée un iténéraire
        ParetoFront pf = profile.forStation(depStationId);

        int arrStationId = profile.arrStationId();

        Connections connections = profile.connections(); 
        Trips trips = profile.trips();
        TimeTable timeTable = profile.timeTable();
        Transfers transfers = timeTable.transfers(); 
        Platforms platforms = timeTable.platforms();
        Routes routes = timeTable.routes();
        Stations stations = timeTable.stations();

        // parcourir tout les tuples du profile de la gare d'arrivée pour faire les différents iténéraires
        pf.forEach((long criteria) -> {
            ArrayList<Leg> legs = new ArrayList<>();
            List<IntermediateStop> intermediateStops = new ArrayList<>();
            
            // par exemple on utilise le tuple (15h55, 17h57, 3) qui indique qu'on part d'ici à 15h55 et arrive à la gare finale à 17h57 en 3 changements
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            int change = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);

            // information pour la liaison notament la prochainne liaison (id de Ecublens VD, Bassenges) et le nombre d'arrets intermediaires (4 dans l'exemple)
            int connectionId  = PackedRange.startInclusive(payload);
            int intermediateStopsCount  = PackedRange.length(payload);

            // la première liaison : 15h55 Ecublens VD, EPFL -> 15h56 Ecublens VD, Bassenges
            int depStopId = profile.connections().depStopId(connectionId); // par exemple Ecublens VD, EPFL
            int depMins = profile.connections().depMins(connectionId); // par exemple 15h55
            int arrStopId = profile.connections().arrStopId(connectionId); // par exemple Ecublens VD, Bassenges
            int arrMins = profile.connections().arrMins(connectionId); // par exemple 15h56 

            int tripId = profile.connections().tripId(connectionId); // id de la course 
            int tripPos = profile.connections().tripPos(connectionId); // position dans la course

            System.out.println(criteria);
            System.out.println(stations.name(depStationId));
            System.out.println(stations.name(platforms.stationId(timeTable.stationId(arrStopId)))); // devrait sortir Bassenger


            /*ignoré la suite pour l'instant */
            
            System.out.println("Initialisation d'une étape à pied Initial");
            // On ajoute une étape à pied pour le début dans le cas ou il y a besoin
            // TODO peut étre utilisation de isTransfer() de leg
            /* 
            if (depStationId != depStopId){ 

                Stop FootDepStop = new Stop(stations.name(depStationId), platforms.name(depStationId), stations.longitude(depStationId), stations.latitude(depStationId)); 
                
                Stop FootArrStop;
                if (timeTable.isStationId(depStopId)){
                    FootArrStop = new Stop(stations.name(depStopId), null, stations.longitude(depStopId), stations.latitude(depStopId)); 
                }
                else{
                    int stationId = platforms.stationId(depStopId);
                    FootArrStop = new Stop(stations.name(stationId), platforms.name(depStopId), stations.longitude(stationId), stations.latitude(stationId)); 
                }
                

                int walkingMinutes = transfers.minutesBetween(timeTable.stationId(arrStopId), timeTable.stationId(depStopId)); // Durée à pied
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(depTime);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                Leg InitialFoot = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(InitialFoot);
            }*/

            /*
             * on itère pour skip le nombre de fois qu'il y a d'arrêts intermédiaires (dans l'exemple ca serai 4 fois)
             * en faisant ca on devrai arrivé à 16h01 à Renens VD, gare
             */
            // et permet de faire la list des arrêts intermédiaires en itérant les liaisons
            
            for (int i = 0; i < intermediateStopsCount; i++) {  
                System.out.println("Debut des iteration des liaisons intermediaire : " + i);
                // Passer à la liaison suivante
                connectionId = profile.connections().nextConnectionId(connectionId);

                // Obtenir les informations sur la liaison depuis l'interface Connections
                int _depStopId = connections.depStopId(connectionId);
                int _depMins = connections.depMins(connectionId);
                
                arrStopId = connections.arrStopId(connectionId);
                arrMins = connections.arrMins(connectionId);

                //System.out.println(stations.name(platforms.stationId(timeTable.stationId(_depStopId))));
                //System.out.println(stations.name(platforms.stationId(timeTable.stationId(arrStopId))));
                //System.out.println(platforms.name(timeTable.stationId(arrStopId)));

                String arrStationName = stations.name(platforms.stationId(timeTable.stationId(arrStopId)));
                String arrQuaiName = platforms.name(timeTable.stationId(arrStopId));
                double longitude = stations.longitude(platforms.stationId(timeTable.stationId(arrStopId)));
                double latitude = stations.latitude(platforms.stationId(timeTable.stationId(arrStopId)));
               
                Stop arrStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);

                LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

                intermediateStops.add(new IntermediateStop(arrStop, LocalDepTime, LocalArrTime)); //TODO voir si le fait que j'ai inversé les deux soit grave

                System.out.println("");
            }
            System.out.println("On obtient les arrete intermediaire : " + intermediateStops);


            
            // dans l'exemple on aurait donc 15h55 de Ecublens VD, EPFL pour arriver à 16h01 à Renens VD, gare
            // Permet d'ajouter un itinériare de type transport 
            String StationName = stations.name(platforms.stationId(timeTable.stationId(depStopId)));
            String QuaiName = platforms.name(timeTable.stationId(depStopId));
            double longitude = stations.longitude(platforms.stationId(timeTable.stationId(depStopId)));
            double latitude = stations.latitude(platforms.stationId(timeTable.stationId(depStopId)));

            System.out.println("création dep Stop");
            Stop depStop = new Stop(StationName, QuaiName, longitude, latitude);
            LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(depMins);

            StationName = stations.name(platforms.stationId(timeTable.stationId(arrStopId)));
            QuaiName = platforms.name(timeTable.stationId(arrStopId));
            longitude = stations.longitude(platforms.stationId(timeTable.stationId(arrStopId)));
            latitude = stations.latitude(platforms.stationId(timeTable.stationId(arrStopId)));

            System.out.println("création arr Stop");
            Stop arrStop = new Stop(StationName, QuaiName, longitude, latitude);
            LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);



            int routeId = trips.routeId(tripId);

            String destination = trips.destination(tripId);
            Vehicle vehicle = routes.vehicle(4); //TODO A VOIR PLUS TARD
            String route = routes.name(4);  //TODO A VOIR PLUS TARD
        
            
            

            Leg transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
            legs.add(transport);


            System.out.println("Début de la phase de répétition par changement");
            // refaire le même processus pour chaque changement en ajoutant une étape à pied entre deux
            while (change > 0){
                System.out.println("");
                System.out.println("changement restant : " + change);
                change--;
                intermediateStops.clear();
                // on garde en mémoire les informations de la gare à laquelle on est arrivée pour le départ du trajet à pied
                Stop FootDepStop = arrStop; // le début du trajet à pied est la gare à laquelle on était arrivé donc par exemple Renens VD, gare
                int FootDepId = arrStopId; // idem
                LocalDateTime footDepTime = LocalArrTime;

                
                /* On recommence le même processus mais pour la gare suivante.
                 * dans la frontière pareto du profile de la gare suivante on cherche le tuple qui correspond 
                 * avec le changement et l'heure d'arrivé
                 */
                int stationid = connections.arrStopId(connectionId);
                int stationId = platforms.stationId(timeTable.stationId(stationid));

                
                ParetoFront paretoFront = profile.forStation(stationId);
                long tuple = paretoFront.get(arrTime, change); // on trouve par exemple le tuple (16h08, 17h57, 2)

                System.out.println("JARVIS CLIP THIS");

                // On recommence le processuse avec cette fois un tuple depuis cette gare là
                payload = PackedCriteria.payload(tuple);
                connectionId  = PackedRange.startInclusive(payload);
                intermediateStopsCount  = PackedRange.length(payload);

                // on reprend les informations pour la liaison 
                depStopId = profile.connections().depStopId(connectionId);
                depMins = profile.connections().depMins(connectionId); 
                arrStopId = profile.connections().arrStopId(connectionId); 
                arrMins = profile.connections().arrMins(connectionId); 

                // on trouve par exemple 16h08 de Renens VD -> 16h14 à Lausanne en arrête intermédiaire de 0
                tripId = profile.connections().tripId(connectionId); 
                tripPos = profile.connections().tripPos(connectionId); 

                

                // on itère pour skip le nombre de fois qu'il y a d'arrêts intermédiaires (dans l'exemple ca serait 4 fois)
                // et permet de faire la liste des arrets intermédiaires
                System.out.println("on va faire ce nombre d'iteration : " + intermediateStopsCount);
                for (int i = 0; i < intermediateStopsCount; i++) {  
                    System.out.println("Debut des iteration des liaisons intermediaire : " + i);
                    // Passer à la liaison suivante
                    connectionId = profile.connections().nextConnectionId(connectionId);

                    // Obtenir les informations sur la liaison depuis l'interface Connections
                    int _depStopId = connections.depStopId(connectionId);
                    int _depMins = connections.depMins(connectionId);
                    
                    arrStopId = connections.arrStopId(connectionId);
                    arrMins = connections.arrMins(connectionId);

                    String arrStationName = stations.name(platforms.stationId(timeTable.stationId(arrStopId)));
                    String arrQuaiName = platforms.name(timeTable.stationId(arrStopId));
                    longitude = stations.longitude(platforms.stationId(timeTable.stationId(arrStopId)));
                    latitude = stations.latitude(platforms.stationId(timeTable.stationId(arrStopId)));
                
                    
                    arrStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);

                    LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                    LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

                    intermediateStops.add(new IntermediateStop(arrStop, LocalDepTime, LocalArrTime)); //TODO voir si le fait que j'ai inversé les deux soit grave

                    System.out.println("");
                }
                System.out.println("On obtient les arrete intermediaire : " + intermediateStops);


                /*
                 * Création de l'étape de transport 
                 */
                // dans l'exemple on aurait donc 15h55 de Ecublens VD, EPFL pour arriver à 16h01 à Renens VD, gare
                // Permet d'ajouter un itinériare de type transport 
                StationName = stations.name(platforms.stationId(timeTable.stationId(depStopId)));
                QuaiName = platforms.name(timeTable.stationId(depStopId));
                longitude = stations.longitude(platforms.stationId(timeTable.stationId(depStopId)));
                latitude = stations.latitude(platforms.stationId(timeTable.stationId(depStopId)));

                System.out.println("création dep Stop");
                depStop = new Stop(StationName, QuaiName, longitude, latitude);
                LocalDepTime = profile.date().atStartOfDay().plusMinutes(depMins);

                StationName = stations.name(platforms.stationId(timeTable.stationId(arrStopId)));
                QuaiName = platforms.name(timeTable.stationId(arrStopId));
                longitude = stations.longitude(platforms.stationId(timeTable.stationId(arrStopId)));
                latitude = stations.latitude(platforms.stationId(timeTable.stationId(arrStopId)));

                System.out.println("création arr Stop");
                arrStop = new Stop(StationName, QuaiName, longitude, latitude);
                LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);



                routeId = trips.routeId(tripId);

                destination = trips.destination(tripId);
                vehicle = routes.vehicle(4); //TODO A VOIR PLUS TARD
                route = routes.name(4);  //TODO A VOIR PLUS TARD
            
                
                

                transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
                legs.add(transport);

                System.out.println("it was... FANTASTIC");
                
                /*
                 * Initier une étape à pied juste avant pour alterné trajet à pied et en Transport
                 */
                Stop FootArrStop = depStop; // la gare d'arrivé du trjaet à pied est celle à laquelle on va partir donc par exemple Lausanne
                int FootArrId = depStopId; // idem

                System.out.println("gustavo");
                int id1 = platforms.stationId(timeTable.stationId(FootDepId));
                int id2 = platforms.stationId(timeTable.stationId(FootArrId));
                int walkingMinutes = transfers.minutesBetween(timeTable.stationId(id1), timeTable.stationId(id2)); // Durée à pied
                System.out.println(walkingMinutes);
                System.out.println("Dio");

                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                // ajout du trajet à pied
                Leg PIED = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(PIED);

                // ajouter à legs la nouvel étape Renens VD à 16h08 -> à Lausanne à 16h14.
                transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
                legs.add(transport);
                System.out.println("fin de ce changement");
                System.out.println("");
            }


            
            // On ajoute une étape à pied pour la fin dans le cas ou il y a besoin
            /* 
            if (arrStopId != arrStationId){
                System.out.println("Ajout d'une étape à pied final");
                Stop FootDepStop = new Stop(stations.name(arrStopId), platforms.name(arrStopId), stations.longitude(arrStopId), stations.latitude(arrStopId)); 
                Stop FootArrStop = new Stop(stations.name(arrStationId), platforms.name(arrStationId), stations.longitude(arrStationId), stations.latitude(arrStationId)); 

                int walkingMinutes = transfers.minutesBetween(timeTable.stationId(arrStopId), timeTable.stationId(arrStationId));
            
                // Calcul des horaires de l'étape
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(arrMins);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                Leg FinalFoot = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(FinalFoot);
            }*/

            Journey journey = new Journey(legs);
            list.add(journey);
        });

        System.out.println("tri de la list");
        list.sort(Comparator
                    .comparing(Journey::depTime)
                    .thenComparing(Journey::arrTime));

        return list;
    }

}


