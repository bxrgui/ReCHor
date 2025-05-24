package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;

/**
 * Représente un horaire chargé à partir d'un dossier contenant les données
 * binaires du planning. Les données sont obtenues par mappage mémoire.
 * Les fichiers doivent être organisés comme dans l'archive fournie en exemple.
 *
 * @param directory      le chemin vers le dossier contenant les fichiers de l'horaire
 * @param stringTable    la table des chaînes utilisée pour les données textuelles
 * @param stations       les gares indexées de l'horaire
 * @param stationAliases les noms alternatifs indexés des gares de l'horaire
 * @param platforms      les voies/quais indexés de l'horaire
 * @param routes         les lignes indexées de l'horaire
 * @param transfers      les changements indexés de l'horaire
 * @author Anas Bergui
 */
public record FileTimeTable(Path directory, List<String> stringTable, Stations stations, StationAliases stationAliases,
                            Platforms platforms, Routes routes, Transfers transfers) implements TimeTable {

    /**
     * Retourne une nouvelle instance de FileTimeTable dont les données aplaties ont été obtenues à partir des fichiers
     * se trouvant dans le dossier dont le chemin d'accès est donné, en faisant l'hypothèse que ce dossier est organisé
     * de la même manière que le dossier timetable de l'archive fournie en exemple
     *
     * @param directory le chemin d'accès vers le dossier timetable
     * @return une nouvelle instance de FileTimeTable dont les données aplaties ont été obtenues à partir des fichiers
     * se trouvant dans le dossier dont le chemin d'accès est donné
     * @throws IOException en cas d'erreur d'entrée/sortie
     */
    public static TimeTable in(Path directory) throws IOException {
        final Path stringsPath = directory.resolve("strings.txt");
        final Path stationsPath = directory.resolve("stations.bin");
        final Path stationAliasesPath = directory.resolve("station-aliases.bin");
        final Path platformsPath = directory.resolve("platforms.bin");
        final Path routesPath = directory.resolve("routes.bin");
        final Path transfersPath = directory.resolve("transfers.bin");


        List<String> stringTable = List.copyOf(Files.readAllLines(stringsPath, StandardCharsets.ISO_8859_1));

        ByteBuffer stationsBuffer = mapFile(stationsPath);
        ByteBuffer stationAliasesBuffer = mapFile(stationAliasesPath);
        ByteBuffer platformsBuffer = mapFile(platformsPath);
        ByteBuffer routesBuffer = mapFile(routesPath);
        ByteBuffer transfersBuffer = mapFile(transfersPath);

        Stations stations = new BufferedStations(stringTable, stationsBuffer);
        StationAliases stationAliases = new BufferedStationAliases(stringTable, stationAliasesBuffer);
        Platforms platforms = new BufferedPlatforms(stringTable, platformsBuffer);
        Routes routes = new BufferedRoutes(stringTable, routesBuffer);
        Transfers transfers = new BufferedTransfers(transfersBuffer);

        return new FileTimeTable(directory, stringTable, stations, stationAliases, platforms, routes, transfers);
    }

    /**
     * Mappe en mémoire le fichier spécifié en lecture seule.
     *
     * @param file le chemin vers le fichier à mapper
     * @return un ByteBuffer en lecture seule contenant l'intégralité du fichier
     * @throws IOException si une erreur d'entrée/sortie survient lors du mappage
     */
    private static ByteBuffer mapFile(Path file) throws IOException {
        try (FileChannel fc = FileChannel.open(file, StandardOpenOption.READ)) {
            return fc.map(FileChannel.MapMode.READ_ONLY, 0, fc.size());
        }
    }

    /**
     * Retourne les gares indexées de l'horaire
     *
     * @return les gares indexées de l'horaire
     */
    public Stations stations() {
        return this.stations;
    }

    /**
     * Retourne les noms alternatifs indexés des gares de l'horaire
     *
     * @return les noms alternatifs indexés des gares de l'horaire
     */
    public StationAliases stationAliases() {
        return this.stationAliases;
    }

    /**
     * Retourne les voies/quais indexées de l'horaire
     *
     * @return les voies/quais indexées de l'horaire
     */
    public Platforms platforms() {
        return this.platforms;
    }

    /**
     * Retourne les lignes indexées de l'horaire
     *
     * @return les lignes indexées de l'horaire
     */
    public Routes routes() {
        return this.routes;
    }

    /**
     * Retourne les changements indexés de l'horaire
     *
     * @return les changements indexés de l'horaire
     */
    public Transfers transfers() {
        return this.transfers;
    }

    /**
     * Retourne les courses indexées de l'horaire actives le jour donné
     *
     * @param date du jour
     * @return les courses indexées de l'horaire actives le jour donné
     */
    public Trips tripsFor(LocalDate date) {
        Path tripsPath = directory.resolve(date.toString()).resolve("trips.bin");
        try {
            ByteBuffer buffer = mapFile(tripsPath);
            return (buffer != null) ? new BufferedTrips(stringTable, buffer) : null;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Retourne les liaisons indexées de l'horaire actives le jour donné
     *
     * @param date le jour
     * @return les liaisons indexées de l'horaire actives le jour donné
     * @throws UncheckedIOException si une erreur d'entrée/sortie se produit lors de la lecture des fichiers.
     */
    public Connections connectionsFor(LocalDate date) {
        Path datePath = directory.resolve(date.toString());
        Path connectionsPath = datePath.resolve("connections.bin");
        Path connectionsSuccPath = datePath.resolve("connections-succ.bin");

        try {
            ByteBuffer connectionsBuffer = mapFile(connectionsPath);
            ByteBuffer connectionsSuccBuffer = mapFile(connectionsSuccPath);

            return new BufferedConnections(connectionsBuffer, connectionsSuccBuffer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
