package academy.moodcover.transform;

public record AffineParam(double a, double b, double c, double d, double e, double f) {
    public Point transform(Point point) {
        double xNew = a * point.x() + b * point.y() + c;
        double yNew = d * point.x() + e * point.y() + f;
        return new Point(xNew, yNew);
    }
}
