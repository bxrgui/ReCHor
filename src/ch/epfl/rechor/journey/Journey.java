package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record Journey(List<Leg> legs) {

    
  // interface scéllé avec le mot clé sealed
  public sealed interface Leg { 

    public record IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime) {
      public IntermediateStop(Stop stop, LocalDateTime arrTime, LocalDateTime depTime){
        this.stop = Objects.requireNonNull(stop);  
        Preconditions.checkArgument(arrTime.isBefore(depTime) || arrTime.equals(depTime)); // changement en inversant arrTime et dep time 
        this.arrTime = arrTime;
        this.depTime = depTime;
      }
    }

    public record Transport(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime, List<IntermediateStop> intermediateStops, Vehicle vehicle, String route, String destination) implements Leg{
      public Transport{
        depStop = Objects.requireNonNull(depStop); // peut étre utilisation excèssive de requireNonNUll à voir
        depTime = Objects.requireNonNull(depTime);
        arrStop = Objects.requireNonNull(arrStop);
        arrTime = Objects.requireNonNull(arrTime);
        vehicle = Objects.requireNonNull(vehicle);
        route = Objects.requireNonNull(route);
        destination = Objects.requireNonNull(destination);

        // exeception automatiquement relevé si null + immutable
        intermediateStops = List.copyOf(intermediateStops);

        Preconditions.checkArgument(!arrTime.isBefore(depTime)); // rajouter ! je sais pas si c'est le bon mais fonctionne
      }

    }

    public record Foot(Stop depStop, LocalDateTime depTime, Stop arrStop, LocalDateTime arrTime) implements Leg{
      public Foot {

        Preconditions.checkArgument(!arrTime.isBefore(depTime)); // rajouter ! je sais pas si c'est le bon mais fonctionne

        depStop = Objects.requireNonNull(depStop);
        depTime = Objects.requireNonNull(depTime);
        arrStop = Objects.requireNonNull(arrStop);
        arrTime = Objects.requireNonNull(arrTime);
      }

      @Override
      public List<IntermediateStop> intermediateStops(){
        return List.of();
      }

      public boolean isTransfer(){
        return depStop.name().equals(arrStop.name());
      }
      
    }

    Stop depStop();
    LocalDateTime depTime();
    Stop arrStop();
    LocalDateTime arrTime();
    List<IntermediateStop> intermediateStops();
    default Duration duration() {
      return Duration.between(depTime(), arrTime());
    }
  }

  public Journey(List<Leg> legs) {

    // n'est pas vide
    Preconditions.checkArgument(!legs.isEmpty());

    // les étapes à pied alternent avec celles en transport,
    for (int i = 0; i < legs.size()-1; i++) {
      Preconditions.checkArgument(legs.get(i).getClass() != legs.get(i+1).getClass()); // je sais pas si c'est la bonne manière mais peut étre utiliser instanceof
    }

    // pour toutes les étapes sauf la première, l'instant de départ ne précède pas celui d'arrivée de la précédente,
    for (int i = 1; i < legs.size(); i++) {
      Preconditions.checkArgument(!(legs.get(i).depTime().isBefore(legs.get(i-1).arrTime()))); // changement de isAfter en isBefore 
      Preconditions.checkArgument(legs.get(i).depStop().equals(legs.get(i-1).arrStop()));
    }

    
    this.legs = List.copyOf(legs);
  }

  public Stop depStop(){ // qui retourne l'arrêt de départ du voyage, c.-à-d. celui de sa première étape
    return legs.getFirst().depStop();
  }

  public Stop arrStop(){ //qui retourne l'arrêt d'arrivée du voyage, c.-à-d. celui de sa dernière étape
    return legs.getLast().arrStop();
  }

  public LocalDateTime depTime(){ //qui retourne la date/heure de début du voyage, c.-à-d. celle de sa première étape
    return legs.getFirst().depTime();
  }

  public LocalDateTime arrTime(){ //qui retourne la date/heure de fin du voyage, c.-à-d. celle de sa dernière étape
    return legs.getLast().arrTime();
  }

  public Duration duration(){ //qui retourne la durée totale du voyage, c.-à-d. celle séparant la date/heure de fin de celle de début.
    return Duration.between(depTime(), arrTime());
  }

}
