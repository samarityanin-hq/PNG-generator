package academy.moodcover.config;

import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// Конфиг для чтения из json-a
// можно обойтись без подавления,
// если допустимо изменять структуру json-a
// и собрать допустим все по дто-шкам
// по типу image: {
//  width, height, output
// } и тд
@SuppressWarnings("ParameterNumber")
public class RawConfig {
    private int width;
    private int height;
    private long iterations;
    private long seed;
    private int threads;
    private String output;
    private String preset;
    private String palette;
    private List<FlameFunction> functions;
    private List<AffineParam> affineParams;

    @JsonCreator
    public RawConfig(
            @JsonProperty(value = "width") Integer width,
            @JsonProperty(value = "height") Integer height,
            @JsonProperty(value = "iterations") Long iterations,
            @JsonProperty(value = "seed") Long seed,
            @JsonProperty(value = "threads") Integer threads,
            @JsonProperty(value = "output") String output,
            @JsonProperty(value = "preset") String preset,
            @JsonProperty(value = "palette") String palette,
            @JsonProperty(value = "functions") List<FlameFunction> functions,
            @JsonProperty(value = "affineParams") List<AffineParam> affineParams) {

        this.width = width;
        this.height = height;
        this.iterations = iterations;
        this.seed = seed;
        this.threads = threads;
        this.output = output;
        this.preset = preset;
        this.palette = palette;
        this.functions = functions;
        this.affineParams = affineParams;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public long getIterations() {
        return iterations;
    }

    public long getSeed() {
        return seed;
    }

    public int getThreads() {
        return threads;
    }

    public String getOutput() {
        return output;
    }

    public String getPreset() {
        return preset;
    }

    public String getPalette() {
        return palette;
    }

    public List<FlameFunction> getFunctions() {
        return functions;
    }

    public List<AffineParam> getAffineParams() {
        return affineParams;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setIterations(int iterations) {
        this.iterations = iterations;
    }

    public void setSeed(long seed) {
        this.seed = seed;
    }

    public void setThreads(int threads) {
        this.threads = threads;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public void setPreset(String preset) {
        this.preset = preset;
    }

    public void setFunctions(List<FlameFunction> functions) {
        this.functions = functions;
    }

    public void setPalette(String palette) {
        this.palette = palette;
    }

    public void setAffineParams(List<AffineParam> affineParams) {
        this.affineParams = affineParams;
    }
}
