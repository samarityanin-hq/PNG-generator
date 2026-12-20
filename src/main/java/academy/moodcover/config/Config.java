package academy.moodcover.config;

import academy.moodcover.image.ColorThemes;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

// Конфиг для более удобной работы
public record Config(
        int width,
        int height,
        long iterations,
        long seed,
        int threads,
        double gamma,
        int symLevel,
        Path output,
        String preset,
        ColorThemes theme,
        List<FlameFunction> funcChances,
        List<AffineParam> affineParams,
        Map<String, NonLinearTransform> transforms) {
    public Config {
        ConfigValidator.checkAffineParams(affineParams);
        funcChances = List.copyOf(funcChances);
        affineParams = List.copyOf(affineParams);
        transforms = Map.copyOf(transforms);
    }
}
