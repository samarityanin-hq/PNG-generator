package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.cli.Cli;
import academy.moodcover.cli.GenerateCommands;
import academy.moodcover.config.RawConfig;
import academy.moodcover.support.CliRunner;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

@DisplayName("MR2. Разбор аргументов CLI")
class CliTest {
    @TempDir
    Path temp;

    @Test
    @DisplayName("Конвертеры сохраняют порядок функций и коэффициентов нескольких преобразований")
    void parsesTransformationLists() {
        CommandLine cli = Cli.create(System.err);
        cli.parseArgs("--functions", "swirl:1.5,heart:0.25", "--affine-params", "1,2,3,4,5,6;0.5,0,-1,0,0.5,1");
        GenerateCommands command = cli.getCommand();
        RawConfig raw = command.toRawConfig();

        assertThat(raw.getFunctions())
                .containsExactly(new FlameFunction("swirl", 1.5), new FlameFunction("heart", 0.25));
        assertThat(raw.getAffineParams())
                .containsExactly(new AffineParam(1, 2, 3, 4, 5, 6), new AffineParam(0.5, 0, -1, 0, 0.5, 1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"swirl", "swirl:", "swirl:abc", "heart:1,swirl"})
    @DisplayName("CLI отклоняет функцию без разделителя или числового веса")
    void rejectsMalformedFunctions(String value) {
        assertInvalidArgument("--functions", value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1,2,3", "1,2,3,4,5,6,7", "1,2,abc,4,5,6", "1,2,3,4,5,"})
    @DisplayName("CLI требует ровно шесть числовых коэффициентов")
    void rejectsMalformedAffineParams(String value) {
        assertInvalidArgument("--affine-params", value);
    }

    private void assertInvalidArgument(String option, String value) {
        var result = CliRunner.run(temp, null, option, value);
        assertThat(result.exitCode()).as(result.toString()).isEqualTo(2);
        assertThat(result.stderr()).contains(option);
        assertThat(temp.resolve("result.png")).doesNotExist();
    }

    @Test
    @DisplayName("Короткие флаги справки и высоты различаются")
    void distinguishesHelpFromHeight() throws IOException {
        var help = CliRunner.run(temp, null, "-h");
        assertThat(help.exitCode()).as(help.toString()).isZero();
        assertThat(help.stdout()).contains("--help", "--height");
        Path output = temp.resolve("result.png");
        assertThat(output).doesNotExist();

        var render = CliRunner.run(temp, null, "-H", "96", "-w", "128");
        assertThat(render.exitCode()).as(render.toString()).isZero();
        assertThat(ImageIO.read(output.toFile()).getHeight()).isEqualTo(96);
    }

    @Test
    @DisplayName("Если JSON не найден, CLI сообщает имя файла и не создаёт изображение")
    void reportsMissingConfig() {
        var result = CliRunner.run(temp, null, "--config", "missing.json", "--output", "cover.png");
        assertThat(result.exitCode()).as(result.toString()).isOne();
        assertThat(result.stderr()).contains("Error:", "missing.json");
        assertThat(temp.resolve("cover.png")).doesNotExist();
    }
}
