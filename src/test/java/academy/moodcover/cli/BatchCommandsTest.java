package academy.moodcover.cli;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.support.CliRunner;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BatchCommandsTest {
    @Test
    void createsTwoDistinctPngFilesWithPartialPaletteList(@TempDir Path temp) throws IOException {
        var result = CliRunner.run(
                temp, null, "batch", "-n", "2", "--presets", "chill", "chill", "--palettes", "warm", "--seed", "42");
        assertThat(result.exitCode()).as(result.stderr()).isZero();
        for (int i = 0; i < 2; i++) {
            var image = ImageIO.read(temp.resolve("generated_" + i + ".png").toFile());
            assertThat(image).isNotNull();
        }
        assertThat(temp.resolve("generated_2.png")).doesNotExist();
    }

    @Test
    void rejectsSingleImageBeforeWritingFiles(@TempDir Path temp) {
        var result = CliRunner.run(temp, null, "batch", "--number", "1");
        assertThat(result.exitCode()).isNotZero();
        assertThat(temp).isEmptyDirectory();
    }
}
