package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;

import academy.moodcover.config.Preset;
import academy.moodcover.image.ColorThemes;
import academy.moodcover.util.ListFiller;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ListFillerTest {
    @Test
    void missingAndEmptyListsProduceSamePresetsWithFixedSeed() {
        var first = ListFiller.fill(null, 5, Preset.values(), new Random(42));
        var second = ListFiller.fill(new ArrayList<>(), 5, Preset.values(), new Random(42));
        assertThat(first).hasSize(5).containsExactlyElementsOf(second);
    }

    @Test
    void fillsOnlyMissingEntriesAndPreservesDuplicates() {
        var input = new ArrayList<>(List.of("warm", "warm"));
        var result = ListFiller.fill(input, 3, new ColorThemes[] {ColorThemes.MONO}, new Random(42));
        assertThat(result).containsExactly("warm", "warm", "MONO");
    }
}
