package academy.moodcover.mandatory.mr2;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.config.RawConfig;
import academy.moodcover.service.MoodCoverService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("MR2. Генерация и сохранение обложки")
class MoodCoverServiceTest {

    @Test
    @DisplayName("Сервис сохраняет PNG по пути из CLI с шириной из CLI и высотой из JSON")
    void savesPngWithMergedSettings(@TempDir Path temp) throws IOException {
        Path output = temp.resolve("cover.png");
        Path original = temp.resolve("original.png");
        RawConfig json = new RawConfig();
        json.setOutput(original.toString());
        json.setWidth(80);
        json.setHeight(48);
        RawConfig cli = new RawConfig();
        cli.setWidth(64);
        cli.setOutput(output.toString());

        assertThat(MoodCoverService.generate(cli, json)).isZero();

        assertThat(original).doesNotExist();
        assertThat(output).isNotEmptyFile();
        var image = ImageIO.read(output.toFile());
        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(64);
        assertThat(image.getHeight()).isEqualTo(48);
    }

    @Test
    @DisplayName("При ошибке записи сервис возвращает код 1 и сохраняет содержимое существующего файла")
    void reportsWriteFailure(@TempDir Path temp) throws IOException {
        Path file = Files.writeString(temp.resolve("file.txt"), "original");
        RawConfig cli = new RawConfig();
        cli.setWidth(64);
        cli.setHeight(48);
        cli.setOutput(file.resolve("cover.png").toString());

        assertThat(MoodCoverService.generate(cli, new RawConfig())).isOne();
        assertThat(Files.readString(file)).isEqualTo("original");
    }
}
