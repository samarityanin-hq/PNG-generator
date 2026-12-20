package academy.moodcover.mandatory.mr3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import academy.moodcover.transform.Point;
import academy.moodcover.util.Symmetry;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SymmetryTest {
    @ParameterizedTest
    @CsvSource({"1,0,2,1", "2,1,-2,-1", "4,1,-1,2", "4,3,1,-2"})
    void rotatesAroundOrigin(int level, int index, double x, double y) {
        Symmetry symmetry = new Symmetry(level);
        Point rotated = symmetry.rotate(new Point(2, 1), index);
        assertThat(symmetry.level()).isEqualTo(level);
        assertThat(rotated.x()).isCloseTo(x, within(1e-12));
        assertThat(rotated.y()).isCloseTo(y, within(1e-12));
    }
}
