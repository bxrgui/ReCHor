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

/**
 * Classe publique non instanciable permettant l'extraction et la création
 * d'un voyage à partir de données aplaties. Les voyages peuvent inclure une
 * étape à pied initiale et finale et alternent entre une étape à pied et
 * une étape en véhicule.
 * 
 * @author Eliot Gugler
 */
public class JourneyExtractor {
    /*
     * constructeur privée qui empèche l'instanciabilité de la class
     */
    private JourneyExtractor(){}



    /**
     * Permet la création d'une liste de voyages à partir du profil d'une station de départ
     * et de l'index d'une station d'arrivée.
     * 
     * @param profile le profil de la station de départ
     * @param depStationId l'index de la station de départ
     * @return une liste composée des différents voyages
     */
    public static List<Journey> journeys(Profile profile, int depStationId){
        ArrayList<Journey> list = new ArrayList<>();

        // Initialisation des différentes class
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
            
            // information du tuple
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            
            int change = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);

            // information pour la liaison 
            int connectionId  = PackedRange.startInclusive(payload);
            int Next_ConnectionId = connectionId;
            int intermediateStopsCount  = PackedRange.length(payload);

            // information de la liaison
            int depStopId = connections.depStopId(connectionId);
            int depMins = connections.depMins(connectionId); 
            int arrStopId = connections.arrStopId(connectionId); 
            int arrMins = connections.arrMins(connectionId); 

            int tripId = connections.tripId(connectionId); 

            

            // ajoute un trajet à pied initial si requis
            if (EstStationOuPlatform(depStationId, timeTable) != EstStationOuPlatform(depStopId, timeTable)){
                int id1 = EstStationOuPlatform(depStationId, timeTable); 
                int id2 = EstStationOuPlatform(depStopId, timeTable);

                // Information du Stop d'arrivé
                String arrStationName = stations.name(id1);
                String arrQuaiName = NomDeQuaiOuStation(depStationId, timeTable); 
                double longitude = stations.longitude(id1);
                double latitude = stations.latitude(id1);
                Stop FootDepStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);

                // information du Stop de départ
                String depStationName = stations.name(id2);
                String depQuaiName = NomDeQuaiOuStation(depStopId, timeTable); 
                longitude = stations.longitude(id2);
                latitude = stations.latitude(id2);
                Stop FootArrStop = new Stop(depStationName, depQuaiName, longitude, latitude);
                 
                // information du temps du trajet
                int walkingMinutes = transfers.minutesBetween(id1, id2); 
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(depTime);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                Leg leg = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(leg);
            } 


            // Itération du nombres d'arrète intérmediaires pour arriver à la liaison final
            for (int i = 0; i < intermediateStopsCount; i++) {  
                // Minute d'arrivé au Stop actuelle
                arrMins = connections.arrMins(connectionId);

                // Prochaine liaison
                connectionId = connections.nextConnectionId(connectionId);

                // Minute de départ du Stop actuelle
                int _depMins = connections.depMins(connectionId);
                
                arrStopId = connections.arrStopId(connectionId);
                int stopId = connections.depStopId(connectionId);

                // information du Stop actuelle
                int Id = EstStationOuPlatform(stopId, timeTable);
                String arrStationName = stations.name(Id);
                String arrQuaiName = NomDeQuaiOuStation(arrStopId, timeTable); 
                double longitude = stations.longitude(Id);
                double latitude = stations.latitude(Id);
               
                // information du temps de trajet
                Stop arrStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);
                LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

                // création de l'arret intermediaire
                intermediateStops.add(new IntermediateStop(arrStop, LocalArrTime, LocalDepTime)); 
            }
            // arrivé de la liaison final
            arrMins = connections.arrMins(connectionId);


            // Stop de départ
            int dep_Id = EstStationOuPlatform(depStopId, timeTable);
            String StationName = stations.name(dep_Id);    
            String QuaiName  = NomDeQuaiOuStation(depStopId, timeTable);                           
            double longitude = stations.longitude(dep_Id);    
            double latitude = stations.latitude(dep_Id);     

            Stop depStop = new Stop(StationName, QuaiName, longitude, latitude);
            LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(depMins);

            // Stop d'arrivée
            int arr_Id = EstStationOuPlatform(arrStopId, timeTable);
            StationName = stations.name(arr_Id);  
            QuaiName = NomDeQuaiOuStation(arrStopId, timeTable);    
            longitude = stations.longitude(arr_Id);   
            latitude = stations.latitude(arr_Id); 

            Stop arrStop = new Stop(StationName, QuaiName, longitude, latitude);
            LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

            // information sur la route et le vehicule
            int routeId = trips.routeId(tripId);
            String destination = trips.destination(tripId);
            Vehicle vehicle = routes.vehicle(routeId); 
            String route = routes.name(routeId); 
            
            // ajout du trajet en transport
            Leg transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
            legs.add(transport);

            
            // refaire le même processus pour chaque changement en alternant les étapes à pied 
            while (change > 0){
                change--;
                intermediateStops.clear();

                // Garde en mémoire le Stop au quelle le trajet à pied part
                Stop FootDepStop = new Stop(StationName, QuaiName, longitude, latitude); 
                int FootDepId = arrStopId; 
                LocalDateTime footDepTime = LocalArrTime;
                
                // Recherche du tuple correspondant dans la Stions ou quai d'arrivé
                int stationId = EstStationOuPlatform(arrStopId, timeTable);
                ParetoFront paretoFront = profile.forStation(stationId);
                long tuple = paretoFront.get(arrTime, change);
                
                // informations du tuple
                int Next_Payload = PackedCriteria.payload(tuple);
                Next_ConnectionId  = PackedRange.startInclusive(Next_Payload);
                int Next_IntermediateStopsCount  = PackedRange.length(Next_Payload);

                // information de la prochaine liaison
                int Next_depStopId = connections.depStopId(Next_ConnectionId); 
                int Next_depMins = connections.depMins(Next_ConnectionId); 
                arrStopId = connections.arrStopId(Next_ConnectionId); 
                int Next_arrMins = connections.arrMins(Next_ConnectionId);  
                int Next_tripId = connections.tripId(Next_ConnectionId); 

                // creation du stop d'arrivé du trajet à pied
                StationName = stations.name(EstStationOuPlatform(Next_depStopId, timeTable));
                QuaiName = NomDeQuaiOuStation(Next_depStopId, timeTable);
                longitude  = stations.longitude(EstStationOuPlatform(Next_depStopId, timeTable)); 
                latitude = stations.latitude(EstStationOuPlatform(Next_depStopId, timeTable));      
                Stop FootArrStop = new Stop(StationName, QuaiName, longitude, latitude);
                int FootArrId = Next_depStopId; 

                // information sur le temps du trajet à pied
                int id1 = EstStationOuPlatform(FootDepId, timeTable); 
                int id2 = EstStationOuPlatform(FootArrId, timeTable); 
                int walkingMinutes = transfers.minutesBetween(id1, id2); // Durée à pied
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                // ajout de l'étape à pied
                Leg leg = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(leg);

                // Itération du nombres d'arrète intérmediaires pour arriver à la liaison final
                for (int i = 0; i < Next_IntermediateStopsCount; i++){
                    // Minute d'arrivé au Stop actuelle
                    Next_arrMins = connections.arrMins(Next_ConnectionId); 

                    // Prochaine liaison
                    Next_ConnectionId = connections.nextConnectionId(Next_ConnectionId);

                    // Minute de départ du Stop actuelle
                    int _depMins = connections.depMins(Next_ConnectionId);

                    arrStopId = connections.arrStopId(Next_ConnectionId);
                    int stopId = connections.depStopId(Next_ConnectionId);                                    
                    
                    // information du Stop actuelle
                    int id = EstStationOuPlatform(stopId, timeTable);
                    String Next_arrStationName = stations.name(id); 
                    String Next_arrQuaiName = NomDeQuaiOuStation(arrStopId, timeTable);
                    double Next_longitude = stations.longitude(id); 
                    double Next_latitude = stations.latitude(id);  

                    // information du temps de trajet
                    arrStop = new Stop(Next_arrStationName, Next_arrQuaiName, Next_longitude, Next_latitude);
                    LocalDateTime Next_LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                    LocalArrTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);

                    // ajout du Stop intermediaire
                    intermediateStops.add(new IntermediateStop(arrStop, LocalArrTime, Next_LocalDepTime)); 
                }
                // arrivé de la liaison final
                Next_arrMins = connections.arrMins(Next_ConnectionId); 

                // Stop de départ
                int dep_id = EstStationOuPlatform(Next_depStopId, timeTable);
                StationName = stations.name(dep_id);
                QuaiName = NomDeQuaiOuStation(Next_depStopId, timeTable);
                longitude  = stations.longitude(dep_id); 
                latitude = stations.latitude(dep_id);      

                depStop = new Stop(StationName, QuaiName, longitude, latitude);
                LocalDepTime = profile.date().atStartOfDay().plusMinutes(Next_depMins);

                // Stop d'arrivée
                int arr_id = EstStationOuPlatform(arrStopId, timeTable);
                StationName = stations.name(arr_id);
                QuaiName = NomDeQuaiOuStation(arrStopId, timeTable);
                longitude = stations.longitude(arr_id);
                latitude = stations.latitude(arr_id); 

                arrStop = new Stop(StationName, QuaiName, longitude, latitude);
                LocalArrTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);

                // information sur la route et le vehicule
                routeId = trips.routeId(Next_tripId);
                destination = trips.destination(Next_tripId);
                vehicle = routes.vehicle(routeId); 
                route = routes.name(routeId);  

                // ajouter le nouveau trajet en transport 
                transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
                legs.add(transport); 
            }

            // ajoute un trajet à pied final si requis
            if (EstStationOuPlatform(arrStopId, timeTable) != EstStationOuPlatform(arrStationId, timeTable)){
                int id1 = EstStationOuPlatform(arrStopId, timeTable); 
                int id2 = EstStationOuPlatform(arrStationId, timeTable);

                // Stop de départ
                String arrStationName = stations.name(id1);
                String arrQuaiName = NomDeQuaiOuStation(arrStopId, timeTable); 
                longitude = stations.longitude(id1);
                latitude = stations.latitude(id1);
                Stop FootDepStop = new Stop(arrStationName, arrQuaiName, longitude, latitude);

                // Stop d'arrivé
                String depStationName = stations.name(id2);
                String depQuaiName = NomDeQuaiOuStation(arrStationId, timeTable); 
                longitude = stations.longitude(id2);
                latitude = stations.latitude(id2);
                Stop FootArrStop = new Stop(depStationName, depQuaiName, longitude, latitude);
                 
                // information du temps du trajet à pied
                int walkingMinutes = transfers.minutesBetween(id1, id2); // Durée à pied
                int Next_arrMins = connections.arrMins(Next_ConnectionId); 
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                // ajout du trajet à pied final
                Leg leg = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(leg);
            } 

            // Ajout du trajet entiers 
            Journey journey = new Journey(legs);
            list.add(journey);
        });

        // Tri de la list en fonction des minutes de départ et d'arrivé
        list.sort(Comparator
                    .comparing(Journey::depTime)
                    .thenComparing(Journey::arrTime));

        return list;
    }

    /**
     * Détermine si l'identifiant donné correspond à une station ou à une plateforme, et retourne l'identifiant de la station associée.
     * Si l'identifiant est une plateforme, la méthode retourne l'identifiant de la station correspondante.
     *
     * @param id identifiant de la station ou de la plateforme
     * @param timeTable le tableau des horaires contenant les données nécessaires
     * @return l'identifiant de la station associée à l'id donné
     */
    public static int EstStationOuPlatform(int id, TimeTable timeTable) {
        return timeTable.isPlatformId(id) ? timeTable.platforms().stationId(timeTable.stationId(id)) : timeTable.stationId(id);
    }
    
    /**
     * Retourne le nom du quai ou de la station en fonction de l'identifiant donné.
     * Si l'identifiant correspond à une plateforme, la méthode retourne le nom du quai associé.
     * Si l'identifiant correspond à une station, la méthode retourne null.
     *
     * @param id identifiant de la station ou de la plateforme
     * @param timeTable le tableau des horaires contenant les données nécessaires
     * @return le nom du quai si l'id correspond à une plateforme, sinon null si c'est une station
     */
    public static String NomDeQuaiOuStation(int id, TimeTable timeTable) {
        return timeTable.isPlatformId(id) ? timeTable.platforms().name(timeTable.stationId(id)) : null;
    }    

}


