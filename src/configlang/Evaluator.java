package configlang;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.antlr.v4.runtime.ParserRuleContext;
import configlang.syntax.ConfigLangBaseVisitor;
import configlang.syntax.ConfigLangParser;

public final class Evaluator extends ConfigLangBaseVisitor<Object> {
    private final Map<String, Object> constants = new LinkedHashMap<>();

    @Override
    public Object visitProgram(ConfigLangParser.ProgramContext context) {
        for (ConfigLangParser.DeclarationContext declaration : context.declaration()) {
            visit(declaration);
        }
        if (context.value() != null) {
            return visit(context.value());
        }
        if (constants.isEmpty()) {
            throw fail(context, "Input must contain a value or declarations");
        }
        return new LinkedHashMap<>(constants);
    }

    @Override
    public Object visitDeclaration(ConfigLangParser.DeclarationContext context) {
        String name = context.name().getText();
        if (constants.containsKey(name)) {
            throw fail(context, "Constant already defined: " + name);
        }
        Object value = visit(context.value());
        constants.put(name, value);
        return value;
    }

    @Override
    public Object visitNumericValue(ConfigLangParser.NumericValueContext context) {
        return new BigDecimal(context.NUMBER().getText());
    }

    @Override
    public Object visitDictionaryValue(ConfigLangParser.DictionaryValueContext context) {
        return visit(context.dictionary());
    }

    @Override
    public Object visitDictionary(ConfigLangParser.DictionaryContext context) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (ConfigLangParser.PairContext pair : context.pair()) {
            String name = pair.name().getText();
            if (result.containsKey(name)) {
                throw fail(pair, "Duplicate dictionary key: " + name);
            }
            result.put(name, visit(pair.value()));
        }
        return result;
    }

    @Override
    public Object visitExpressionValue(ConfigLangParser.ExpressionValueContext context) {
        return visit(context.expression());
    }

    @Override
    public Object visitExpression(ConfigLangParser.ExpressionContext context) {
        return visit(context.calculation());
    }

    @Override
    public Object visitBinary(ConfigLangParser.BinaryContext context) {
        return compute(context.operation().getText(), context.operand(0), context.operand(1), context);
    }

    @Override
    public Object visitCall(ConfigLangParser.CallContext context) {
        return compute(context.name().getText(), context.operand(0), context.operand(1), context);
    }

    private Object compute(String name, ParserRuleContext left,
                           ParserRuleContext right, ParserRuleContext context) {
        Object first = visit(left);
        Object second = visit(right);
        try {
            return Arithmetic.apply(name, first, second);
        } catch (ConfigException exception) {
            throw fail(context, exception.getMessage());
        }
    }

    @Override
    public Object visitReference(ConfigLangParser.ReferenceContext context) {
        return reference(context.name().getText(), context);
    }

    @Override
    public Object visitNameOperand(ConfigLangParser.NameOperandContext context) {
        return reference(context.name().getText(), context);
    }

    private Object reference(String name, ParserRuleContext context) {
        if (!constants.containsKey(name)) {
            throw fail(context, "Undefined constant: " + name);
        }
        return constants.get(name);
    }

    @Override
    public Object visitLiteral(ConfigLangParser.LiteralContext context) {
        return new BigDecimal(context.NUMBER().getText());
    }

    @Override
    public Object visitDecimalOperand(ConfigLangParser.DecimalOperandContext context) {
        return new BigDecimal(context.NUMBER().getText());
    }

    @Override
    public Object visitIntegerOperand(ConfigLangParser.IntegerOperandContext context) {
        return new BigDecimal(context.INTEGER().getText());
    }

    @Override
    public Object visitExpressionOperand(ConfigLangParser.ExpressionOperandContext context) {
        return visit(context.expression());
    }

    private static ConfigException fail(ParserRuleContext context, String message) {
        return new ConfigException(message + " at line " + context.getStart().getLine()
                + ", column " + (context.getStart().getCharPositionInLine() + 1));
    }
}
