package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;
import academy.moodcover.util.FuncCalculation;

public class Spiral implements NonLinearTransform {
    @Override
    public String getName() {
        return "spiral";
    }

    @Override
    public Point apply(Point p) {
        double r = FuncCalculation.calculateR(p.x(), p.y());
        double polar = FuncCalculation.calculatePolarAngle(p.x(), p.y());
        double newX = 1 / r * (Math.cos(polar) + Math.sin(r));
        double newY = 1 / r * (Math.sin(polar) - Math.cos(r));
        return new Point(newX, newY);
    }
}
