package academy.moodcover.cli.converter;

import academy.moodcover.transform.FlameFunction;
import picocli.CommandLine;
import picocli.CommandLine.TypeConversionException;

public class FlameFunctionCliConverter implements CommandLine.ITypeConverter<FlameFunction> {
    @Override
    public FlameFunction convert(String s) {
        int index = s.indexOf(":");
        if (index == -1) {
            throw new TypeConversionException("Ожидается формат swirl:1.0,horseshoe:0.8, сейчас: " + s);
        }

        return new FlameFunction(s.substring(0, index), Double.parseDouble(s.substring(index + 1)));
    }
}
