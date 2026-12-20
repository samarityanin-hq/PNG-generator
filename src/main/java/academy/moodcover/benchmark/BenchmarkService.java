package academy.moodcover.benchmark;

import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.RawConfig;
import academy.moodcover.service.MoodCoverService;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BenchmarkService {
    private BenchmarkService() {}

    public static BenchmarkResult start(List<Integer> threads, String configPath) {
        RawConfig config = ConfigLoader.loadConfig(Path.of(configPath));

        Map<Integer, Duration> timeForEachThread = new LinkedHashMap<>();
        RawConfig cli = new RawConfig();
        timeForEachThread.put(1, measure(cli, config, 1));
        for (int count : threads) {
            if (!timeForEachThread.containsKey(count)) {
                timeForEachThread.put(count, measure(cli, config, count));
            }
        }

        var resolved = ConfigResolver.resolve(cli, config);
        return new BenchmarkResult(
                configPath,
                resolved.seed(),
                timeForEachThread,
                resolved.output().toString());
    }

    private static Duration measure(RawConfig cli, RawConfig config, int count) {
        cli.setThreads(count);
        long start = System.nanoTime();
        if (MoodCoverService.generate(cli, config) != 0) {
            throw new IllegalStateException("Не удалось сохранить PNG для замера на " + count + " потоках");
        }
        return Duration.ofNanos(System.nanoTime() - start);
    }
}
