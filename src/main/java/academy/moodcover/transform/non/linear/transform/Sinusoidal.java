package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;

public class Sinusoidal implements NonLinearTransform {
    @Override
    public String getName() {
        return "sinusoidal";
    }

    @Override
    public Point apply(Point p) {
        double newX = Math.sin(p.x());
        double newY = Math.sin(p.y());
        return new Point(newX, newY);
    }
}
