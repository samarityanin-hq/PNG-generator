package academy.moodcover.image;

import java.awt.image.BufferedImage;

public class PixelBuffer {
    private final int width;
    private final int height;
    private double[] r;
    private double[] g;
    private double[] b;
    private double[] alpha;

    public PixelBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        int size = width * height;
        this.r = new double[size];
        this.g = new double[size];
        this.b = new double[size];
        this.alpha = new double[size];
    }

    public void addColor(Pixel pixel, RGB rgb) {
        int index = pixel.py() * width + pixel.px();
        r[index] += rgb.r();
        g[index] += rgb.g();
        b[index] += rgb.b();
        alpha[index] += 1;
    }

    public BufferedImage toImage() {

        return null;
    }
}
