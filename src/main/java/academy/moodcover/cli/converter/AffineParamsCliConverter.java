package academy.moodcover.cli.converter;

import academy.moodcover.transform.AffineParam;
import picocli.CommandLine;
import picocli.CommandLine.TypeConversionException;

public class AffineParamsCliConverter implements CommandLine.ITypeConverter<AffineParam> {
    private static final int COEFFICIENT_COUNT = 6;

    @Override
    public AffineParam convert(String s) {
        String[] parts = s.split(",", -1);
        if (parts.length != COEFFICIENT_COUNT) {
            throw new TypeConversionException("Ожидается 6 параметров через запятую, получено: " + s);
        }
        var coefficients =
                java.util.Arrays.stream(parts).mapToDouble(Double::parseDouble).iterator();
        return new AffineParam(
                coefficients.nextDouble(),
                coefficients.nextDouble(),
                coefficients.nextDouble(),
                coefficients.nextDouble(),
                coefficients.nextDouble(),
                coefficients.nextDouble());
    }
}
