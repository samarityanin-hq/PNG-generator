package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.chaos.game.ChaosGame;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.RawConfig;
import academy.moodcover.image.PixelBuffer;
import academy.moodcover.render.FlameRenderer;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ParallelRendererTest {
    @Test
    void matchesSequentialMergeWithUnevenWorkload() {
        RawConfig raw = new RawConfig();
        raw.setWidth(80);
        raw.setHeight(80);
        raw.setThreads(3);
        raw.setIterations(302L);
        raw.setSymLevel(4);
        raw.setGamma(2.2);
        var config = ConfigResolver.resolve(raw, new RawConfig());

        // Две оставшиеся итерации должны попасть в первые две траектории.
        Random seeds = new Random(config.seed());
        PixelBuffer expected = new PixelBuffer(80, 80);
        for (int count : new int[] {101, 101, 100}) {
            new ChaosGame(config, new Random(seeds.nextLong())).run(expected, count);
        }
        var actual = FlameRenderer.multiThreadRender(config, new Random(config.seed()));
        assertThat(actual.getRGB(0, 0, 80, 80, null, 0, 80))
                .isEqualTo(expected.toImage(2.2).getRGB(0, 0, 80, 80, null, 0, 80));
    }
}
