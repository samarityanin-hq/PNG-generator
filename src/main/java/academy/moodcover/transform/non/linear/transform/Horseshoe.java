package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;
import academy.moodcover.util.FuncCalculation;

public class Horseshoe implements NonLinearTransform {
    @Override
    public String getName() {
        return "horseshoe";
    }

    @Override
    public Point apply(Point p) {
        double r = FuncCalculation.calculateR(p.x(), p.y());
        double newX = ((p.x() - p.y()) * (p.x() + p.y())) / r;
        double newY = (2 * p.x() * p.y()) / r;
        return new Point(newX, newY);
    }
}
