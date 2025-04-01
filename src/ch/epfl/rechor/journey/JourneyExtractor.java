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
import java.time.format.DateTimeFormatter;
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


        int[] a = {1};
        // parcourir tout les tuples du profile de la gare d'arrivée pour faire les différents iténéraires
        pf.forEach((long criteria) -> {
            if (a[0] == 0){
                //return;
            }
            a[0]--;
            ArrayList<Leg> legs = new ArrayList<>();
            List<IntermediateStop> intermediateStops = new ArrayList<>();
            
            // par exemple on utilise le tuple (15h55, 17h57, 3) qui indique qu'on part d'ici à 15h55 et arrive à la gare finale à 17h57 en 3 changements
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            
            int change = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);

            // information pour la liaison notament la prochainne liaison (id de Ecublens VD, Bassenges) et le nombre d'arrets intermediaires (4 dans l'exemple)
            int connectionId  = PackedRange.startInclusive(payload);
            int Next_ConnectionId = connectionId;
            int intermediateStopsCount  = PackedRange.length(payload);

            // la première liaison : 15h55 Ecublens VD, EPFL -> 15h56 Ecublens VD, Bassenges
            int depStopId = connections.depStopId(connectionId); // par exemple Ecublens VD, EPFL
            int depMins = connections.depMins(connectionId); // par exemple 15h55
            int arrStopId = connections.arrStopId(connectionId); // par exemple Ecublens VD, Bassenges
            int arrMins = connections.arrMins(connectionId); // par exemple 15h56 

            int tripId = connections.tripId(connectionId); // id de la course 
            int tripPos = connections.tripPos(connectionId); // position dans la course

            System.out.println("    ---depuis  : " + stations.name(depStationId));
            System.out.println("    ---pour arriver a " + stations.name(arrStationId));

            System.out.println("Premiere connection a " + stations.name(EstStationOuPlatform(arrStopId, timeTable)));
            

            /* TRAJET A PIED INITIAL */
            if (EstStationOuPlatform(depStationId, timeTable) != EstStationOuPlatform(depStopId, timeTable)){
                int id1 = EstStationOuPlatform(depStationId, timeTable); 
                int id2 = EstStationOuPlatform(depStopId, timeTable);

                String arrStationName = stations.name(id1);
                String arrQuaiName = NomDeQuaiOuStation(depStationId, timeTable); 
                double longitude = stations.longitude(id1);
                double latitude = stations.latitude(id1);
                Stop FootDepStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);

                String depStationName = stations.name(id2);
                String depQuaiName = NomDeQuaiOuStation(depStopId, timeTable); 
                longitude = stations.longitude(id2);
                latitude = stations.latitude(id2);
                Stop FootArrStop = new Stop(depStationName, depQuaiName, longitude, latitude);
                 
                int walkingMinutes = transfers.minutesBetween(id1, id2); // Durée à pied
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(depTime);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                Leg PIED = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(PIED);

                System.out.println("= trajet a pied de " + stations.name(id1) + " a " + stations.name(id2) + " en " + walkingMinutes + " minutes ");
            } 


            /*
             * on itère pour skip le nombre de fois qu'il y a d'arrêts intermédiaires (dans l'exemple ca serai 4 fois)
             * en faisant ca on devrai arrivé à 16h01 à Renens VD, gare
             */
            // et permet de faire la list des arrêts intermédiaires en itérant les liaisons
            System.out.println("en nombre " + intermediateStopsCount);
            for (int i = 0; i < intermediateStopsCount; i++) {  
                // Passer à la liaison suivante
                arrMins = connections.arrMins(connectionId);
                connectionId = connections.nextConnectionId(connectionId);

                // Obtenir les informations sur la liaison depuis l'interface Connections
                int _depMins = connections.depMins(connectionId);
                
                arrStopId = connections.arrStopId(connectionId);
                int stopId = connections.depStopId(connectionId);
                

                if (timeTable.isPlatformId(arrStopId)){
                    System.out.println("    -> arriver a " + stations.name(platforms.stationId(timeTable.stationId(arrStopId))) + " est une platforme");
                }
                else{
                    System.out.println( "    -> arriver a " + stations.name(timeTable.stationId(arrStopId)) + " est une station");
                }

                int Id = EstStationOuPlatform(stopId, timeTable);
                String arrStationName = stations.name(Id);
                String arrQuaiName = NomDeQuaiOuStation(arrStopId, timeTable); 
                double longitude = stations.longitude(Id);
                double latitude = stations.latitude(Id);
               
                Stop arrStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);
                LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

                intermediateStops.add(new IntermediateStop(arrStop, LocalArrTime, LocalDepTime)); 

                System.out.println(LocalDepTime);
                System.out.println(LocalArrTime);
            }
            arrMins = connections.arrMins(connectionId);


            // Permet d'ajouter un itinériare de type transport 
            // Arret de départ
            int dep_Id = EstStationOuPlatform(depStopId, timeTable);
            String StationName = stations.name(dep_Id);    
            String QuaiName  = NomDeQuaiOuStation(depStopId, timeTable);                           
            double longitude = stations.longitude(dep_Id);    
            double latitude = stations.latitude(dep_Id);     

            Stop depStop = new Stop(StationName, QuaiName, longitude, latitude);
            LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(depMins);
            System.out.println("on pare de la station " + StationName + " du quai " + QuaiName);

            // Arret d'arrivée
            int arr_Id = EstStationOuPlatform(arrStopId, timeTable);
            StationName = stations.name(arr_Id);  
            QuaiName = NomDeQuaiOuStation(arrStopId, timeTable);    
            longitude = stations.longitude(arr_Id);   
            latitude = stations.latitude(arr_Id); 

            Stop arrStop = new Stop(StationName, QuaiName, longitude, latitude);
            LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);
            System.out.println("on arrive a la station " + StationName + " du quai " + QuaiName);

            // information sur la route ou le vehicule
            int routeId = trips.routeId(tripId);
            String destination = trips.destination(tripId);
            Vehicle vehicle = routes.vehicle(routeId); 
            String route = routes.name(routeId); 
            
            
            Leg transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
            System.out.println("trajet de " + LocalDepTime.format(DateTimeFormatter.ofPattern("HH:mm")) + " a " + LocalArrTime.format(DateTimeFormatter.ofPattern("HH:mm")));
            legs.add(transport);



            
            // refaire le même processus pour chaque changement en ajoutant une étape à pied entre deux
            while (change > 0){
                System.out.println("");
                change--;
                System.out.println("changement restant : " + change);
                intermediateStops.clear();

                // on garde en mémoire les informations de la gare à laquelle on est arrivée pour le départ du trajet à pied
                Stop FootDepStop = new Stop(StationName, QuaiName, longitude, latitude); 
                int FootDepId = arrStopId; 
                LocalDateTime footDepTime = LocalArrTime;
                

                int stationId;
                if (timeTable.isPlatformId(arrStopId)){
                    stationId = platforms.stationId(timeTable.stationId(arrStopId));  
                    System.out.println("recherche dans la frontiere pareto du quai " + stations.name(stationId));
                } else{
                    stationId = timeTable.stationId(arrStopId);                    
                    System.out.println("recherche dans la frontiere pareto de la station " + stations.name(stationId));
                }

                ParetoFront paretoFront = profile.forStation(stationId);
                long tuple = paretoFront.get(arrTime, change);
                System.out.println("tuple trouve");
                
                int Next_DepTime = PackedCriteria.depMins(tuple);
                int Next_Payload = PackedCriteria.payload(tuple);
                Next_ConnectionId  = PackedRange.startInclusive(Next_Payload);
                int Next_IntermediateStopsCount  = PackedRange.length(Next_Payload);

                
                int Next_depStopId = connections.depStopId(Next_ConnectionId); 
                int Next_depMins = connections.depMins(Next_ConnectionId); 
                int Next_arrStopId = connections.arrStopId(Next_ConnectionId); 
                int Next_arrMins = connections.arrMins(Next_ConnectionId);  

                int Next_tripId = connections.tripId(Next_ConnectionId); 
                int Next_tripPos = connections.tripPos(connectionId); 

                // creation du stop d'arrivé du trajet à pied
                StationName = stations.name(EstStationOuPlatform(Next_depStopId, timeTable));
                QuaiName = NomDeQuaiOuStation(Next_depStopId, timeTable);
                longitude  = stations.longitude(EstStationOuPlatform(Next_depStopId, timeTable)); 
                latitude = stations.latitude(EstStationOuPlatform(Next_depStopId, timeTable));      

                Stop FootArrStop = new Stop(StationName, QuaiName, longitude, latitude);
                int FootArrId = Next_depStopId; // idem mais pour l'id


                /* Initier une étape à pied  */ 
                int id1 = EstStationOuPlatform(FootDepId, timeTable); 
                int id2 = EstStationOuPlatform(FootArrId, timeTable); 
                int walkingMinutes = transfers.minutesBetween(id1, id2); // Durée à pied
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                Leg PIED = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(PIED);

                System.out.println("= trajet a pied de " + stations.name(id1) + " a " + stations.name(id2) + " en " + walkingMinutes + " minutes ");
                /*---------------------------*/


                System.out.println("    ---depuis  : " + stations.name(stationId));
                System.out.println("    ---pour arriver a " + stations.name(arrStationId));
                
                System.out.println("Premiere connection a " + stations.name(EstStationOuPlatform(Next_arrStopId, timeTable)));
                arrStopId = Next_arrStopId;


                
                System.out.println("en nombre " + Next_IntermediateStopsCount);
                for (int i = 0; i < Next_IntermediateStopsCount; i++){

                    Next_arrMins = connections.arrMins(Next_ConnectionId); 

                    Next_ConnectionId = connections.nextConnectionId(Next_ConnectionId);

                    arrStopId = connections.arrStopId(Next_ConnectionId);
                    int stopId = connections.depStopId(Next_ConnectionId);

                    int _depMins = connections.depMins(Next_ConnectionId);                
                    

                    System.out.println("    -> arriver a " + stations.name(EstStationOuPlatform(arrStopId, timeTable)));

                    int id = EstStationOuPlatform(stopId, timeTable);
                    String Next_arrStationName = stations.name(id); 
                    String Next_arrQuaiName = NomDeQuaiOuStation(arrStopId, timeTable);
                    double Next_longitude = stations.longitude(id); 
                    double Next_latitude = stations.latitude(id);  

                    arrStop = new Stop(Next_arrStationName, Next_arrQuaiName, Next_longitude, Next_latitude);
                    LocalDateTime Next_LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                    LocalArrTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);

                    intermediateStops.add(new IntermediateStop(arrStop, LocalArrTime, Next_LocalDepTime)); 
                    System.out.println(LocalArrTime);
                    System.out.println(Next_LocalDepTime);
                    
                }
                Next_arrMins = connections.arrMins(Next_ConnectionId); 
                 


                if (timeTable.isPlatformId(arrStopId)){
                    System.out.println("        ----> arriver finalement  a " + stations.name(platforms.stationId(timeTable.stationId(arrStopId))) + " est une platforme");
                }
                else{
                    System.out.println( "       ----> arriver finalement a " + stations.name(timeTable.stationId(arrStopId)) + " est une station");
                }
                

                // Permet d'ajouter un itinériare de type transport 
                // Arret de départ
                int dep_id = EstStationOuPlatform(Next_depStopId, timeTable);
                StationName = stations.name(dep_id);
                QuaiName = NomDeQuaiOuStation(Next_depStopId, timeTable);
                longitude  = stations.longitude(dep_id); 
                latitude = stations.latitude(dep_id);      

                depStop = new Stop(StationName, QuaiName, longitude, latitude);
                LocalDepTime = profile.date().atStartOfDay().plusMinutes(Next_depMins);
                System.out.println("on pare de la station " + StationName + " du quai " + QuaiName);

                // Arret d'arrivée
                int arr_id = EstStationOuPlatform(arrStopId, timeTable);
                StationName = stations.name(arr_id);
                QuaiName = NomDeQuaiOuStation(arrStopId, timeTable);
                longitude = stations.longitude(arr_id);
                latitude = stations.latitude(arr_id); 

                arrStop = new Stop(StationName, QuaiName, longitude, latitude);
                LocalArrTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);
                System.out.println("on arrive a la station " + StationName + " du quai " + QuaiName);

                // information sur la route ou le vehicule
                routeId = trips.routeId(Next_tripId);
                destination = trips.destination(Next_tripId);
                vehicle = routes.vehicle(routeId); 
                route = routes.name(routeId);  

                // ajouter à legs la nouvel étape Renens VD à 16h08 -> à Lausanne à 16h14.
                transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
                System.out.println("trajet de " + LocalDepTime.format(DateTimeFormatter.ofPattern("HH:mm")) + " a " + LocalArrTime.format(DateTimeFormatter.ofPattern("HH:mm")));
                legs.add(transport); 
                System.out.println("fin de ce changement");
            }

            /* TRAJET A PIED FINAL TODO A FAIRE */
            if (EstStationOuPlatform(arrStopId, timeTable) != EstStationOuPlatform(arrStationId, timeTable)){
                System.out.println("trajet a pied final requis");
                int id1 = EstStationOuPlatform(arrStopId, timeTable); 
                int id2 = EstStationOuPlatform(arrStationId, timeTable);

                String arrStationName = stations.name(id1);
                String arrQuaiName = NomDeQuaiOuStation(arrStopId, timeTable); 
                longitude = stations.longitude(id1);
                latitude = stations.latitude(id1);
                Stop FootDepStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);

                String depStationName = stations.name(id2);
                String depQuaiName = NomDeQuaiOuStation(arrStationId, timeTable); 
                longitude = stations.longitude(id2);
                latitude = stations.latitude(id2);
                Stop FootArrStop = new Stop(depStationName, depQuaiName, longitude, latitude);
                 
                int walkingMinutes = transfers.minutesBetween(id1, id2); // Durée à pied
                int Next_arrMins = connections.arrMins(Next_ConnectionId); 
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                Leg PIED = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(PIED);

                System.out.println("= trajet a pied de " + stations.name(id1) + " a " + stations.name(id2) + " en " + walkingMinutes + " minutes ");
            } 
            
            System.out.println("");
            System.out.println("création de Journey...");
            System.out.println("");

            Journey journey = new Journey(legs);
            System.out.println("ajout de journey a la list");
            list.add(journey);
        });

        System.out.println("tri de la list");
        list.sort(Comparator
                    .comparing(Journey::depTime)
                    .thenComparing(Journey::arrTime));

        return list;
    }

    public static int EstStationOuPlatform(int id, TimeTable timeTable){

        if (timeTable.isPlatformId(id)){
            return timeTable.platforms().stationId(timeTable.stationId(id));
        }
        else{
            return  timeTable.stationId(id);
        }
    }

    public static String NomDeQuaiOuStation(int id, TimeTable timeTable){

        String name;
        if (timeTable.isPlatformId(id)){
            name = timeTable.platforms().name(timeTable.stationId(id));
        }
        else{
            name = null;
        }
        return name;
    }

}


