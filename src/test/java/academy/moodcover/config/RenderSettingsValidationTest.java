package academy.moodcover.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import academy.moodcover.config.exceptions.ConfigValidationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RenderSettingsValidationTest {
    @ParameterizedTest
    @ValueSource(doubles = {0, -0.5, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsInvalidGamma(double gamma) {
        Config config = settings(gamma, 1);
        assertThatThrownBy(() -> ConfigValidator.validate(config))
                .isInstanceOf(ConfigValidationException.class)
                .hasMessageContaining("gamma");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidSymmetryLevel(int level) {
        Config config = settings(1.0, level);
        assertThatThrownBy(() -> ConfigValidator.validate(config))
                .isInstanceOf(ConfigValidationException.class)
                .hasMessageContaining("symLevel");
    }

    @ParameterizedTest
    @CsvSource({"0.5, 1", "1.0, 1", "2.2, 6"})
    void acceptsValidSettings(double gamma, int level) {
        Config config = settings(gamma, level);
        assertDoesNotThrow(() -> ConfigValidator.validate(config));
    }

    private static Config settings(double gamma, int level) {
        RawConfig raw = new RawConfig();
        raw.setGamma(gamma);
        raw.setSymLevel(level);
        return ConfigResolver.resolve(raw, new RawConfig());
    }
}
