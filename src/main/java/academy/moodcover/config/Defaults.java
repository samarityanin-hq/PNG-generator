package academy.moodcover.config;

import java.util.List;

public final class Defaults {
    public static final Preset PRESET = Preset.CHILL;
    public static final long SEED = 5L;
    public static final int THREADS = 1;
    public static final String OUTPUT = "result.png";
    public static final double GAMMA = 1.0;
    public static final int SYMMETRY_LEVEL = 1;
    public static final List<Integer> DEFAULT_THREADS_FOR_BENCHMARK = List.of(1, 2, 4, 8);

    private Defaults() {}
}
