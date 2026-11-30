package configlang;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import configlang.syntax.ConfigLangLexer;
import configlang.syntax.ConfigLangParser;

public final class Translator {
    private Translator() { }

    public static Object evaluate(String input) {
        SyntaxErrors errors = new SyntaxErrors();
        ConfigLangLexer lexer = new ConfigLangLexer(CharStreams.fromString(input));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);
        ConfigLangParser parser = new ConfigLangParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errors);
        ConfigLangParser.ProgramContext tree = parser.program();
        return new Evaluator().visitProgram(tree);
    }

    public static String translate(String input) {
        Object value = evaluate(input);
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setAllowUnicode(true);
        return new Yaml(options).dump(value);
    }
}
