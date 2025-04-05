package ch.epfl.rechor.timetable;

import java.time.LocalDate;
import java.util.Objects;


/**
 * Représente un horaire de transport public avec cache.
 * 
 * <p>Cette classe implémente {@link TimeTable} en ajoutant un mécanisme de cache
 * pour les méthodes {@code tripsFor} et {@code connectionsFor}. Cela permet
 * d'éviter de recalculer les courses et les liaisons pour une même date
 * si celles-ci ont déjà été demandées précédemment.</p>
 * 
 * <p>Pour toutes les autres méthodes de l'interface, cette classe délègue simplement
 * l'appel à l'horaire sous-jacent passé lors de la construction.</p>
 *
 * @author Eliot Gugler
 */
public class CachedTimeTable implements TimeTable {

    //L'horaire sous-jacent auquel sont déléguées la majorité des méthodes.
    private final TimeTable underlying;

    //Liaisons mises en cache pour une date donnée.
    private Connections connection;
    private LocalDate connectionDate;

    //Courses mises en cache pour une date donnée.
    private Trips trips;
    private LocalDate tripsDate;

    /**
     * Construit un cache basé sur l'horaire donné.
     * 
     * @param underlying l'horaire sous-jacent à utiliser (doit étre non null)
     * @throws NullPointerException si l'horaire sous-jacent est null
     */
    CachedTimeTable(TimeTable underlying ){
        this.underlying = Objects.requireNonNull(underlying); 
    }

    // Méthode déléguée qui retourne les gares indexées de l'horaire
    @Override
    public Stations stations() {
        return underlying.stations();
    }

    // Méthode déléguée qui retourne les noms alternatifs indexés des gares de l'horaire
    @Override
    public StationAliases stationAliases() {
        return underlying.stationAliases();
    }

    // Méthode déléguée qui retourne les voies/quais indexés de l'horaire
    @Override
    public Platforms platforms() {
        return underlying.platforms();
    }

    // Méthode déléguée qui retourne les lignes indexées de l'horaire
    @Override
    public Routes routes() {
        return underlying.routes();
    }

    // Méthode déléguée qui retourne les changements indexés de l'horaire
    @Override
    public Transfers transfers() {
        return underlying.transfers();
    }

    /**
     * Retourne les courses actives pour la date donnée.
     * Si les courses ont déjà été chargées pour cette date, elles sont retournées
     * depuis le cache. Sinon, elles sont obtenues depuis l'horaire sous-jacent
     * et chargé dans le cache pour les appels futurs.
     *
     * @param date la date pour laquelle obtenir les courses
     * @return les courses actives à la date donnée
     */
    @Override
    public Trips tripsFor(LocalDate date) {
        if (!date.equals(tripsDate)) {
            this.trips = underlying.tripsFor(date);
            this.tripsDate = date;
        }
        return trips;
    }

    /**
     * Retourne les liaisons actives pour la date donnée.
     * Si les liaisons ont déjà été chargées pour cette date, elles sont retournées
     * depuis le cache. Sinon, elles sont obtenues depuis l'horaire sous-jacent
     * et chargé dans le cache pour les appels futurs.
     *
     * @param date la date pour laquelle obtenir les liaisons
     * @return les liaisons actives à la date donnée
     */
    @Override
    public Connections connectionsFor(LocalDate date) {
        if (!date.equals(connectionDate)) {
            this.connection = underlying.connectionsFor(date);
            this.connectionDate = date;
        }
        return connection;
    }
}