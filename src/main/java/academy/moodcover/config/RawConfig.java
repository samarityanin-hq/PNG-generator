package academy.moodcover.config;

import academy.moodcover.transform.AffineParam;
import academy.moodcover.transform.FlameFunction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.jspecify.annotations.Nullable;

// Конфиг для чтения из json-a
// можно обойтись без подавления,
// если допустимо изменять структуру json-a
// и собрать допустим все по дто-шкам
// по типу image: {
//  width, height, output
// } и тд
@SuppressWarnings({"ParameterNumber"})
public class RawConfig {
    private @Nullable Integer width;
    private @Nullable Integer height;
    private @Nullable Long iterations;
    private @Nullable Long seed;
    private @Nullable Integer threads;
    private @Nullable String output;
    private @Nullable String preset;
    private @Nullable String palette;
    private @Nullable Double gamma;
    private @Nullable Integer symLevel;
    private @Nullable List<FlameFunction> functions;
    private @Nullable List<AffineParam> affineParams;

    public RawConfig() {}

    @JsonCreator
    public RawConfig(
            @JsonProperty(value = "width") @Nullable Integer width,
            @JsonProperty(value = "height") @Nullable Integer height,
            @JsonProperty(value = "iterations") @Nullable Long iterations,
            @JsonProperty(value = "seed") @Nullable Long seed,
            @JsonProperty(value = "threads") @Nullable Integer threads,
            @JsonProperty(value = "output") @Nullable String output,
            @JsonProperty(value = "preset") @Nullable String preset,
            @JsonProperty(value = "palette") @Nullable String palette,
            @JsonProperty(value = "functions") @Nullable List<FlameFunction> functions,
            @JsonProperty(value = "affineParams") @Nullable List<AffineParam> affineParams,
            @JsonProperty(value = "gamma") @Nullable Double gamma,
            @JsonProperty(value = "symLevel") @Nullable Integer symLevel) {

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
        this.gamma = gamma;
        this.symLevel = symLevel;
    }

    @Nullable
    public Integer getWidth() {
        return width;
    }

    @Nullable
    public Integer getHeight() {
        return height;
    }

    @Nullable
    public Long getIterations() {
        return iterations;
    }

    @Nullable
    public Long getSeed() {
        return seed;
    }

    @Nullable
    public Integer getThreads() {
        return threads;
    }

    @Nullable
    public String getOutput() {
        return output;
    }

    @Nullable
    public String getPreset() {
        return preset;
    }

    @Nullable
    public String getPalette() {
        return palette;
    }

    @Nullable
    public List<FlameFunction> getFunctions() {
        return functions;
    }

    @Nullable
    public List<AffineParam> getAffineParams() {
        return affineParams;
    }

    @Nullable
    public Double getGamma() {
        return gamma;
    }

    @Nullable
    public Integer getSymLevel() {
        return symLevel;
    }

    public void setWidth(@Nullable Integer width) {
        this.width = width;
    }

    public void setHeight(@Nullable Integer height) {
        this.height = height;
    }

    public void setIterations(@Nullable Long iterations) {
        this.iterations = iterations;
    }

    public void setSeed(@Nullable Long seed) {
        this.seed = seed;
    }

    public void setThreads(@Nullable Integer threads) {
        this.threads = threads;
    }

    public void setOutput(@Nullable String output) {
        this.output = output;
    }

    public void setPreset(@Nullable String preset) {
        this.preset = preset;
    }

    public void setFunctions(@Nullable List<FlameFunction> functions) {
        this.functions = functions;
    }

    public void setPalette(@Nullable String palette) {
        this.palette = palette;
    }

    public void setAffineParams(@Nullable List<AffineParam> affineParams) {
        this.affineParams = affineParams;
    }

    public void setGamma(@Nullable Double gamma) {
        this.gamma = gamma;
    }

    public void setSymLevel(@Nullable Integer symLevel) {
        this.symLevel = symLevel;
    }
}
