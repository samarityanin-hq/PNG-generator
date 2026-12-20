package academy.moodcover.util;

import academy.moodcover.transform.Point;

// Класс для расчета уровня симетрии
public class Symmetry {
    private final double[] cos;
    private final double[] sin;

    public Symmetry(int level) {
        cos = new double[level];
        sin = new double[level];

        for (int i = 0; i < level; i++) {
            double angle = 2 * Math.PI * i / level;
            cos[i] = Math.cos(angle);
            sin[i] = Math.sin(angle);
        }
    }

    public Point rotate(Point point, int index) {
        double x = point.x() * cos[index] - point.y() * sin[index];
        double y = point.x() * sin[index] + point.y() * cos[index];

        return new Point(x, y);
    }

    public int level() {
        return cos.length;
    }
}
