package academy.moodcover.chaos.game;

import academy.moodcover.config.Config;
import academy.moodcover.config.FlameFunction;
import academy.moodcover.image.Palette;
import academy.moodcover.image.Pixel;
import academy.moodcover.image.PixelBuffer;
import academy.moodcover.image.RGB;
import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.Point;
import academy.moodcover.transform.non.linear.transform.NonLinearTransform;

import java.util.Optional;
import java.util.Random;
@SuppressWarnings({"NullAway", "unused", "ImmutableEnumChecker"})
public class ChaosGame {
    private final Config config;
    private final Random random;
    private final double ymin = -1.0;
    private final double ymax = 1.0;
    private final double xmin;
    private final double xmax;

    public ChaosGame(Config config, Random random) {
        if (config == null){
            throw new IllegalArgumentException("Пустая конфигурация");
        }
        this.config = config;
        this.random = random;
        double aspect = (double) config.width() / config.height();
        this.xmin = ymin * aspect;
        this.xmax = ymax * aspect;
    }

    public void run(PixelBuffer buffer) {

        Palette palette = new Palette(config.theme());
        Point point = new Point(random.nextDouble(-1, 1), random.nextDouble(-1, 1));
        double colorIndex = random.nextDouble(0, 1);

        for (long i = 0; i < config.iterations(); i++) {
            point = getFuncName().apply(affineTransform().transform(point));
            colorIndex = (colorIndex + )/2;
            RGB rgb = palette.colorAt(colorIndex);
            if (i >= 20){
                Optional<Pixel> pixel = toPixel(point);
                if (pixel.isEmpty()){
                    continue;
                }
                buffer.addColor(pixel.get(), rgb);
            }
        }
    }

    private Optional<Pixel> toPixel(Point point) {
        int px = Math.toIntExact(Math.round((point.x() - xmin) / (xmax - xmin) * config.width()));
        int py = Math.toIntExact(Math.round((point.y() - ymin) / (ymax - ymin) * config.height()));
        if (!((0 <= px && px < config.width()) && (0 <= py && py < config.height()))){
            return Optional.empty();
        }
        return Optional.of(new Pixel(px, py));
    }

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
