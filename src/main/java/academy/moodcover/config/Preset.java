package academy.moodcover.config;

import java.util.Locale;

public enum Preset {
    CHILL,
    ENERGY,
    FOCUS,
    PARTY;

    public String getResourcePath() {
        return "/presets/" + name().toLowerCase(Locale.ROOT) + ".json";
    }

    public static Preset fromName(String name) {
        String normalized = name.toLowerCase();
        for (Preset preset : Preset.values()) {
            if (normalized.equals(preset.name().toLowerCase())) {
                return preset;
            }
        }
        throw new IllegalArgumentException("Неизвестный пресет: " + normalized);
    }
}
