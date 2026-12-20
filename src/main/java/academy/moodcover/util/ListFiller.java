package academy.moodcover.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.jspecify.annotations.Nullable;

public final class ListFiller {
    private ListFiller() {}

    public static <T extends Enum<T>> List<String> fill(@Nullable List<String> list, int n, T[] values, Random random) {

        if (list == null) {
            list = new ArrayList<>();
        }

        while (list.size() < n) {
            list.add(values[random.nextInt(values.length)].name());
        }

        return list;
    }
}
