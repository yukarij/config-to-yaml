package configlang;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class Main {
    private Main() { }

    public static void main(String[] arguments) {
        System.exit(execute(arguments, System.in, System.out, System.err));
    }

    public static int execute(String[] arguments, InputStream input,
                              PrintStream output, PrintStream errors) {
        if (arguments.length == 1 && arguments[0].equals("--help")) {
            output.println("Usage: java -jar config-to-yaml.jar < input.conf > output.yaml");
            return 0;
        }
        if (arguments.length != 0) {
            errors.println("Error: expected stdin, no file arguments; use --help");
            return 2;
        }
        try {
            String text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            String yaml = Translator.translate(text);
            output.print(yaml);
            return 0;
        } catch (ConfigException | IOException exception) {
            errors.println("Error: " + exception.getMessage());
            return 1;
        } catch (StackOverflowError error) {
            errors.println("Error: input nesting exceeds the available stack");
            return 1;
        }
    }
}
