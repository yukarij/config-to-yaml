package configlang;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class ExpressionTest {
    @ParameterizedTest
    @CsvSource(value = {
        "?{+ 2 3}|5", "?{- 2 3}|-1", "?{* 2 3}|6", "?{pow 2 3}|8",
        "?{pow(2, 3)}|8", "?{+ 0.1 0.2}|0.3", "?{pow 2 ?{- 0 1}}|0.5",
        "?{pow 4 0.5}|2", "?{* ?{+ 2 3} ?{- 8 4}}|20"
    }, delimiter = '|')
    void computesPrefixExpressions(String input, String expected) {
        BigDecimal result = (BigDecimal) Translator.evaluate(input);
        assertEquals(0, new BigDecimal(expected).compareTo(result));
    }

    @Test
    void evaluatesExpressionInsideNestedDictionary() {
        String input = "$[a: $[b: ?{pow ?{+ 1 1} 3}]]";
        assertEquals(Map.of("a", Map.of("b", new BigDecimal("8"))), Translator.evaluate(input));
    }
}
