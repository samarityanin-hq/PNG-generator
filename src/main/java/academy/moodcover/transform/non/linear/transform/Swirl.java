package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;
import academy.moodcover.util.FuncCalculation;

public class Swirl implements NonLinearTransform {
    @Override
    public String getName() {
        return "swirl";
    }

    @Override
    public Point apply(Point p) {
        double r2 = FuncCalculation.calculateR2(p.x(), p.y());
        double sinR = Math.sin(r2);
        double cosR = Math.cos(r2);
        double newX = p.x() * sinR - p.y() * cosR;
        double newY = p.x() * cosR + p.y() * sinR;
        return new Point(newX, newY);
    }
}
