package academy.moodcover.util;

public final class FuncCalculation {
    private FuncCalculation() {}

    public static double calculateR(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }

    public static double calculateR2(double x, double y) {
        return x * x + y * y;
    }

    public static double calculatePolarAngle(double x, double y) {
        return Math.atan2(x, y);
    }
}
