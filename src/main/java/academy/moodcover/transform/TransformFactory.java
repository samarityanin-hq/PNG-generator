package academy.moodcover.transform;

import academy.moodcover.transform.non.linear.transform.Handkerchief;
import academy.moodcover.transform.non.linear.transform.Heart;
import academy.moodcover.transform.non.linear.transform.Horseshoe;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import academy.moodcover.transform.non.linear.transform.Sinusoidal;
import academy.moodcover.transform.non.linear.transform.Spherical;
import academy.moodcover.transform.non.linear.transform.Spiral;
import academy.moodcover.transform.non.linear.transform.Swirl;
import java.util.Map;
import java.util.function.Supplier;

public final class TransformFactory {
    private static final Map<String, Supplier<NonLinearTransform>> TRANSFORMS = Map.of(
            "heart", Heart::new,
            "spiral", Spiral::new,
            "swirl", Swirl::new,
            "spherical", Spherical::new,
            "handkerchief", Handkerchief::new,
            "sinusoidal", Sinusoidal::new,
            "horseshoe", Horseshoe::new);

    private TransformFactory() {}

    public static NonLinearTransform getTransform(String name) {
        Supplier<NonLinearTransform> factory = TRANSFORMS.get(name);
        if (factory == null) {
            throw new IllegalArgumentException("Неизвестная трансформация: " + name);
        }
        return factory.get();
    }

    public static boolean isSupported(String name) {
        return TRANSFORMS.containsKey(name);
    }
}
