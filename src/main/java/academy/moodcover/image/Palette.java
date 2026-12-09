package academy.moodcover.image;

import java.util.Arrays;

public class Palette {
    private RGB[] table = new RGB[256];

    public Palette(ColorThemes theme) {
        int m = theme.getColors().length;
        for (int i = 0; i < table.length; i++) {
            double t = (double) i / 255.0;
            double pos = t * (m - 1);
            double j = Math.floor(pos);
            if (j == m - 1) {
                j = m - 2;
            }

            double s = pos - j;

            RGB[] c = theme.getColors();
            int rounded = Math.toIntExact(Math.round(j));
            RGB rgb = new RGB(
                    (int) ((1 - s) * c[rounded].r() + s * c[rounded + 1].r()),
                    (int) ((1 - s) * c[rounded].g() + s * c[rounded + 1].g()),
                    (int) ((1 - s) * c[rounded].b() + s * c[rounded + 1].b()));
            table[i] = rgb;
        }

        System.out.println(Arrays.toString(table));
    }

    public RGB colorAt(double index) {
        if (index < 0){
            index = 0;
        } else if (index > 1) {
            index = 1;
        }

        int k = (int) Math.round(index * 255);
        return table[k];
    }

}
