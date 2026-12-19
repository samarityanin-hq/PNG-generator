package academy.moodcover.config;

import java.util.Locale;

public enum Preset {
    CHILL,
    ENERGY,
    FOCUS,
    PARTY,
    VORTEX,
    BLOOM,
    SILK,
    PULSE,
    ORBIT,
    FLARE,
    ECHO;

    public String getResourcePath() {
        return "/presets/" + name().toLowerCase(Locale.ROOT) + ".json";
    }

    public static Preset fromName(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        for (Preset preset : Preset.values()) {
            if (normalized.equals(preset.name().toLowerCase(Locale.ROOT))) {
                return preset;
            }
        }
        throw new IllegalArgumentException("Неизвестный пресет: " + normalized);
    }
}
