package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.benchmark.BenchmarkResult;
import academy.moodcover.cli.Cli;
import academy.moodcover.report.ReportFactory;
import academy.moodcover.report.ReportFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReportTest {
    private final BenchmarkResult sample = new BenchmarkResult(
            "a&b.json", 42L, Map.of(4, Duration.ofMillis(4), 1, Duration.ofMillis(10)), "cover.png");

    @Test
    void jsonContainsOrderedNumericMeasurements() throws IOException {
        String report = ReportFactory.toReport(ReportFormat.JSON).render(sample);
        var rows = new ObjectMapper().readTree(report).get("results");
        assertThat(rows.get(0).get("threads").intValue()).isEqualTo(1);
        assertThat(rows.get(1).get("timeMs").doubleValue()).isEqualTo(4);
        assertThat(rows.get(1).get("speedup").doubleValue()).isEqualTo(2.5);
    }

    @ParameterizedTest
    @ValueSource(strings = {"md", "txt", "html"})
    void formattedReportsShowSpeedupAndPaths(String extension) throws IOException {
        String report = ReportFactory.toReport(ReportFormat.fromName(extension)).render(sample);
        assertThat(report)
                .contains("42", "cover.png", "1.00", "2.50", "html".equals(extension) ? "a&amp;b.json" : "a&b.json");
    }

    @ParameterizedTest
    @ValueSource(strings = {"md", "txt", "json", "html"})
    void cliWritesReport(String extension, @TempDir Path temp) throws IOException {
        Path config = temp.resolve("bench.json");
        Path png = temp.resolve("result.png");
        new ObjectMapper()
                .writeValue(
                        config.toFile(),
                        Map.of(
                                "width",
                                64,
                                "height",
                                64,
                                "iterations",
                                1000,
                                "preset",
                                "chill",
                                "output",
                                png.toString()));
        Path output = temp.resolve("reports/bench." + extension);
        int exit = Cli.create(System.err)
                .execute(
                        "benchmark",
                        "--config",
                        config.toString(),
                        "--threads",
                        "4,2,8",
                        "--output",
                        output.toString());
        assertThat(exit).isZero();
        assertThat(Files.readString(output)).contains("bench.json", "result.png");
        assertThat(png).isRegularFile();
    }
}
