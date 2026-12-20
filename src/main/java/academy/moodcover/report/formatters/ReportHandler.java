package academy.moodcover.report.formatters;

import academy.moodcover.benchmark.BenchmarkResult;
import com.fasterxml.jackson.core.JsonProcessingException;

public interface ReportHandler {
    String render(BenchmarkResult result) throws JsonProcessingException;
}
