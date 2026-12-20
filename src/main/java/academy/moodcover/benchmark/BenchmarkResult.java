package academy.moodcover.benchmark;

import java.time.Duration;
import java.util.Map;

public record BenchmarkResult(String config, Long seed, Map<Integer, Duration> timeForEachThread, String pngPath) {}
