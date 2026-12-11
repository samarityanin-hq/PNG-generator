package academy.moodcover.transform;

import academy.moodcover.transform.non.linear.transform.Handkerchief;
import academy.moodcover.transform.non.linear.transform.Heart;
import academy.moodcover.transform.non.linear.transform.Horseshoe;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import academy.moodcover.transform.non.linear.transform.Sinusoidal;
import academy.moodcover.transform.non.linear.transform.Spherical;
import academy.moodcover.transform.non.linear.transform.Spiral;
import academy.moodcover.transform.non.linear.transform.Swirl;

public final class TransformFactory {
    private TransformFactory() {}

    public static NonLinearTransform getTransform(String name) {
        return switch (name) {
            case "heart" -> new Heart();
            case "spiral" -> new Spiral();
            case "swirl" -> new Swirl();
            case "spherical" -> new Spherical();
            case "handkerchief" -> new Handkerchief();
            case "sinusoidal" -> new Sinusoidal();
            case "horseshoe" -> new Horseshoe();
            default -> throw new IllegalArgumentException("Неизвестная трансформация: " + name);
        };
    }

    public static boolean isSupported(String name) {
        return switch (name) {
            case "heart", "spiral", "swirl", "spherical", "handkerchief", "sinusoidal", "horseshoe" -> true;
            default -> false;
        };
    }
}
