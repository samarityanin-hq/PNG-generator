package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.image.Pixel;
import academy.moodcover.image.PixelBuffer;
import academy.moodcover.image.RGB;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PixelBufferTest {

    @Test
    @DisplayName("Должен создавать чёрное изображение, если цвета не добавлялись")
    void shouldCreateBlackImageWhenNoColorsWereAdded() {
        PixelBuffer buffer = new PixelBuffer(2, 2);

        BufferedImage image = buffer.toImage();

        assertThat(image.getWidth()).isEqualTo(2);
        assertThat(image.getHeight()).isEqualTo(2);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                assertThat(image.getRGB(x, y) & 0xFFFFFF).isZero();
            }
        }
    }

    @Test
    @DisplayName("Должен учитывать добавленный цвет при создании изображения")
    void shouldUseAddedColorInImage() {
        PixelBuffer buffer = new PixelBuffer(2, 2);
        RGB color = new RGB(255, 0, 0);

        buffer.addColor(new Pixel(0, 0), color);

        BufferedImage image = buffer.toImage();

        assertThat(image.getRGB(0, 0) & 0xFFFFFF).isEqualTo(0xFF0000);
    }

    @Test
    @DisplayName("Должен изменять только пиксель, в который добавили цвет")
    void shouldChangeOnlyTargetPixel() {
        PixelBuffer buffer = new PixelBuffer(2, 2);

        buffer.addColor(new Pixel(1, 0), new RGB(0, 255, 0));

        BufferedImage image = buffer.toImage();

        assertThat(image.getRGB(1, 0) & 0xFFFFFF).isEqualTo(0x00FF00);

        assertThat(image.getRGB(0, 0) & 0xFFFFFF).isZero();
        assertThat(image.getRGB(0, 1) & 0xFFFFFF).isZero();
        assertThat(image.getRGB(1, 1) & 0xFFFFFF).isZero();
    }

    @Test
    @DisplayName("Должен применять логарифмическую нормализацию яркости")
    void shouldApplyLogarithmicBrightnessNormalization() {
        PixelBuffer buffer = new PixelBuffer(2, 1);

        buffer.addColor(new Pixel(0, 0), new RGB(255, 255, 255));

        buffer.addColor(new Pixel(1, 0), new RGB(255, 255, 255));
        buffer.addColor(new Pixel(1, 0), new RGB(255, 255, 255));

        for (int i = 0; i < 10; i++) {
            buffer.addColor(new Pixel(1, 0), new RGB(255, 255, 255));
        }

        BufferedImage image = buffer.toImage();

        int singleHitBrightness = image.getRGB(0, 0) & 0xFF;
        int multipleHitsBrightness = image.getRGB(1, 0) & 0xFF;

        assertThat(multipleHitsBrightness).isGreaterThan(singleHitBrightness);
    }

    @Test
    @DisplayName("Должен сохранять заданные размеры изображения")
    void shouldPreserveImageDimensions() {
        PixelBuffer buffer = new PixelBuffer(10, 5);

        BufferedImage image = buffer.toImage();

        assertThat(image.getWidth()).isEqualTo(10);
        assertThat(image.getHeight()).isEqualTo(5);
    }
}
