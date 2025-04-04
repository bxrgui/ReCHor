package ch.epfl.rechor.journey;

import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.journey.Journey.Leg;
import ch.epfl.rechor.journey.Journey.Leg.IntermediateStop;
import ch.epfl.rechor.timetable.Connections;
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

        // La frontière de Pareto de la station de départ
        ParetoFront pf = profile.forStation(depStationId);

        // L'indice de la station d'arrivée
        int arrStationId = profile.arrStationId();

        // Initialisation des différentes classes
        Connections connections = profile.connections(); 
        Trips trips = profile.trips();
        TimeTable timeTable = profile.timeTable();
        Transfers transfers = timeTable.transfers(); 
        Routes routes = timeTable.routes();

        // Parcourt tous les tuples du profil de la gare d'arrivée pour créer les différents itinéraires
        pf.forEach((long criteria) -> {
            ArrayList<Leg> legs = new ArrayList<>();
            List<IntermediateStop> intermediateStops = new ArrayList<>();
            
            // Informations du tuple
            int depTime = PackedCriteria.depMins(criteria);
            int arrTime = PackedCriteria.arrMins(criteria);
            int change = PackedCriteria.changes(criteria);
            int payload = PackedCriteria.payload(criteria);

            // Informations pour la liaison
            int connectionId  = PackedRange.startInclusive(payload);
            int Next_ConnectionId = connectionId;
            int intermediateStopsCount  = PackedRange.length(payload);

            // Informations de la liaison
            int depStopId = connections.depStopId(connectionId);
            int depMins = connections.depMins(connectionId); 
            int arrStopId = connections.arrStopId(connectionId); 
            int arrMins = connections.arrMins(connectionId); 
            int tripId = connections.tripId(connectionId); 

            // Ajoute un trajet à pied initial si requis
            if (EstStationOuPlatform(depStationId, timeTable) != EstStationOuPlatform(depStopId, timeTable)){
                int id1 = EstStationOuPlatform(depStationId, timeTable); 
                int id2 = EstStationOuPlatform(depStopId, timeTable);

                // Stop de départ
                Stop FootArrStop = initialiseStop(depStopId, timeTable);

                // Stop d'arrivée
                Stop FootDepStop = initialiseStop(depStationId, timeTable);
                 
                // Informations du temps du trajet
                int walkingMinutes = transfers.minutesBetween(id1, id2); 
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(depTime);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                // Ajout du trajet à pied
                Leg leg = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(leg);
            } 

            // Itération du nombre d'arrêts intermédiaires pour arriver à la liaison finale
            for (int i = 0; i < intermediateStopsCount; i++) {  
                // Minute d'arrivée au stop actuel
                arrMins = connections.arrMins(connectionId);

                // Prochaine liaison
                connectionId = connections.nextConnectionId(connectionId);

                // Minute de départ du stop actuel
                int _depMins = connections.depMins(connectionId);
                
                // Index du Stop de départ et d'arrivée
                arrStopId = connections.arrStopId(connectionId);
                int stopId = connections.depStopId(connectionId);

                // Stop d'arrivé
                Stop arrStop = initialiseStop(stopId, timeTable);
                
                // information du temps de trajet
                LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

                // Création de l'arrêt intermédiaire
                intermediateStops.add(new IntermediateStop(arrStop, LocalArrTime, LocalDepTime)); 
            }

            // Heure en minutes d'arrivée de la liaison finale
            arrMins = connections.arrMins(connectionId);

            // Stop de départ
            Stop depStop = initialiseStop(depStopId, timeTable);
            LocalDateTime LocalDepTime = profile.date().atStartOfDay().plusMinutes(depMins);

            // Stop d'arrivée
            Stop arrStop = initialiseStop(arrStopId, timeTable); 
            LocalDateTime LocalArrTime = profile.date().atStartOfDay().plusMinutes(arrMins);

            // Informations sur la route et le véhicule
            int routeId = trips.routeId(tripId);
            String destination = trips.destination(tripId);
            Vehicle vehicle = routes.vehicle(routeId); 
            String route = routes.name(routeId); 
            
            // Ajout du trajet en transport
            Leg transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
            legs.add(transport);
            
            // Refait le même processus pour chaque changement en alternant les étapes à pied
            while (change > 0){
                change--;
                intermediateStops.clear();

                // Garde en mémoire le stop auquel le trajet à pied part
                Stop FootDepStop = initialiseStop(arrStopId, timeTable); 
                int FootDepId = arrStopId; 
                LocalDateTime footDepTime = LocalArrTime;
                
                // Recherche du tuple correspondant dans la station ou le quai d'arrivée
                int stationId = EstStationOuPlatform(arrStopId, timeTable);
                ParetoFront paretoFront = profile.forStation(stationId);
                long tuple = paretoFront.get(arrTime, change);
                
                // Informations du tuple
                int Next_Payload = PackedCriteria.payload(tuple);
                Next_ConnectionId  = PackedRange.startInclusive(Next_Payload);
                int Next_IntermediateStopsCount  = PackedRange.length(Next_Payload);

                // Informations de la prochaine liaison
                int Next_depStopId = connections.depStopId(Next_ConnectionId); 
                int Next_depMins = connections.depMins(Next_ConnectionId); 
                arrStopId = connections.arrStopId(Next_ConnectionId); 
                int Next_arrMins = connections.arrMins(Next_ConnectionId);  
                int Next_tripId = connections.tripId(Next_ConnectionId); 

                // Création du stop d'arrivée du trajet à pied 
                Stop FootArrStop = initialiseStop(Next_depStopId, timeTable);
                int FootArrId = Next_depStopId; 

                // Informations sur le temps du trajet à pied
                int id1 = EstStationOuPlatform(FootDepId, timeTable); 
                int id2 = EstStationOuPlatform(FootArrId, timeTable); 
                int walkingMinutes = transfers.minutesBetween(id1, id2); // Durée à pied
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                // Ajout de l'étape à pied
                Leg leg = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(leg);

                // Itération du nombre d'arrêts intermédiaires pour arriver à la liaison finale
                for (int i = 0; i < Next_IntermediateStopsCount; i++){
                    // Minute d'arrivée au stop actuel
                    Next_arrMins = connections.arrMins(Next_ConnectionId); 

                    // Prochaine liaison
                    Next_ConnectionId = connections.nextConnectionId(Next_ConnectionId);

                    // Minute de départ du stop actuel
                    int _depMins = connections.depMins(Next_ConnectionId);

                    arrStopId = connections.arrStopId(Next_ConnectionId);
                    int stopId = connections.depStopId(Next_ConnectionId);                                    

                    // Informations du temps de trajet
                    arrStop = initialiseStop(stopId, timeTable);
                    LocalDateTime Next_LocalDepTime = profile.date().atStartOfDay().plusMinutes(_depMins);
                    LocalArrTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);

                    // Ajout du stop intermédiaire
                    intermediateStops.add(new IntermediateStop(arrStop, LocalArrTime, Next_LocalDepTime)); 
                }
                // Arrivée de la liaison finale
                Next_arrMins = connections.arrMins(Next_ConnectionId); 

                // Stop de départ     
                depStop = initialiseStop(Next_depStopId, timeTable);
                LocalDepTime = profile.date().atStartOfDay().plusMinutes(Next_depMins);

                // Stop d'arrivée
                arrStop = initialiseStop(arrStopId, timeTable);
                LocalArrTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);

                // Informations sur la route et le véhicule
                routeId = trips.routeId(Next_tripId);
                destination = trips.destination(Next_tripId);
                vehicle = routes.vehicle(routeId); 
                route = routes.name(routeId);  

                // Ajouter le nouveau trajet en transport
                transport = new Leg.Transport(depStop, LocalDepTime, arrStop, LocalArrTime, intermediateStops, vehicle, route, destination);
                legs.add(transport); 
            }

            // Ajoute un trajet à pied final si requis
            if (EstStationOuPlatform(arrStopId, timeTable) != EstStationOuPlatform(arrStationId, timeTable)){
                int id1 = EstStationOuPlatform(arrStopId, timeTable); 
                int id2 = EstStationOuPlatform(arrStationId, timeTable);

                // Stop de départ
                Stop FootDepStop = initialiseStop(arrStopId, timeTable);

                // Stop d'arrivée
                Stop FootArrStop = initialiseStop(arrStationId, timeTable);
                 
                // Informations du temps du trajet à pied
                int walkingMinutes = transfers.minutesBetween(id1, id2); 
                int Next_arrMins = connections.arrMins(Next_ConnectionId); 
                LocalDateTime footDepTime = profile.date().atStartOfDay().plusMinutes(Next_arrMins);
                LocalDateTime footArrTime = footDepTime.plusMinutes(walkingMinutes);

                // Ajout du trajet à pied final
                Leg leg = new Leg.Foot(FootDepStop, footDepTime, FootArrStop, footArrTime);
                legs.add(leg);
            } 

            // Ajout du trajet entier
            Journey journey = new Journey(legs);
            list.add(journey);
        });

        // Tri de la liste en fonction des minutes de départ et d'arrivée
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


    /**
     * Initialise un Stop à partir de l'indice d'une station ou d'un quai avec le tableau des horaires.
     * 
     * @param index L'indice de la station ou du quai à initialiser.
     * @param timeTable Le tableau des horaires qui contient les informations sur les stations.
     * @return Un Stop représentant l'arrêt de la station ou du quai correspondant à l'indice donné.
     */
    public static Stop initialiseStop(int index, TimeTable timeTable) {
        Stations stations = timeTable.stations();
        int id = EstStationOuPlatform(index, timeTable);
        String depStationName = stations.name(id);
        String depQuaiName = NomDeQuaiOuStation(index, timeTable); 
        double longitude = stations.longitude(id);
        double latitude = stations.latitude(id);
        
        Stop footArrStop = new Stop(depStationName, depQuaiName, longitude, latitude);
        
        return footArrStop;
    }
}


