package academy.moodcover.config;

import academy.moodcover.config.exceptions.ConfigValidationException;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.util.ConfigConverter;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public final class ConfigResolver {
    private ConfigResolver() {}

    public static Config resolve(RawConfig cli, RawConfig json) {
        String presetName = cli.getPreset() != null ? cli.getPreset() : json.getPreset();
        Preset preset = presetName != null ? ConfigValidator.checkPreset(presetName) : Defaults.PRESET;
        RawConfig presetConfig = ConfigLoader.loadPreset(preset);

        List<FlameFunction> functions =
                firstNonNull(cli.getFunctions(), json.getFunctions(), presetConfig.getFunctions());
        ConfigValidator.validateFunctions(functions);

        return new Config(
                firstNonNull(cli.getWidth(), json.getWidth(), presetConfig.getWidth()),
                firstNonNull(cli.getHeight(), json.getHeight(), presetConfig.getHeight()),
                firstNonNull(cli.getIterations(), json.getIterations(), presetConfig.getIterations()),
                firstNonNull(cli.getSeed(), json.getSeed(), Defaults.SEED),
                firstNonNull(cli.getThreads(), json.getThreads(), Defaults.THREADS),
                firstNonNull(cli.getGamma(), json.getGamma(), Defaults.GAMMA),
                firstNonNull(cli.getSymLevel(), json.getSymLevel(), Defaults.SYMMETRY_LEVEL),
                Path.of(firstNonNull(cli.getOutput(), json.getOutput(), Defaults.OUTPUT)),
                preset.name().toLowerCase(Locale.ROOT),
                ConfigValidator.checkPalette(
                        firstNonNull(cli.getPalette(), json.getPalette(), presetConfig.getPalette())),
                ConfigConverter.weightToPercentage(functions),
                firstNonNull(cli.getAffineParams(), json.getAffineParams(), presetConfig.getAffineParams()),
                ConfigConverter.collectTransforms(functions));
    }

    @SafeVarargs
    private static <T> T firstNonNull(@Nullable T... values) {
        for (@Nullable T val : values) {
            if (val != null) {
                return val;
            }
        }
        throw new ConfigValidationException("Не удалось определить значение параметра");
    }
}
