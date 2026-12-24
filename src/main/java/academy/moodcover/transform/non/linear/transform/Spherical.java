package academy.moodcover.transform.non.linear.transform;

import academy.moodcover.transform.Point;
import academy.moodcover.util.FuncCalculation;

public class Spherical implements NonLinearTransform {
    @Override
    public String getName() {
        return "spherical";
    }

    @Override
    public Point apply(Point p) {
        double r2 = FuncCalculation.calculateR2(p.x(), p.y());
        // В начале координат инверсия не определена. Оставляем точку на месте.
        if (r2 == 0) {
            return p;
        }
        double newX = p.x() / r2;
        double newY = p.y() / r2;
        return new Point(newX, newY);
    }
}
