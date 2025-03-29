package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.timetable.TimeTable;
import ch.epfl.rechor.timetable.mapped.FileTimeTable;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Time;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MyJourneyExtractorTest {
    
    public static Profile readProfile(TimeTable timeTable, LocalDate date, int arrStationId) throws IOException {
        Path path = Path.of("C:\\Users\\elgug\\rechor_skeleton\\timetable\\" + "profile_" + date + "_" + arrStationId + ".txt");
        System.out.println(path);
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
        try {
            TimeTable t = FileTimeTable.in(Path.of("timetable"));
            LocalDate date = LocalDate.of(2025, Month.MARCH, 18);
            Profile p = readProfile(t, date, 11486);
            
            List<Journey> js = JourneyExtractor.journeys(p, 7872);

            System.out.println("");

            //String j = JourneyIcalConverter.toIcalendar(js.get(32));
            //System.out.println(j);
        } catch (Exception e) {
            //e.printStackTrace();  
            fail(e.getMessage());
            
        }
        
    }

    @Test
    void debug(){
        System.err.println("debug");
    }
}
