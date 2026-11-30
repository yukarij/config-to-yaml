package configlang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ErrorTest {
    @ParameterizedTest
    @ValueSource(strings = {
        "1", "-1.0", ".5", "1e3", "1.0 2.0", "$[a: 1. b: 2.]", "$[a: 1.",
        "$[a: 1.,,]", "$[a1: 1.]", "$[_a: 1.]", "$[a: \"text\"]",
        "set a = 1.", "set a = 1;", "set a = 1.; set b = ;",
        "?{+ 1}", "?{+ 1 2 3}", "?{/ 1 2}", "?{pow(2)}", "1. # comment"
    })
    void rejectsInvalidSyntax(String input) {
        ConfigException error = assertThrows(ConfigException.class, () -> Translator.evaluate(input));
        assertTrue(error.getMessage().contains("Syntax error"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", " \n ", "$[a: 1., a: 2.]", "set a = 1.; set a = 2.;",
        "?{missing}", "set a = ?{b}; set b = 1.;", "set obj = $[]; ?{+ obj 1}",
        "?{pow 0 0}", "?{pow ?{- 0 1} 0.5}", "?{pow 10 2000}", "?{unknown 1 2}"
    })
    void rejectsInvalidSemantics(String input) {
        assertThrows(ConfigException.class, () -> Translator.evaluate(input));
    }

    @Test
    void reportsSyntaxPosition() {
        ConfigException error = assertThrows(ConfigException.class, () -> Translator.evaluate("$[\na: @]"));
        assertTrue(error.getMessage().contains("line 2, column"));
    }

    @Test
    void reportsSemanticPosition() {
        String input = "$[\na: ?{missing}]";
        ConfigException error = assertThrows(ConfigException.class, () -> Translator.evaluate(input));
        assertTrue(error.getMessage().contains("line 2, column"));
    }
}
