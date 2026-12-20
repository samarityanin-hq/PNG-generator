package academy.moodcover.cli;

import academy.moodcover.benchmark.BenchmarkResult;
import academy.moodcover.benchmark.BenchmarkService;
import academy.moodcover.config.Defaults;
import academy.moodcover.report.ReportFactory;
import academy.moodcover.report.ReportFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;

@CommandLine.Command(description = "Бенчмарк многопоточной генерации изображения", mixinStandardHelpOptions = true)
public class BenchmarkCommands implements Callable<Integer> {
    @Option(
            names = {"-t", "--threads"},
            description = "список кол-ва потоков для бенчмарка",
            split = ",",
            arity = "1..*")
    private @Nullable List<Integer> threads;

    @Option(
            names = {"-c", "--config"},
            description = "Путь файла конфигурации")
    private @Nullable String configPath;

    @Option(
            names = {"-o", "--output"},
            description = "Путь сохранения отчета")
    private @Nullable String output;

    @Override
    public Integer call() throws Exception {
        if (threads == null) {
            threads = Defaults.DEFAULT_THREADS_FOR_BENCHMARK;
        }

        if (output == null) {
            output = "benchmark.md";
        }

        if (configPath == null) {
            configPath = "config/chill.example1.json";
        }

        ReportFormat format = ReportFormat.fromName(output);

        Path path = Path.of(output);
        if (Files.exists(path) && Files.isSameFile(path, Path.of(configPath))) {
            throw new IllegalArgumentException("Путь отчёта совпадает с файлом конфигурации");
        }
        BenchmarkResult result = BenchmarkService.start(threads, configPath);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, ReportFactory.toReport(format).render(result));
        return 0;
    }
}
