package academy.moodcover;

import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.RawConfig;
import academy.moodcover.render.FlameRenderer;
import academy.moodcover.render.PngWriter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в MoodCover. */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {}

    public static void main(String[] args) throws IOException {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));
        Random random = new Random(25532111231L);

        RawConfig config = ConfigLoader.loadConfig(Path.of("config/chill.example1.json"));
        BufferedImage image = FlameRenderer.render(config, random);
        PngWriter.write(image, Path.of(config.getOutput()));
        System.out.println("Картинка сгенерирована в: " + config.getOutput());
        System.exit(0);
    }
}
