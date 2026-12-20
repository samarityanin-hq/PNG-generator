package academy.moodcover.report.formatters;

import academy.moodcover.benchmark.BenchmarkResult;
import java.util.Locale;

public final class TXTformatter implements ReportHandler {
    @Override
    public String render(BenchmarkResult result) {
        ReportData data = ReportData.from(result);
        StringBuilder report = new StringBuilder("""
                MOOD COVER / Скорость рендера

                Конфигурация: %s
                Seed: %d
                PNG: %s

                 Threads          Time ms      Speedup
                --------  ---------------  -----------
                """.formatted(data.config(), data.seed(), data.pngPath()));
        for (var row : data.results()) {
            report.append(
                    String.format(Locale.ROOT, "%8d  %15.3f  %11.2f%n", row.threads(), row.timeMs(), row.speedup()));
        }
        return report.toString();
    }
}
