package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import academy.moodcover.cli.Cli;
import academy.moodcover.config.Config;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.RawConfig;
import academy.moodcover.render.FlameRenderer;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Обязательные тесты: многопоточность и benchmark. */
@DisplayName("MR3. Многопоточность и benchmark")
@Timeout(30)
class MultithreadingTest {
    @TempDir
    Path temp;

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    @DisplayName("Рендер на {0} потоках завершается успешно и даёт непустое изображение")
    void multithreadedRenderProducesNonEmptyImage(int threads) {
        Config config = config(threads);
        BufferedImage image = FlameRenderer.multiThreadRender(config, new Random(config.seed()));
        assertThat(image.getWidth()).isEqualTo(config.width());
        assertThat(image.getHeight()).isEqualTo(config.height());
        assertThat(Arrays.stream(pixels(image)).anyMatch(rgb -> (rgb & 0xFFFFFF) != 0))
                .isTrue();
    }

    @Test
    @DisplayName("Многопоточный рендер не приводит к исключениям конкурентного доступа")
    void noConcurrencyExceptions() throws InterruptedException {
        Config config = config(4);
        Callable<BufferedImage> render = () -> FlameRenderer.multiThreadRender(config, new Random(config.seed()));
        try (var pool = Executors.newFixedThreadPool(3)) {
            for (var job : pool.invokeAll(List.of(render, render, render))) {
                BufferedImage image = assertDoesNotThrow(() -> job.get());
                assertThat(Arrays.stream(pixels(image)).anyMatch(rgb -> (rgb & 0xFFFFFF) != 0))
                        .isTrue();
            }
        }
    }

    @Test
    @DisplayName("Одинаковые конфиг, seed и число потоков дают одинаковый результат")
    void resultIsReproducibleForFixedThreadCount() {
        Config config = config(4);
        int[] first = pixels(FlameRenderer.multiThreadRender(config, new Random(config.seed())));
        int[] second = pixels(FlameRenderer.multiThreadRender(config, new Random(config.seed())));
        assertThat(second).containsExactly(first);
    }

    @Test
    @DisplayName("Benchmark-отчёт содержит строки для 1, 2, 4 и 8 потоков со временем и speedup")
    void benchmarkReportHasAllThreadCounts() throws IOException {
        Path config = temp.resolve("input.json");
        Path report = temp.resolve("benchmark.md");
        Path png = temp.resolve("cover.png");
        new ObjectMapper()
                .writeValue(
                        config.toFile(),
                        Map.of("width", 96, "height", 64, "iterations", 4000, "seed", 42, "output", png.toString()));
        int exit = Cli.create(System.err)
                .execute(
                        "benchmark",
                        "--config",
                        config.toString(),
                        "--threads",
                        "1,2,4,8",
                        "--output",
                        report.toString());
        assertThat(exit).isZero();
        assertThat(png).isNotEmptyFile();
        String text = Files.readString(report);
        assertThat(text).contains("input.json", "42", "cover.png", "Time ms", "Speedup");
        var rows = text.lines().filter(line -> line.matches("\\| \\d+ .*")).toList();
        assertThat(rows).hasSize(4);
        for (int i = 0; i < rows.size(); i++) {
            String[] cells = rows.get(i).split("\\|");
            assertThat(Integer.parseInt(cells[1].trim())).isEqualTo(1 << i);
            assertThat(Double.parseDouble(cells[2].trim())).isPositive();
            double speedup = Double.parseDouble(cells[3].trim());
            assertThat(speedup).isFinite().isNotNegative();
            if (i == 0) {
                assertThat(speedup).isEqualTo(1.0);
            }
        }
    }

    private static Config config(int threads) {
        RawConfig raw = new RawConfig();
        raw.setWidth(96);
        raw.setHeight(64);
        raw.setIterations(10_003L);
        raw.setSeed(42L);
        raw.setThreads(threads);
        return ConfigResolver.resolve(raw, new RawConfig());
    }

    private static int[] pixels(BufferedImage image) {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }
}
