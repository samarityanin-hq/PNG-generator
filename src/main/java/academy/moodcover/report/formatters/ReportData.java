package academy.moodcover.report.formatters;

import academy.moodcover.benchmark.BenchmarkResult;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

record ReportData(String config, long seed, String pngPath, List<Row> results) {
    private static final double NANOS_PER_MILLISECOND = TimeUnit.MILLISECONDS.toNanos(1);

    record Row(int threads, double timeMs, double speedup) {}

    static ReportData from(BenchmarkResult result) {
        Map<Integer, Duration> times = result.timeForEachThread();
        Duration baseline = Objects.requireNonNull(times.get(1), "Нужен замер на одном потоке");
        List<Row> rows = times.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    long nanos = entry.getValue().toNanos();
                    if (nanos <= 0) {
                        throw new IllegalArgumentException("Время замера должно быть положительным");
                    }
                    return new Row(entry.getKey(), nanos / NANOS_PER_MILLISECOND, (double) baseline.toNanos() / nanos);
                })
                .toList();
        return new ReportData(result.config(), result.seed(), result.pngPath(), rows);
    }
}
