package academy.moodcover.config;

import academy.moodcover.image.ColorThemes;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

// Конфиг для пресетов и более удобной работы в будущем
public record Config(
        int width,
        int height,
        long iterations,
        long seed,
        int threads,
        Path output,
        String preset,
        ColorThemes theme,
        List<FlameFunction> funcChances,
        List<AffineParam> affineParams,
        Map<String, NonLinearTransform> transforms) {}
