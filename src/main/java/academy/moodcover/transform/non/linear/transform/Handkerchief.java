package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;
import academy.moodcover.util.FuncCalculation;

public class Handkerchief implements NonLinearTransform {
    @Override
    public String getName() {
        return "handkerchief";
    }

    @Override
    public Point apply(Point p) {
        double r = FuncCalculation.calculateR(p.x(), p.y());
        double polar = FuncCalculation.calculatePolarAngle(p.x(), p.y());
        double newX = r * Math.sin(polar + r);
        double newY = r * Math.cos(polar - r);
        return new Point(newX, newY);
    }
}
