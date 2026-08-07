package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class MyJourneyExtractorTest {

    // Répertoire contenant des fichiers de profil pré-calculés (fixtures), utilisés pour
    // vérifier JourneyExtractor sans passer par Router. Configurable via la variable
    // d'environnement RECHOR_PROFILE_FIXTURES_DIR pour ne pas dépendre d'un chemin machine.
    private static Path profileFixturePath(LocalDate date, int arrStationId) {
        String fixturesDir = System.getenv().getOrDefault("RECHOR_PROFILE_FIXTURES_DIR", "test/resources/profiles");
        return Path.of(fixturesDir, "profile_" + date + "_" + arrStationId + ".txt");
    }

    public static Profile readProfile(TimeTable timeTable, LocalDate date, int arrStationId) throws IOException {
        Path path = profileFixturePath(date, arrStationId);
        try (BufferedReader r = Files.newBufferedReader(path)) {
            Profile.Builder profileB = new Profile.Builder(timeTable, date, arrStationId);
            int stationId = -1;
            String line;
            while ((line = r.readLine()) != null) {
                stationId += 1;
                if (line.isEmpty()) continue;
                    ParetoFront.Builder frontB = new ParetoFront.Builder();
                for (String t : line.split(","))
                    frontB.add(Long.parseLong(t, 16));
                    profileB.setForStation(stationId, frontB);
            }
            return profileB.build();
        }
    }

    @Test
    void test() {
        LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
        assumeTrue(Files.exists(profileFixturePath(date, 11486)),
                "Fixture de profil absente (voir RECHOR_PROFILE_FIXTURES_DIR) : test ignoré");
        try {
            TimeTable t = FileTimeTable.in(Path.of("timetable"));
            Profile p = readProfile(t, date, 11486);
            
            List<Journey> js = JourneyExtractor.journeys(p, 7872);
            JourneyIcalConverter.toIcalendar(js.get(32));
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}