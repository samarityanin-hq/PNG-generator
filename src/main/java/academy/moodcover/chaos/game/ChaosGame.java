package academy.moodcover.chaos.game;

import academy.moodcover.config.Config;
import academy.moodcover.image.Palette;
import academy.moodcover.image.Pixel;
import academy.moodcover.image.PixelBuffer;
import academy.moodcover.image.RGB;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import academy.moodcover.transform.Point;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;
import academy.moodcover.util.Symmetry;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Основной класс генерации изображения
public class ChaosGame {
    private static final Logger LOG = LoggerFactory.getLogger(ChaosGame.class);
    private static final int WARM_UP_ITERATIONS = 20;
    private final Config config;
    private final Random random;
    private final double ymin = -1.0;
    private final double ymax = 1.0;
    private final double xmin;
    private final double xmax;
    private final Symmetry symmetry;

    public ChaosGame(Config config, Random random) {
        if (config == null) {
            throw new IllegalArgumentException("Пустая конфигурация");
        }
        this.config = config;
        this.random = random;
        double aspect = (double) config.width() / config.height();
        this.xmin = ymin * aspect;
        this.xmax = ymax * aspect;
        this.symmetry = new Symmetry(config.symLevel());
    }

    // Алгоритм:
    // Генерируем точку в диапазоне [-1, 1)
    // Генерируем цветовой индекс [0, 1]
    // Первые 20 шагов не рисуются и работают как прогрев
    public void run(PixelBuffer buffer, long iterations) {
        LOG.info("Начало генерации");
        LOG.info("Текущий поток: {}", Thread.currentThread().getName());
        Palette palette = new Palette(config.theme());
        Point point = randomPoint();
        double colorIndex = random.nextDouble(0, 1);

        // На каждой итерации к точке применяем аффинное преобразование
        // и далее одно из нелинейных преобразований (у каждого нелин. преобр. есть свой вес -
        // вероятность его выпадения на каждом шаге)
        // т.к. цветовые индексы к функциям не были даны,я решил брать рандомно [0, 1].
        for (long i = -WARM_UP_ITERATIONS; i < iterations; i++) {
            double newColorIndex = random.nextDouble(0, 1);
            point = getFuncName().apply(affineTransform().transform(point));
            colorIndex = (colorIndex + newColorIndex) / 2;
            if (!Double.isFinite(point.x()) || !Double.isFinite(point.y())) {
                point = randomPoint();
            } else if (i >= 0) {
                RGB rgb = palette.colorAt(colorIndex);
                toPixel(point).ifPresent(pixel -> buffer.addColor(pixel, rgb));

                for (int j = 1; j < symmetry.level(); j++) {
                    Point rotated = symmetry.rotate(point, j);
                    toPixel(rotated).ifPresent(pixel -> buffer.addColor(pixel, rgb));
                }
            }
            if (i == iterations / 2) {
                LOG.info("Завершено 50% генерации");
            }
        }
        LOG.info("Завершили генерацию в потоке: {}", Thread.currentThread().getName());
    }

    private Point randomPoint() {
        return new Point(random.nextDouble(-1, 1), random.nextDouble(-1, 1));
    }

    private Optional<Pixel> toPixel(Point point) {
        double normalizedX = (point.x() - xmin) / (xmax - xmin);
        double normalizedY = (point.y() - ymin) / (ymax - ymin);

        if (normalizedX < 0 || normalizedX >= 1 || normalizedY < 0 || normalizedY >= 1) {
            return Optional.empty();
        }

        int px = (int) (normalizedX * config.width());
        int py = (int) (normalizedY * config.height());

        return Optional.of(new Pixel(px, py));
    }

    // подавление добавлено из-за избыточной проверки на null в мапе
    // метод фабрики гарантирует, что null значения в мапе не будет
    @SuppressWarnings("NullAway")
    private NonLinearTransform getFuncName() {
        double chance = random.nextDouble(0, 1);
        String name;
        for (FlameFunction f : config.funcChances()) {
            if (chance < f.weight()) {
                name = f.name();
                return config.transforms().get(name);
            }
        }
        name = config.funcChances().getLast().name();
        return config.transforms().get(name);
    }

    private AffineParam affineTransform() {
        int rand = random.nextInt(config.affineParams().size());
        return config.affineParams().get(rand);
    }
}
