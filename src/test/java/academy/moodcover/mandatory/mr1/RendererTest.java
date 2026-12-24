package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.moodcover.config.Config;
import academy.moodcover.config.ConfigLoader;
import academy.moodcover.config.ConfigResolver;
import academy.moodcover.config.RawConfig;
import academy.moodcover.render.FlameRenderer;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.Point;
import academy.moodcover.transform.non.linear.transform.Handkerchief;
import academy.moodcover.transform.non.linear.transform.Heart;
import academy.moodcover.transform.non.linear.transform.Horseshoe;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import academy.moodcover.transform.non.linear.transform.Sinusoidal;
import academy.moodcover.transform.non.linear.transform.Spherical;
import academy.moodcover.transform.non.linear.transform.Spiral;
import academy.moodcover.transform.non.linear.transform.Swirl;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: однопоточный рендерер. */
@DisplayName("MR1. Рендерер")
class RendererTest {

    private final Config config =
            ConfigResolver.resolve(new RawConfig(), ConfigLoader.loadConfig(Path.of("config/chill.example.json")));

    @Test
    @DisplayName("Аффинное преобразование считается по формуле на известных числах")
    void affineTransformMatchesFormula() {
        List<Point> correctPoints = List.of(new Point(0.0, 0.0), new Point(0.2, -0.1), new Point(-0.2, 0.1));
        Point firstPoint = new Point(0, 0);
        for (int i = 0; i < correctPoints.size(); i++) {
            AffineParam param = config.affineParams().get(i);
            assertThat(param.transform(firstPoint)).isEqualTo(correctPoints.get(i));
        }
    }

    @Test
    @DisplayName("Каждая нелинейная трансформация даёт посчитанный вручную результат")
    void everyVariationMatchesExpectedPoint() {
        // sinusoidal: (sin x, sin y); (pi/2, pi/6) -> (1, 0.5)
        assertPoint(new Sinusoidal(), new Point(Math.PI / 2, Math.PI / 6), 1, 0.5);

        // spherical: (x, y) / r^2; r^2 = 9 + 16 = 25 -> (3/25, 4/25)
        assertPoint(new Spherical(), new Point(3, 4), 0.12, 0.16);
        assertPoint(new Spherical(), new Point(0, 0), 0, 0);

        // swirl: r^2 = pi/2, sin = 1, cos = 0 -> (x*1 - y*0, x*0 + y*1) при y = 0 это (x, 0)
        double x = Math.sqrt(Math.PI / 2);
        assertPoint(new Swirl(), new Point(x, 0), x, 0);

        // horseshoe: r = 5 -> ((3-4)(3+4)/5, 2*3*4/5) = (-7/5, 24/5)
        assertPoint(new Horseshoe(), new Point(3, 4), -1.4, 4.8);

        // heart: theta = atan2(2, 0) = pi/2, r = 2, theta*r = pi
        // -> 2*(sin pi, -cos pi) = (0, 2)
        assertPoint(new Heart(), new Point(2, 0), 0, 2);

        // handkerchief: theta = atan2(0, pi/2) = 0, r = pi/2
        // -> r*(sin(0 + r), cos(0 - r)) = (pi/2 * 1, pi/2 * 0) = (pi/2, 0)
        assertPoint(new Handkerchief(), new Point(0, Math.PI / 2), Math.PI / 2, 0);

        // spiral: theta = atan2(0, pi) = 0, r = pi
        // -> (1/pi)*(cos 0 + sin pi, sin 0 - cos pi) = (1/pi, 1/pi)
        assertPoint(new Spiral(), new Point(0, Math.PI), 1 / Math.PI, 1 / Math.PI);
    }

    @Test
    void oneIterationAfterWarmupDrawsCenterPixel() {
        RawConfig input = new RawConfig();
        input.setWidth(8);
        input.setHeight(8);
        input.setIterations(1L);
        input.setAffineParams(List.of(new AffineParam(0, 0, 0, 0, 0, 0)));
        input.setFunctions(List.of(new FlameFunction("sinusoidal", 1)));
        Config single = ConfigResolver.resolve(input, new RawConfig());
        BufferedImage image = FlameRenderer.render(single, new Random(single.seed()));
        assertThat(image.getRGB(4, 4)).isNotEqualTo(Color.BLACK.getRGB());
    }

    @Test
    @DisplayName("PNG создаётся, не пуст и совпадает по размеру с конфигом")
    void pngIsCreatedWithConfiguredSize() {
        BufferedImage image = FlameRenderer.render(config, new Random(22));

        assertThat(image).isNotNull();
        assertThat(image.getRaster().getDataBuffer().getSize()).isNotZero();
        assertThat(image.getWidth()).isEqualTo(config.width());
        assertThat(image.getHeight()).isEqualTo(config.height());
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и число потоков дают одинаковый результат")
    void sameInputsProduceSameImage() {
        BufferedImage image1 = FlameRenderer.render(config, new Random(111111));
        BufferedImage image2 = FlameRenderer.render(config, new Random(111111));

        assertThat(countDifferentPixels(image1, image2)).isZero();
    }

    @Test
    @DisplayName("Разный seed даёт разный результат")
    void differentSeedProducesDifferentImage() {
        BufferedImage image1 = FlameRenderer.render(config, new Random(222222));
        BufferedImage image2 = FlameRenderer.render(config, new Random(111111));

        assertThat(countDifferentPixels(image1, image2)).isNotZero();
    }

    // Если 0 значит все пиксели у картинок равны
    private static int countDifferentPixels(BufferedImage img1, BufferedImage img2) {
        if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
            throw new IllegalArgumentException("Размеры изображений не совпадают");
        }

        int differentPixels = 0;

        for (int y = 0; y < img1.getHeight(); y++) {
            for (int x = 0; x < img1.getWidth(); x++) {
                if (img1.getRGB(x, y) != img2.getRGB(x, y)) {
                    differentPixels++;
                }
            }
        }

        return differentPixels;
    }

    private static void assertPoint(NonLinearTransform transform, Point input, double expectedX, double expectedY) {
        Point actual = transform.apply(input);
        assertEquals(expectedX, actual.x(), 1e-10, transform.getName() + ": x");
        assertEquals(expectedY, actual.y(), 1e-10, transform.getName() + ": y");
    }
}
