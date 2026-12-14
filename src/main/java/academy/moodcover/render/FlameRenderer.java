package academy.moodcover.render;

import academy.moodcover.chaos.game.ChaosGame;
import academy.moodcover.config.Config;
import academy.moodcover.image.PixelBuffer;
import java.awt.image.BufferedImage;
import java.util.Random;

public final class FlameRenderer {
    private FlameRenderer() {}

    public static BufferedImage render(Config config, Random random) {
        PixelBuffer buffer = new PixelBuffer(config.width(), config.height());
        ChaosGame game = new ChaosGame(config, random);
        game.run(buffer);

        return buffer.toImage();
    }
}
