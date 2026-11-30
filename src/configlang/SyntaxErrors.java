package configlang;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public final class SyntaxErrors extends BaseErrorListener {
    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object symbol,
                            int line, int column, String message,
                            RecognitionException exception) {
        throw new ConfigException("Syntax error at line " + line
                + ", column " + (column + 1) + ": " + message);
    }
}
