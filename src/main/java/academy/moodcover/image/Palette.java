package academy.moodcover.image;

// Палитрая нужна для перевода цветовой темы в таблицу rgb цветов
public class Palette {
    private static final double COLOR_CHANNEL = 255.0;
    private RGB[] table = new RGB[256];

    public Palette(ColorThemes theme) {
        RGB[] colors = theme.getColors();
        int m = colors.length;
        for (int i = 0; i < table.length; i++) {
            double t = (double) i / COLOR_CHANNEL;
            double pos = t * (m - 1);
            double j = Math.floor(pos);
            if (j == m - 1) {
                j = m - 2;
            }

            double s = pos - j;

            int rounded = Math.toIntExact(Math.round(j));
            RGB rgb = new RGB(
                    (int) ((1 - s) * colors[rounded].r() + s * colors[rounded + 1].r()),
                    (int) ((1 - s) * colors[rounded].g() + s * colors[rounded + 1].g()),
                    (int) ((1 - s) * colors[rounded].b() + s * colors[rounded + 1].b()));
            table[i] = rgb;
        }
    }
    // По цветовому индексу берем нужный цвет на каждом шаге
    public RGB colorAt(double index) {
        if (index < 0) {
            index = 0;
        } else if (index > 1) {
            index = 1;
        }

        int k = (int) Math.round(index * COLOR_CHANNEL);
        return table[k];
    }
}
