package academy.moodcover.service;

import academy.moodcover.config.Config;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.ConfigValidator;
import academy.moodcover.config.RawConfig;
import academy.moodcover.render.FlameRenderer;
import academy.moodcover.render.PngWriter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MoodCoverService {
    private static final Logger LOG = LoggerFactory.getLogger(MoodCoverService.class);
    private static final int ERROR_EXIT_CODE = 1;
    private static final int SUCCESS_EXIT_CODE = 0;

    private MoodCoverService() {}

    public static int generate(RawConfig cli, RawConfig json) {
        Config config = ConfigResolver.resolve(cli, json);
        ConfigValidator.validate(config);
        BufferedImage image = FlameRenderer.render(config, new Random(config.seed()));
        try {
            PngWriter.write(image, config.output());
        } catch (IOException e) {
            LOG.error("Не удалось сохранить PNG в {}: {}", config.output(), e.getMessage());
            return ERROR_EXIT_CODE;
        }
        System.out.println("Изображение сохранено в " + config.output());
        LOG.debug(
                "Генерация завершена. Seed: {}, итераций: {}, пресет: {}",
                config.seed(),
                config.iterations(),
                config.preset());
        return SUCCESS_EXIT_CODE;
    }
}
