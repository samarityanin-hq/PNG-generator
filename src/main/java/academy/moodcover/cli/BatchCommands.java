package academy.moodcover.cli;

import academy.moodcover.config.Preset;
import academy.moodcover.config.RawConfig;
import academy.moodcover.image.ColorThemes;
import academy.moodcover.service.MoodCoverService;
import academy.moodcover.util.ListFiller;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine;
import picocli.CommandLine.Option;

// Команда для генерации изображений
@CommandLine.Command(name = "batch", description = "параметры ,бач генерации", mixinStandardHelpOptions = true)
public class BatchCommands implements Callable<Integer> {
    @Option(
            names = {"-n", "--number"},
            description = "Кол-во итоговых изображений")
    private @Nullable Integer number;

    @Option(
            names = "--palettes",
            description = "Список палитр для генерации: mono, neon, warm, cold, pastel",
            arity = "1..*")
    private @Nullable List<String> palettes = new ArrayList<>();

    @Option(names = "--presets", description = "Список пресетов для генерации: chill, ", arity = "1..*")
    private @Nullable List<String> presets = new ArrayList<>();

    @Option(
            names = {"-s", "--seed"},
            description = "seed для рандомного выбора пресетов и палитр, если они не были переданы")
    private @Nullable Long seed;

    @Override
    public Integer call() {
        if (number == null || number <= 1) {
            throw new IllegalArgumentException("Батч генерация запускается с n изображениями > 1");
        }
        if (seed == null) {
            seed = new Random().nextLong();
        }

        presets = ListFiller.fill(presets, number, Preset.values(), new Random(seed));
        palettes = ListFiller.fill(palettes, number, ColorThemes.values(), new Random(seed));
        RawConfig cli = new RawConfig();

        for (int i = 0; i < number; i++) {
            cli.setPalette(palettes.get(i));
            cli.setOutput("generated_" + i + ".png");
            cli.setPreset(presets.get(i));
            MoodCoverService.generate(cli, new RawConfig());
        }

        return 0;
    }
}
