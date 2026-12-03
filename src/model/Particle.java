package model;

import java.awt.Color;

/**
 * Partikel efek ledakan kecil saat virus dilumpuhkan, api padam, atau peluru dihalau.
 */
public class Particle {
    private double x;
    private double y;
    private final double vx;
    private final double vy;
    private final Color color;
    private double age = 0;
    private final double maxAge;
    private final int size;

    public Particle(double x, double y, double vx, double vy, Color color, int size, double maxAge) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
        this.size = size;
        this.maxAge = maxAge;
    }

    public void update(double dt) {
        age += dt;
        x += vx * dt;
        y += vy * dt;
    }

    public boolean isAlive() {
        return age < maxAge;
    }

    public float getAlpha() {
        return (float) Math.max(0.0, 1.0 - (age / maxAge));
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Color getColor() {
        return color;
    }

    public int getSize() {
        return size;
    }
}
