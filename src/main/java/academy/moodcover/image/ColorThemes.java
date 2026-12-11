package academy.moodcover.image;

// Палитры цветов
// Сапрес на магические цифры тут очень даже логичен
// т.к. это конкретные значения разных палитр
@SuppressWarnings("MagicNumber")
public enum ColorThemes {
    PASTEL,
    WARM,
    COLD,
    NEON,
    MONO;

    public RGB[] getColors() {
        return switch (this) {
            case PASTEL ->
                new RGB[] {
                    new RGB(255, 179, 186),
                    new RGB(255, 223, 186),
                    new RGB(255, 255, 186),
                    new RGB(186, 255, 201),
                    new RGB(186, 225, 255)
                };
            case WARM ->
                new RGB[] {
                    new RGB(74, 13, 13),
                    new RGB(168, 50, 50),
                    new RGB(232, 93, 4),
                    new RGB(255, 159, 28),
                    new RGB(255, 224, 102)
                };
            case COLD ->
                new RGB[] {
                    new RGB(0, 20, 80),
                    new RGB(0, 85, 170),
                    new RGB(0, 150, 200),
                    new RGB(72, 202, 228),
                    new RGB(180, 240, 255)
                };
            case NEON ->
                new RGB[] {
                    new RGB(255, 0, 255),
                    new RGB(138, 0, 255),
                    new RGB(0, 102, 255),
                    new RGB(0, 255, 255),
                    new RGB(0, 255, 102)
                };
            case MONO ->
                new RGB[] {
                    new RGB(0, 0, 0),
                    new RGB(64, 64, 64),
                    new RGB(128, 128, 128),
                    new RGB(191, 191, 191),
                    new RGB(255, 255, 255)
                };
        };
    }

    public static ColorThemes fromName(String name) {
        String normalized = name.toLowerCase();
        for (ColorThemes theme : ColorThemes.values()) {
            if (normalized.equals(theme.name().toLowerCase())) {
                return theme;
            }
        }
        throw new IllegalArgumentException("Неизвестная палитра: " + normalized);
    }
}
