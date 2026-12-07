package com.onix322;

public record AspectRatio(int width, int height) {

    public static AspectRatio of(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0, got " + width + "x" + height);
        }
        int divisor = gcd(width, height);
        return new AspectRatio(width / divisor, height / divisor);
    }

    public double value() {
        return (double) width / height;
    }

    @Override
    public String toString() {
        return width + ":" + height;
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }
}
