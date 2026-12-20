package academy.moodcover.cli;

import static java.nio.charset.StandardCharsets.UTF_8;

import academy.moodcover.config.exceptions.ConfigLoadException;
import academy.moodcover.config.exceptions.ConfigValidationException;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import picocli.CommandLine;

public final class Cli {
    private static final int EXIT_CONFIG_ERROR = 1;
    private static final int EXIT_UNEXPECTED = 3;

    private Cli() {}

    public static CommandLine create(PrintStream err) {
        CommandLine cli = new CommandLine(new GenerateCommands());
        cli.addSubcommand("batch", new BatchCommands());
        cli.addSubcommand("benchmark", new BenchmarkCommands());
        cli.setErr(new PrintWriter(new BufferedWriter(new OutputStreamWriter(err, UTF_8)), true));
        cli.setExecutionExceptionHandler(Cli::handleExceptions);
        return cli;
    }

    private static int handleExceptions(Exception e, CommandLine commandLine, CommandLine.ParseResult parseRes) {
        commandLine.getErr().println("Error: " + e.getMessage());
        if (e instanceof ConfigLoadException
                || e instanceof ConfigValidationException
                || e instanceof java.nio.file.InvalidPathException) {
            return EXIT_CONFIG_ERROR;
        }

        return EXIT_UNEXPECTED;
    }
}
