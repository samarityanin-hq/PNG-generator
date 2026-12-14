package academy.moodcover.image;

import java.awt.image.BufferedImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Буфер для хранения накопленных цветов
public class PixelBuffer {
    private static final Logger LOG = LoggerFactory.getLogger(PixelBuffer.class);
    private static final double COLOR_CHANNEL = 255.0;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private final int width;
    private final int height;
    private double[] r;
    private double[] g;
    private double[] b;
    private double[] alpha;

    public PixelBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        int size = width * height;
        this.r = new double[size];
        this.g = new double[size];
        this.b = new double[size];
        this.alpha = new double[size];
    }

    public void addColor(Pixel pixel, RGB rgb) {
        int index = pixel.py() * width + pixel.px();
        r[index] += rgb.r();
        g[index] += rgb.g();
        b[index] += rgb.b();
        alpha[index] += 1;
    }

    public BufferedImage toImage() {
        LOG.debug("Начало сборки изображения по пикселям");
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        double maxHits = 0;

        for (double hit : alpha) {
            maxHits = Math.max(maxHits, hit);
        }

        if (maxHits == 0) {
            return image;
        }

        double logMax = Math.log(maxHits);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int index = y * width + x;
                double hits = alpha[index];

                if (hits == 0) {
                    continue;
                }
                // Логарифмическая нормализация плотности
                double brightness = Math.log1p(hits) / logMax;
                // Усредняем накопленные цвета
                double red = r[index] / hits;
                double green = g[index] / hits;
                double blue = b[index] / hits;
                // Применяем яркость
                red *= brightness;
                green *= brightness;
                blue *= brightness;
                // Ограничиваем значения диапазоном 0-255
                int ir = (int) Math.round(Math.clamp(red, 0, COLOR_CHANNEL));
                int ig = (int) Math.round(Math.clamp(green, 0, COLOR_CHANNEL));
                int ib = (int) Math.round(Math.clamp(blue, 0, COLOR_CHANNEL));

                int rgb = (ir << RED_SHIFT) | (ig << GREEN_SHIFT) | ib;

                image.setRGB(x, y, rgb);
            }
        }
        LOG.debug("Конец сборки изображения");
        return image;
    }
}
