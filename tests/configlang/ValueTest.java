package configlang;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.yaml.snakeyaml.Yaml;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ValueTest {
    @ParameterizedTest
    @ValueSource(strings = {"0.0", "12.", "001.25", "123456.789"})
    void parsesDecimalForms(String input) {
        assertEquals(0, new BigDecimal(input).compareTo((BigDecimal) Translator.evaluate(input)));
    }

    @Test
    void parsesNestedDictionaries() {
        Map<?, ?> result = (Map<?, ?>) Translator.evaluate("$[a: 1., b: $[c: 2.5]]");
        assertEquals(new BigDecimal("2.5"), ((Map<?, ?>) result.get("b")).get("c"));
    }

    @Test
    void permitsEmptyDictionaryAndTrailingComma() {
        assertEquals(Map.of(), Translator.evaluate("$[]"));
        assertEquals(Map.of("a", BigDecimal.ONE), Translator.evaluate("$[a: 1.,]"));
    }

    @Test
    void preservesCaseAndReservedWordNames() {
        Map<?, ?> result = (Map<?, ?>) Translator.evaluate("$[a: 1., A: 2., set: 3.]");
        assertEquals(3, result.size());
        assertEquals(new BigDecimal("3"), result.get("set"));
    }

    @Test
    void acceptsWhitespace() {
        assertEquals(Map.of("a", BigDecimal.ONE), Translator.evaluate("\n $[ a :\t1. ] \n"));
    }

    @Test
    void emitsSafeYamlKeys() {
        String output = Translator.translate("$[yes: 1., null: $[on: 2.]]");
        Map<?, ?> result = new Yaml().load(output);
        assertTrue(result.containsKey("yes"));
        assertTrue(result.containsKey("null"));
        assertTrue(((Map<?, ?>) result.get("null")).containsKey("on"));
    }

    @Test
    void preservesDecimalPrecision() {
        String output = Translator.translate("$[exact: 0.1234567890123456789]");
        assertTrue(output.contains("0.1234567890123456789"));
    }
}
