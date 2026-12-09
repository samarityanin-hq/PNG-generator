package academy.moodcover.transform;

import academy.moodcover.transform.non.linear.transform.Handkerchief;
import academy.moodcover.transform.non.linear.transform.Heart;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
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
            default -> throw new IllegalArgumentException("Неизвестная трансформация: " + name);
        };
    }
}
