package academy.moodcover;

import academy.moodcover.cli.Cli;
import java.io.IOException;
import picocli.CommandLine;

/** Точка входа в MoodCover. */
public final class Main {

    private Main() {}

    public static void main(String[] args) throws IOException {
        System.out.printf("Аргументы запуска: %s%n", String.join(" ", args));

        CommandLine cli = Cli.create(System.err);
        int exit = cli.execute(args);
        System.exit(exit);
    }
}
