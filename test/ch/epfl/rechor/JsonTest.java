package ch.epfl.rechor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class JsonTest {

    @Test
    void testJString() {
        Json json = new Json.JString("womp womp");
        assertEquals("\"womp womp\"", json.toString());
    }

    @Test
    void testJNumber() {
        Json json = new Json.JNumber(444.4);
        assertEquals("444.4", json.toString());
    }

    @Test
    void testJObject() {
        Json json = new Json.JObject(Map.of(
            "name", new Json.JString("sung jin woo"),
            "aura", new Json.JNumber(69.69)
        ));
        String result = json.toString();
        assertTrue(
            result.equals("{\"name\":\"sung jin woo\",\"aura\":69.69}") ||
            result.equals("{\"aura\":69.69,\"name\":\"sung jin woo\"}")
        );
    }

    @Test
    void testJArray() {
        Json json = new Json.JArray(List.of(
            new Json.JString("league of legends"),
            new Json.JNumber(414.0)
        ));
        assertEquals("[\"league of legends\",414.0]", json.toString());
    }
}
