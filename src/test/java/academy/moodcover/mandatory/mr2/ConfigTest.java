package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.moodcover.cli.Cli;
import academy.moodcover.cli.GenerateCommands;
import academy.moodcover.config.Config;
import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.ConfigValidator;
import academy.moodcover.config.Preset;
import academy.moodcover.config.RawConfig;
import academy.moodcover.image.ColorThemes;
import academy.moodcover.support.CliRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

/** Обязательные тесты: конфигурация. */
@DisplayName("MR2. Конфигурация")
class ConfigTest {
    @TempDir
    Path temp;

    private void assertRejected(String reason, String... args) {
        var result = CliRunner.run(temp, null, args);
        assertThat(result.exitCode()).as(result.toString()).isOne();
        assertThat(result.stderr()).contains("Error:").containsIgnoringCase(reason);
        assertThat(temp.resolve("result.png")).doesNotExist();
    }

    private Path json(String content) throws IOException {
        return Files.writeString(temp.resolve("input.json"), content);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--width", "--height", "--iterations", "--threads"})
    @DisplayName("Значение <= 0 для \"{0}\" отклоняется")
    void nonPositiveNumbersAreRejected(String option) {
        for (String value : new String[] {"0", "-1"}) {
            assertRejected(option.substring(2), option, value);
        }
    }

    @Test
    @DisplayName("Пустой список трансформаций отклоняется")
    void emptyFunctionListIsRejected() throws IOException {
        assertRejected("functions", "--config", json("{\"functions\":[]}").toString());
    }

    @Test
    @DisplayName("Неизвестная трансформация отклоняется с понятным сообщением")
    void unknownFunctionIsRejected() {
        assertRejected("missing", "--functions", "missing:1");
    }

    @Test
    @DisplayName("Файл вывода без расширения .png отклоняется")
    void outputWithoutPngExtensionIsRejected() {
        assertRejected(".png", "--output", "image.jpg");
        assertThat(temp.resolve("image.jpg")).doesNotExist();
    }

    @Test
    @DisplayName("Параметры читаются из JSON-конфига")
    void parametersAreReadFromJson() throws IOException {
        Path file = json("""
                {"width": 128, "height": 96, "iterations": 500, "seed": 32, "threads": 2,
                 "preset":"energy", "palette":"pastel", "output":"cover.png",
                 "functions":[{"name":"swirl","weight":3},{"name":"heart","weight":1}],
                 "affineParams":[{"a":0.5,"b":0,"c":0.1,"d":0,"e":0.5,"f":0}]}
                """);
        Config config = ConfigResolver.resolve(new RawConfig(), ConfigLoader.loadConfig(file));
        ConfigValidator.validate(config);
        assertThat(config.width()).isEqualTo(128);
        assertThat(config.height()).isEqualTo(96);
        assertThat(config.iterations()).isEqualTo(500);
        assertThat(config.seed()).isEqualTo(32);
        assertThat(config.threads()).isEqualTo(2);
        assertThat(config.preset()).isEqualTo("energy");
        assertThat(config.theme()).isEqualTo(ColorThemes.PASTEL);
        assertThat(config.output()).isEqualTo(Path.of("cover.png"));
        assertThat(config.funcChances().getFirst().weight()).isEqualTo(0.75);
        assertThat(config.transforms()).containsOnlyKeys("swirl", "heart");
        assertThat(config.affineParams().getFirst().c()).isEqualTo(0.1);
    }

    @Test
    @DisplayName("Невалидный JSON отклоняется")
    void invalidJsonIsRejected() throws IOException {
        for (String input : new String[] {"{", "null", "{} {}", "{\"width\":1.5}"}) {
            assertRejected("json", "--config", json(input).toString());
        }
    }

    @Test
    @DisplayName("Пропущенные в конфиге поля заполняются значениями по умолчанию")
    void defaultsFillTheGaps() throws IOException {
        Path file = json("{\"width\": 640, \"seed\": 0}");
        Config config = ConfigResolver.resolve(new RawConfig(), ConfigLoader.loadConfig(file));
        ConfigValidator.validate(config);
        assertThat(config.width()).isEqualTo(640);
        assertThat(config.seed()).isZero();
        assertThat(config.height()).isEqualTo(1080);
        assertThat(config.preset()).isEqualTo("chill");
        assertThat(config.threads()).isOne();
        assertThat(config.funcChances()).isNotEmpty();
        assertThat(config.output()).isEqualTo(Path.of("result.png"));
    }

    @Test
    @DisplayName("CLI важнее конфига: JSON threads=2 плюс --threads 4 дают 4")
    void cliOverridesJson() throws IOException {
        Path input = json("{\"threads\":2,\"seed\":12,\"width\":64,\"height\":48}");
        String[] args = {"--config", input.toString(), "--threads", "4", "--seed", "0"};
        var result = CliRunner.run(temp, null, args);
        assertThat(result.exitCode()).as(result.toString()).isZero();
        assertThat(temp.resolve("result.png")).isNotEmptyFile();

        // Количество потоков нельзя определить по PNG однопоточного рендерера.
        CommandLine cli = Cli.create(System.err);
        cli.parseArgs(args);
        GenerateCommands command = cli.getCommand();
        Config resolved = ConfigResolver.resolve(command.toRawConfig(), ConfigLoader.loadConfig(input));
        assertThat(resolved.threads()).isEqualTo(4);
        assertThat(resolved.seed()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "NaN", "Infinity"})
    void invalidWeightsAreRejected(String weight) {
        assertRejected("Вес", "--functions", "swirl:" + weight);
    }

    @Test
    void invalidAffineParamsAreRejected() throws IOException {
        assertRejected("affineParams", "--config", json("{\"affineParams\":[]}").toString());
        assertRejected("affineParams", "--affine-params", "1,0,0,0,NaN,0");
    }

    @Test
    void unknownPresetAndPaletteAreRejected() {
        assertRejected("missing", "--preset", "missing");
        assertRejected("missing", "--palette", "missing");
    }

    @Test
    void resolvedConfigCollectionsAreReadOnly() {
        Config config = ConfigResolver.resolve(new RawConfig(), new RawConfig());
        assertThatThrownBy(config.funcChances()::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(config.affineParams()::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(config.transforms()::clear).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void oversizedImageIsRejectedBeforeAllocation() {
        assertRejected("пикселей", "--width", "50000", "--height", "50000");
    }

    @Test
    void requiredPresetsAreAvailable() {
        assertThat(Preset.values()).contains(Preset.CHILL, Preset.ENERGY, Preset.FOCUS, Preset.PARTY);
    }

    @ParameterizedTest
    @EnumSource(Preset.class)
    void builtInPresetsAreComplete(Preset preset) {
        String name = preset.name().toLowerCase(Locale.ROOT);
        RawConfig cli = new RawConfig();
        cli.setPreset(name);
        Config config = ConfigResolver.resolve(cli, new RawConfig());
        ConfigValidator.validate(config);
        assertThat(config.preset()).isEqualTo(name);
        assertThat(config.funcChances()).isNotEmpty();
        assertThat(config.affineParams()).isNotEmpty();
    }

    @Test
    void cliAndJsonRenderReproducibly() throws IOException {
        Path input = json("{\"width\":80,\"height\":48,\"seed\":42,\"preset\":\"focus\"}");
        var result = CliRunner.run(
                temp,
                null,
                "--config",
                input.toString(),
                "--width",
                "64",
                "--iterations",
                "5000",
                "--palette",
                "neon",
                "--functions",
                "swirl:1,heart:2",
                "--affine-params",
                "0.5,0,0.2,0,0.5,0;0.4,0,-0.1,0,0.4,0",
                "--output",
                "one.png");
        assertThat(result.exitCode()).as(result.toString()).isZero();
        Path first = temp.resolve("one.png");
        var image = ImageIO.read(first.toFile());
        assertThat(image.getWidth()).isEqualTo(64);
        assertThat(image.getHeight()).isEqualTo(48);
        var repeat = CliRunner.run(
                temp,
                null,
                "--width",
                "64",
                "--height",
                "48",
                "--seed",
                "42",
                "--iterations",
                "5000",
                "--palette",
                "neon",
                "--functions",
                "swirl:1,heart:2",
                "--affine-params",
                "0.5,0,0.2,0,0.5,0;0.4,0,-0.1,0,0.4,0",
                "--output",
                "two.png");
        assertThat(repeat.exitCode()).as(repeat.toString()).isZero();
        assertThat(Files.mismatch(first, temp.resolve("two.png"))).isEqualTo(-1);
    }
}
