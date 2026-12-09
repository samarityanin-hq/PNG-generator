package academy.moodcover;

import academy.moodcover.image.ColorThemes;
import academy.moodcover.image.Palette;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Точка входа в MoodCover. */
@SuppressWarnings({"NullAway", "unused", "ImmutableEnumChecker"})
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {}

    public static void main(String[] args) {
        LOG.debug("Аргументы запуска: {}", String.join(" ", args));

        Palette palette = new Palette(ColorThemes.MONO);
        System.out.println(palette.colorAt(0));
        System.out.println(palette.colorAt(1));
        System.out.println(palette.colorAt(0.5));
    }
}
