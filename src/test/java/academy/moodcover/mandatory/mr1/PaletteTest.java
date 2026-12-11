package academy.moodcover.mandatory.mr1;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.image.ColorThemes;
import academy.moodcover.image.Palette;
import academy.moodcover.image.RGB;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PaletteTest {

    private final Palette palette = new Palette(ColorThemes.MONO);

    @Test
    @DisplayName("Индекс 0 возвращает первый цвет палитры")
    void shouldReturnFirstColorForZeroIndex() {
        RGB expected = new RGB(0, 0, 0);

        assertThat(palette.colorAt(0)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Индекс 1 возвращает последний цвет палитры")
    void shouldReturnLastColorForOneIndex() {
        RGB expected = new RGB(255, 255, 255);

        assertThat(palette.colorAt(1)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Корректность интерполяции цвета в середине палитры")
    void shouldReturnMiddleColorForHalfIndex() {
        RGB expected = new RGB(128, 128, 128);

        assertThat(palette.colorAt(0.5)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Отрицательный индекс ограничивается нулём")
    void shouldClampNegativeIndexToZero() {
        RGB expected = palette.colorAt(0);

        assertThat(palette.colorAt(-0.5)).isEqualTo(expected);
        assertThat(palette.colorAt(-100)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Индекс больше единицы ограничивается единицей")
    void shouldClampIndexGreaterThanOneToOne() {
        RGB expected = palette.colorAt(1);

        assertThat(palette.colorAt(1.5)).isEqualTo(expected);
        assertThat(palette.colorAt(100)).isEqualTo(expected);
    }

    @Test
    @DisplayName("Одинаковый индекс палитры возвращается одинаковый цвет")
    void shouldReturnSameColorForSameIndex() {
        RGB first = palette.colorAt(0.42);
        RGB second = palette.colorAt(0.42);

        assertThat(second).isEqualTo(first);
    }

    @Test
    @DisplayName("Для всех допустимых индексов палитра возвращает ненулевой цвет")
    void shouldReturnNonNullColorForEveryValidIndex() {
        for (int i = 0; i <= 255; i++) {
            double index = i / 255.0;

            assertThat(palette.colorAt(index))
                    .as("Цвет для индекса %s не должен быть null", index)
                    .isNotNull();
        }
    }
}
