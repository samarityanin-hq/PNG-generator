package academy.moodcover.report.formatters;

import academy.moodcover.benchmark.BenchmarkResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

public final class JsonFormatter implements ReportHandler {
    private static final ObjectWriter WRITER = new ObjectMapper().writerWithDefaultPrettyPrinter();

    @Override
    public String render(BenchmarkResult result) throws JsonProcessingException {
        return WRITER.writeValueAsString(ReportData.from(result)) + "\n";
    }
}
