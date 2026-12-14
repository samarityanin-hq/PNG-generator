package academy.moodcover.util;

import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.TransformFactory;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ConfigConverter {
    private ConfigConverter() {}

    public static Map<String, NonLinearTransform> collectTransforms(List<FlameFunction> functions) {
        Map<String, NonLinearTransform> res = new HashMap<>();
        for (FlameFunction f : functions) {
            NonLinearTransform transform =
                    TransformFactory.getTransform(f.name().toLowerCase(Locale.ROOT));
            res.put(transform.getName(), transform);
        }
        return res;
    }

    public static List<FlameFunction> weightToPercentage(List<FlameFunction> functions) {
        double total = 0;
        List<FlameFunction> chances = new ArrayList<>();
        for (FlameFunction f : functions) {
            total += f.weight();
        }

        double cumulative = 0.0;

        for (FlameFunction f : functions) {
            cumulative += f.weight() / total;
            chances.add(new FlameFunction(f.name().toLowerCase(Locale.ROOT), cumulative));
        }
        return chances;
    }
}
