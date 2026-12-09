package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;

public interface NonLinearTransform {
    String getName();

    Point apply(Point p);
}
