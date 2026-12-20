package academy.moodcover.image;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import org.junit.jupiter.api.Test;

class PixelBufferEffectsTest {
    @Test
    void mergeWeightsColorsByHitsAndKeepsDisjointPixels() {
        PixelBuffer left = new PixelBuffer(2, 1);
        PixelBuffer right = new PixelBuffer(2, 1);
        Pixel shared = new Pixel(0, 0);
        left.addColor(shared, new RGB(240, 0, 0));
        right.addColor(shared, new RGB(0, 120, 60));
        right.addColor(shared, new RGB(0, 120, 60));
        right.addColor(new Pixel(1, 0), new RGB(100, 50, 20));

        left.merge(right);
        var image = left.toImage(1.0);
        assertThat(image.getRGB(0, 0)).isEqualTo(new Color(80, 80, 40).getRGB());
        // log(1 + 1) / log(1 + 3) = 0.5
        assertThat(image.getRGB(1, 0)).isEqualTo(new Color(50, 25, 10).getRGB());
    }

    @Test
    void gammaChangesMidtonesWithoutChangingAccumulatedData() {
        PixelBuffer buffer = new PixelBuffer(3, 1);
        RGB white = new RGB(255, 255, 255);
        buffer.addColor(new Pixel(0, 0), white);
        for (int i = 0; i < 3; i++) {
            buffer.addColor(new Pixel(1, 0), white);
        }
        var bright = buffer.toImage(2.0);
        assertThat(bright.getRGB(0, 0)).isEqualTo(new Color(180, 180, 180).getRGB());
        assertThat(bright.getRGB(1, 0)).isEqualTo(Color.WHITE.getRGB());
        assertThat(bright.getRGB(2, 0)).isEqualTo(Color.BLACK.getRGB());
        assertThat(buffer.toImage(0.5).getRGB(0, 0)).isEqualTo(new Color(64, 64, 64).getRGB());
        assertThat(buffer.toImage().getRGB(0, 0)).isEqualTo(new Color(128, 128, 128).getRGB());
    }
}
