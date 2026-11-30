package configlang;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Map;
import java.util.function.BinaryOperator;

public final class Arithmetic {
    private static final int MAX_POWER = 1000;
    private static final Map<String, BinaryOperator<BigDecimal>> OPERATIONS = Map.of(
            "+", BigDecimal::add, "-", BigDecimal::subtract,
            "*", BigDecimal::multiply, "pow", Arithmetic::power);

    private Arithmetic() { }

    public static BigDecimal apply(String name, Object left, Object right) {
        if (!(left instanceof BigDecimal first) || !(right instanceof BigDecimal second)) {
            throw new ConfigException("Arithmetic requires two numeric operands");
        }
        BinaryOperator<BigDecimal> operation = OPERATIONS.get(name);
        if (operation == null) {
            throw new ConfigException("Unknown operation: " + name);
        }
        try {
            return operation.apply(first, second);
        } catch (ArithmeticException exception) {
            throw new ConfigException("Invalid arithmetic or numeric range exceeded");
        }
    }

    private static BigDecimal power(BigDecimal base, BigDecimal exponent) {
        if (exponent.abs().compareTo(BigDecimal.valueOf(MAX_POWER)) > 0) {
            throw new ArithmeticException("Exponent is too large");
        }
        if (exponent.stripTrailingZeros().scale() <= 0) {
            int integer = exponent.intValueExact();
            if (base.signum() == 0 && integer <= 0) {
                throw new ArithmeticException("Undefined power");
            }
            if (integer < 0) {
                return BigDecimal.ONE.divide(base.pow(-integer), MathContext.DECIMAL128);
            }
            return base.pow(integer);
        }
        double result = StrictMath.pow(base.doubleValue(), exponent.doubleValue());
        if (!Double.isFinite(result)) {
            throw new ArithmeticException("Non-finite power");
        }
        return BigDecimal.valueOf(result);
    }
}
