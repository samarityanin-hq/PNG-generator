package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.moodcover.config.Config;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.ConfigValidator;
import academy.moodcover.config.RawConfig;
import academy.moodcover.config.exceptions.ConfigValidationException;
import academy.moodcover.image.ColorThemes;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("MR2. Объединение параметров")
class ConfigResolverTest {
    private final RawConfig cli = new RawConfig();
    private final RawConfig json = new RawConfig();

    @Test
    @DisplayName("Без аргументов и JSON используются все значения по умолчанию")
    void emptySourcesUseDefaults() {
        Config config = ConfigResolver.resolve(cli, json);

        assertThat(config.width()).isEqualTo(1920);
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.iterations()).isEqualTo(2500L);
        assertThat(config.threads()).isOne();
        assertThat(config.seed()).isEqualTo(5L);
        assertThat(config.preset()).isEqualTo("chill");
        assertThat(config.theme()).isEqualTo(ColorThemes.WARM);
        assertThat(config.output()).isEqualTo(Path.of("result.png"));
    }

    @Test
    @DisplayName("Пресет из CLI заполняет пропуски и сохраняет явно заданные поля JSON")
    void cliPresetFillsOnlyMissingFields() {
        json.setPreset("energy");
        json.setPalette("mono");
        json.setWidth(720);
        cli.setPreset("party");

        Config config = ConfigResolver.resolve(cli, json);

        assertThat(config.preset()).isEqualTo("party");
        assertThat(config.height()).isEqualTo(1440);
        assertThat(config.iterations()).isEqualTo(3_000_000L);
        assertThat(config.theme()).isEqualTo(ColorThemes.MONO);
        assertThat(config.width()).isEqualTo(720);
    }

    @Test
    @DisplayName("Списки преобразований из CLI полностью заменяют списки JSON и пресета")
    void cliReplacesBothLists() {
        json.setFunctions(List.of(new FlameFunction("swirl", 1)));
        json.setAffineParams(List.of(new AffineParam(1, 0, 0, 0, 1, 0)));
        AffineParam affine = new AffineParam(0.5, 0, 0.1, 0, 0.5, -0.1);
        cli.setFunctions(List.of(new FlameFunction("heart", 7)));
        cli.setAffineParams(List.of(affine));

        Config config = ConfigResolver.resolve(cli, json);

        assertThat(config.funcChances()).containsExactly(new FlameFunction("heart", 1));
        assertThat(config.transforms()).containsOnlyKeys("heart");
        assertThat(config.affineParams()).containsExactly(affine);
    }

    @Test
    @DisplayName("Явный ноль в CLI доходит до валидации даже при корректном значении в JSON")
    void zeroWidthIsNotTreatedAsMissing() {
        json.setWidth(640);
        cli.setWidth(0);

        Config config = ConfigResolver.resolve(cli, json);

        assertThat(config.width()).isZero();
        assertThatThrownBy(() -> ConfigValidator.validate(config))
                .isInstanceOf(ConfigValidationException.class)
                .hasMessageContaining("width");
    }
}
