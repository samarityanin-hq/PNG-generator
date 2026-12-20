package academy.moodcover.config;

import academy.moodcover.config.exceptions.ConfigValidationException;
import academy.moodcover.image.ColorThemes;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.TransformFactory;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

public final class ConfigValidator {
    private ConfigValidator() {}

    public static void validate(@Nullable Config config) {
        Config checked = checkNullConfig(config);
        checkSize(checked);
        checkIteration(checked);
        checkThreads(checked.threads());
        checkGamma(checked.gamma());
        checkSymmetryLevel(checked.symLevel());
        checkAffineParams(checked.affineParams());
        checkOutput(checked.output().toString());
    }

    private static Config checkNullConfig(@Nullable Config config) {
        if (config == null) {
            throw new ConfigValidationException("Конфигурация пуста");
        }
        return config;
    }

    private static void checkSize(Config config) {
        if (config.width() <= 0 || config.height() <= 0) {
            throw new ConfigValidationException(String.format(
                    "Размеры должны быть > 0, сейчас width=%d, height=%d", config.width(), config.height()));
        }
        if ((long) config.width() * config.height() > Integer.MAX_VALUE) {
            throw new ConfigValidationException("Слишком большое количество пикселей (width × height)");
        }
    }

    private static void checkIteration(Config config) {
        if (config.iterations() <= 0) {
            throw new ConfigValidationException("Количество итераций (iterations) должно быть больше 0");
        }
    }

    private static void checkThreads(int threads) {
        if (threads <= 0) {
            throw new ConfigValidationException("Количество потоков (threads) должно быть больше 0");
        }
    }

    private static void checkGamma(double gamma) {
        if (!Double.isFinite(gamma) || gamma <= 0) {
            throw new ConfigValidationException("Гамма (gamma) должна быть конечным числом больше 0");
        }
    }

    private static void checkSymmetryLevel(int symLevel) {
        if (symLevel < 1) {
            throw new ConfigValidationException("Уровень симметрии (symLevel) должен быть не меньше 1");
        }
    }

    private static void checkAffineParams(List<AffineParam> params) {
        if (params.isEmpty()) {
            throw new ConfigValidationException("Список affineParams пуст");
        }
        for (AffineParam p : params) {
            if (p == null
                    || !Double.isFinite(p.a())
                    || !Double.isFinite(p.b())
                    || !Double.isFinite(p.c())
                    || !Double.isFinite(p.d())
                    || !Double.isFinite(p.e())
                    || !Double.isFinite(p.f())) {
                throw new ConfigValidationException(
                        "Каждый элемент affineParams должен содержать шесть конечных чисел");
            }
        }
    }

    private static void checkOutput(String output) {
        if (!output.endsWith(".png")) {
            throw new ConfigValidationException("Расширение output должно быть .png, сейчас: " + output);
        }
    }

    static void validateFunctions(List<FlameFunction> functions) {
        checkTransformations(functions);
        checkWeights(functions);
    }

    private static void checkTransformations(List<FlameFunction> functions) {
        if (functions.isEmpty()) {
            throw new ConfigValidationException("Список функций (functions) пуст");
        }
        for (FlameFunction f : functions) {
            if (f == null || f.name() == null || f.name().isBlank()) {
                throw new ConfigValidationException("Не указано имя трансформации в functions");
            }
            if (!TransformFactory.isSupported(f.name().toLowerCase(Locale.ROOT))) {
                throw new ConfigValidationException("Неподдерживаемая нелинейная функция: " + f.name());
            }
        }
    }

    private static void checkWeights(List<FlameFunction> functions) {
        double total = 0;
        for (FlameFunction f : functions) {
            if (!Double.isFinite(f.weight()) || f.weight() <= 0) {
                throw new ConfigValidationException("Вес функции " + f.name() + " должен быть конечным и больше 0");
            }
            total += f.weight();
        }
        if (!Double.isFinite(total)) {
            throw new ConfigValidationException("Слишком большая сумма весов функций");
        }
    }

    static Preset checkPreset(String preset) {
        try {
            return Preset.fromName(preset);
        } catch (IllegalArgumentException e) {
            throw new ConfigValidationException("Неизвестный пресет: " + preset);
        }
    }

    static ColorThemes checkPalette(String palette) {
        try {
            return ColorThemes.fromName(palette);
        } catch (IllegalArgumentException e) {
            throw new ConfigValidationException("Неизвестная палитра: " + palette);
        }
    }
}
