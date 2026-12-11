package academy.moodcover.util;

import academy.moodcover.config.Config;
import academy.moodcover.config.RawConfig;
import academy.moodcover.image.ColorThemes;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.TransformFactory;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ConfigConverter {
    private ConfigConverter() {}

    public static Config fromRawConfig(RawConfig raw) {
        return new Config(
                raw.getWidth(),
                raw.getHeight(),
                raw.getIterations(),
                raw.getSeed(),
                raw.getThreads(),
                Path.of(raw.getOutput()),
                raw.getPreset(),
                ColorThemes.fromName(raw.getPalette()),
                weightToPercentage(raw.getFunctions()),
                raw.getAffineParams(),
                collectTransforms(raw.getFunctions()));
    }

    private static Map<String, NonLinearTransform> collectTransforms(List<FlameFunction> functions) {
        Map<String, NonLinearTransform> res = new HashMap<>();
        for (FlameFunction f : functions) {
            NonLinearTransform transform =
                    TransformFactory.getTransform(f.name().toLowerCase());
            res.put(transform.getName(), transform);
        }
        return res;
    }

    private static List<FlameFunction> weightToPercentage(List<FlameFunction> functions) {
        double total = 0;
        List<FlameFunction> chances = new ArrayList<>();
        for (FlameFunction f : functions) {
            total += f.weight();
        }

        for (FlameFunction f : functions) {
            chances.add(new FlameFunction(f.name().toLowerCase(), f.weight() / total));
        }
        return chances;
    }
}
