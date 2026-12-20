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
        BufferedImage image = null;
        if (config.threads() == 1) {
            LOG.info("Запущена генерация с 1 потоком");
            image = FlameRenderer.render(config, new Random(config.seed()));
        } else {
            LOG.info("Запущена генерация с {} потокоми", config.threads());
            image = FlameRenderer.multiThreadRender(config, new Random(config.seed()));
        }

        try {
            PngWriter.write(image, config.output());
        } catch (IOException e) {
            LOG.error("Не удалось сохранить PNG в {}: {}", config.output(), e.getMessage());
            return ERROR_EXIT_CODE;
        }
        LOG.info("Изображение сохранено в {}", config.output());
        LOG.info(
                "Генерация завершена. Seed: {}, итераций: {}, пресет: {}",
                config.seed(),
                config.iterations(),
                config.preset());
        return SUCCESS_EXIT_CODE;
    }
}
