package academy.moodcover.render;

import academy.moodcover.chaos.game.ChaosGame;
import academy.moodcover.config.Config;
import academy.moodcover.image.PixelBuffer;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class FlameRenderer {
    private FlameRenderer() {}

    public static BufferedImage render(Config config, Random random) {
        PixelBuffer buffer = new PixelBuffer(config.width(), config.height());
        ChaosGame game = new ChaosGame(config, random);
        game.run(buffer, config.iterations());

        return buffer.toImage(config.gamma());
    }

    public static BufferedImage multiThreadRender(Config config, Random random) {
        List<Callable<PixelBuffer>> jobs = new ArrayList<>();
        long iterations = config.iterations() / config.threads();
        long remainder = config.iterations() % config.threads();

        try (var pool = Executors.newFixedThreadPool(config.threads())) {
            for (int i = 0; i < config.threads(); i++) {
                long taskIterations = iterations + (i < remainder ? 1 : 0);
                jobs.add(runChaosGame(config, random.nextLong(), taskIterations));
            }

            List<Future<PixelBuffer>> doneJobs = pool.invokeAll(jobs);
            PixelBuffer finalBuffer = new PixelBuffer(config.width(), config.height());

            for (Future<PixelBuffer> future : doneJobs) {
                finalBuffer.merge(future.get());
            }

            return finalBuffer.toImage(config.gamma());

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private static Callable<PixelBuffer> runChaosGame(Config config, long seed, long iterations) {
        return () -> {
            PixelBuffer buffer = new PixelBuffer(config.width(), config.height());
            ChaosGame game = new ChaosGame(config, new Random(seed));
            game.run(buffer, iterations);
            return buffer;
        };
    }
}
