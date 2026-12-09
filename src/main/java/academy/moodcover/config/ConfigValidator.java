package academy.moodcover.config;

import academy.moodcover.transform.TransformFactory;
import java.util.List;

@SuppressWarnings({"NullAway", "unused", "ImmutableEnumChecker"})
public final class ConfigValidator {
    private ConfigValidator() {}

    public static void validate(RawConfig rawConfig) {
        checkNullConfig(rawConfig);
        checkSize(rawConfig);
        checkIteration(rawConfig);
        checkOutput(rawConfig.getOutput());
        checkTransformations(rawConfig.getFunctions());
    }

    private static void checkNullConfig(RawConfig rawConfig) {
        if (rawConfig == null) {
            throw new ValidationException("Конфигурация пуста");
        }
    }

    private static void checkSize(RawConfig rawConfig) {
        if (rawConfig.getWidth() <= 0 || rawConfig.getHeight() <= 0) {
            throw new ValidationException(String.format(
                    "Error: Размеры картинкы должны быть > 0, сейчас: w: %d, h: %d",
                    rawConfig.getWidth(), rawConfig.getHeight()));
        }
    }

    private static void checkIteration(RawConfig rawConfig) {
        if (rawConfig.getIterations() <= 0) {
            throw new ValidationException("Колличество итераций должно быть больше 0");
        }
    }

    private static void checkOutput(String output) {
        if (!output.endsWith(".png")) {
            throw new ValidationException("Расширение output должно быть .png, сейчас: " + output);
        }
    }

    private static void checkTransformations(List<FlameFunction> functions) {
        if (functions.isEmpty()) {
            throw new ValidationException("Cписок функций пуст");
        }
        for (FlameFunction f : functions) {
            try {
                TransformFactory.getTransform(f.name());
            } catch (IllegalArgumentException e) {
                throw new ValidationException(e.getMessage());
            }
        }
    }
}
