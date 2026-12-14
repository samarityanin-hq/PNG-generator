package academy.moodcover;

import academy.moodcover.cli.Cli;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {}

    public static void main(String[] args) throws IOException {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        CommandLine cli = Cli.create(System.err);
        int exit = cli.execute(args);
        System.exit(exit);
    }
}
