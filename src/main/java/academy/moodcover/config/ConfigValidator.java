package academy.moodcover.config;

import academy.moodcover.config.exceptions.ConfigValidationException;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.TransformFactory;
import java.util.List;

public final class ConfigValidator {
    private ConfigValidator() {}

    public static void validate(RawConfig rawConfig) {
        checkNullConfig(rawConfig);
        checkSize(rawConfig);
        checkIteration(rawConfig);
        checkOutput(rawConfig.getOutput());
        checkTransformations(rawConfig.getFunctions());
        checkWeights(rawConfig.getFunctions());
    }

    private static void checkNullConfig(RawConfig rawConfig) {
        if (rawConfig == null) {
            throw new ConfigValidationException("Конфигурация пуста");
        }
    }

    private static void checkSize(RawConfig rawConfig) {
        if (rawConfig.getWidth() <= 0 || rawConfig.getHeight() <= 0) {
            throw new ConfigValidationException(String.format(
                    "Error: Размеры картинкы должны быть > 0, сейчас: w: %d, h: %d",
                    rawConfig.getWidth(), rawConfig.getHeight()));
        }
    }

    private static void checkIteration(RawConfig rawConfig) {
        if (rawConfig.getIterations() <= 0) {
            throw new ConfigValidationException("Колличество итераций должно быть больше 0");
        }
    }

    private static void checkOutput(String output) {
        if (!output.endsWith(".png")) {
            throw new ConfigValidationException("Расширение output должно быть .png, сейчас: " + output);
        }
    }

    private static void checkTransformations(List<FlameFunction> functions) {
        if (functions.isEmpty()) {
            throw new ConfigValidationException("Cписок функций пуст");
        }
        for (FlameFunction f : functions) {
            if (!TransformFactory.isSupported(f.name().toLowerCase())) {
                throw new ConfigValidationException("Неподдерживаемая нелинейная функция: " + f.name());
            }
        }
    }

    private static void checkWeights(List<FlameFunction> functions) {
        for (FlameFunction f : functions) {
            if (f.weight() < 0) {
                throw new ConfigValidationException("Веса функция должны быть положительный: " + f.weight());
            }
        }
    }
}
