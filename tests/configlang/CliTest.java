package configlang;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class CliTest {
    private record Result(int status, String output, String error) { }

    private static Result execute(String text, String... arguments) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        ByteArrayInputStream input = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
        int status = Main.execute(arguments, input,
                new PrintStream(output, true, StandardCharsets.UTF_8),
                new PrintStream(errors, true, StandardCharsets.UTF_8));
        return new Result(status, output.toString(StandardCharsets.UTF_8), errors.toString(StandardCharsets.UTF_8));
    }

    @Test
    void readsStdinAndWritesYaml() {
        Result result = execute("$[a: 2.5]");
        assertEquals(0, result.status());
        assertEquals("", result.error());
        assertEquals(Map.of("a", 2.5), new Yaml().load(result.output()));
    }

    @Test
    void emitsNoPartialOutputOnSyntaxError() {
        Result result = execute("$[a: 1., b: @]");
        assertEquals(1, result.status());
        assertEquals("", result.output());
        assertTrue(result.error().contains("line 1, column"));
        assertFalse(result.error().contains("Exception"));
    }

    @Test
    void emitsNoPartialOutputOnSemanticError() {
        Result result = execute("set a = 1.; $[b: ?{unknown}]");
        assertEquals(1, result.status());
        assertEquals("", result.output());
        assertTrue(result.error().contains("Undefined constant"));
    }

    @Test
    void showsHelp() {
        Result result = execute("", "--help");
        assertEquals(0, result.status());
        assertTrue(result.output().contains("input.conf"));
    }

    @Test
    void rejectsArguments() {
        Result result = execute("1.0", "--unknown");
        assertEquals(2, result.status());
        assertEquals("", result.output());
    }

    @Test
    void translatesThreeDomainExamples() throws Exception {
        for (String name : new String[] {"server", "physics", "budget"}) {
            String input = Files.readString(Path.of("examples", name + ".conf"));
            Result result = execute(input);
            assertEquals(0, result.status(), result.error());
            assertTrue(new Yaml().load(result.output()) instanceof Map);
        }
    }

    @Test
    void computesPhysicsExampleEnergy() throws Exception {
        String input = Files.readString(Path.of("examples", "physics.conf"));
        Map<?, ?> result = new Yaml().load(execute(input).output());
        assertEquals(28.0, ((Number) result.get("energy")).doubleValue());
    }

    @Test
    void computesBudgetExampleBalance() throws Exception {
        String input = Files.readString(Path.of("examples", "budget.conf"));
        Map<?, ?> result = new Yaml().load(execute(input).output());
        assertEquals(35000.0, ((Number) result.get("balance")).doubleValue());
    }

    @Test
    void computesServerExampleConnections() throws Exception {
        String input = Files.readString(Path.of("examples", "server.conf"));
        Map<?, ?> result = new Yaml().load(execute(input).output());
        Map<?, ?> limits = (Map<?, ?>) result.get("limits");
        assertEquals(1024.0, ((Number) limits.get("connections")).doubleValue());
    }
}
