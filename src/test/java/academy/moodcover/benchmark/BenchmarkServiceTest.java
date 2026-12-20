package academy.moodcover.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.config.Defaults;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BenchmarkServiceTest {
    @Test
    void addsBaselineOnceAndPreservesRequestedOrder(@TempDir Path temp) throws IOException {
        Path config = temp.resolve("input.json");
        Path png = temp.resolve("cover.png");
        new ObjectMapper()
                .writeValue(
                        config.toFile(),
                        Map.of("width", 48, "height", 48, "iterations", 1000, "output", png.toString()));
        BenchmarkResult result = BenchmarkService.start(List.of(4, 2, 4), config.toString());

        assertThat(result.timeForEachThread().keySet()).containsExactly(1, 4, 2);
        assertThat(result.timeForEachThread().values()).allMatch(Duration::isPositive);
        assertThat(result.seed()).isEqualTo(Defaults.SEED);
        assertThat(result.config()).isEqualTo(config.toString());
        assertThat(result.pngPath()).isEqualTo(png.toString());
        assertThat(png).isNotEmptyFile();
    }
}
