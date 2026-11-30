package configlang;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ConstantTest {
    @Test
    void evaluatesNumericConstant() {
        assertEquals(new BigDecimal("2.5"), Translator.evaluate("set rate = 2.5; ?{rate}"));
    }

    @Test
    void evaluatesDictionaryConstant() {
        String input = "set obj = $[a: 1.]; $[copy: ?{obj}]";
        assertEquals(Map.of("copy", Map.of("a", BigDecimal.ONE)), Translator.evaluate(input));
    }

    @Test
    void emitsDeclarationsWhenNoFinalValueExists() {
        String input = "set a = 1.; set b = 2.;";
        assertEquals(Map.of("a", BigDecimal.ONE, "b", new BigDecimal("2")), Translator.evaluate(input));
    }

    @Test
    void computesConstantsInDeclarationOrder() {
        String input = "set a = 2.; set b = ?{+ a 1}; $[result: ?{b}]";
        assertEquals(Map.of("result", new BigDecimal("3")), Translator.evaluate(input));
    }

    @Test
    void doesNotLeakConstantsBetweenTranslations() {
        Translator.evaluate("set a = 1.; ?{a}");
        assertThrows(ConfigException.class, () -> Translator.evaluate("?{a}"));
    }

    @Test
    void permitsOperationNamesAsConstants() {
        assertEquals(BigDecimal.ONE, Translator.evaluate("set pow = 1.; ?{pow}"));
        assertEquals(BigDecimal.ONE, Translator.evaluate("set set = 1.; ?{set}"));
    }
}
