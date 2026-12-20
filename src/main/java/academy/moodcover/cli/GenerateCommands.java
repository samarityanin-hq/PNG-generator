package academy.moodcover.cli;

import academy.moodcover.cli.converter.AffineParamsCliConverter;
import academy.moodcover.cli.converter.FlameFunctionCliConverter;
import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.RawConfig;
import academy.moodcover.service.MoodCoverService;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;

@CommandLine.Command(description = "параметры утилиты", mixinStandardHelpOptions = true)
public class GenerateCommands implements Callable<Integer> {

    @Option(
            names = {"-w", "--width"},
            description = "Ширина выходной картинки")
    private @Nullable Integer width;

    @Option(
            names = {"-H", "--height"},
            description = "Высота выходной картинки")
    private @Nullable Integer height;

    @Option(
            names = {"-i", "--iterations"},
            description = "Кол-во итераций алгоритма chaos game")
    private @Nullable Long iterations;

    @Option(
            names = {"-o", "--output"},
            description = "Путь сохранения картинки")
    private @Nullable String output;

    @Option(
            names = {"-t", "--threads"},
            description = "Кол-во потоков которое будет использовано при генерации картинки")
    private @Nullable Integer threads;

    @Option(
            names = {"-s", "--seed"},
            description = "seed для генерации")
    private @Nullable Long seed;

    @Option(
            names = {"-f", "--functions"},
            description = "функции нелинейных преобразований формат ввода swirl:1.0,horseshoe:0.8",
            split = ",",
            converter = FlameFunctionCliConverter.class)
    private @Nullable List<FlameFunction> functions;

    @Option(
            names = {"-ap", "--affine-params"},
            description = "аффинные преобразования формат ввода a,b,c,d,e,f; a,b...",
            split = ";",
            converter = AffineParamsCliConverter.class)
    private @Nullable List<AffineParam> affineParams;

    @Option(
            names = {"-c", "--config"},
            description = "Путь файла конфигурации")
    private @Nullable String configPath;

    @Option(names = "--preset", description = "Пресеты настроений")
    private @Nullable String preset;

    @Option(names = "--palette", description = "Пресеты палитр")
    private @Nullable String palette;

    @Option(
            names = {"-g", "--gamma"},
            description = "Уровень гамма коррекции")
    private @Nullable Double gamma;

    @Option(
            names = {"-al", "--assymetry-level"},
            description = "Уровень гамма коррекции")
    private @Nullable Integer symLevel;

    @Override
    public Integer call() {
        RawConfig json = configPath == null ? new RawConfig() : ConfigLoader.loadConfig(Path.of(configPath));
        RawConfig cli = toRawConfig();

        return MoodCoverService.generate(cli, json);
    }

    public RawConfig toRawConfig() {
        return new RawConfig(
                width,
                height,
                iterations,
                seed,
                threads,
                output,
                preset,
                palette,
                functions,
                affineParams,
                gamma,
                symLevel);
    }
}
