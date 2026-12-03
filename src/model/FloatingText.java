package model;

import java.awt.Color;

/**
 * Teks melayang singkat untuk feedback visual (+skor, Combo, damage, Blocked, Miss).
 */
public class FloatingText {
    private double x;
    private double y;
    private final String text;
    private final Color color;
    private double age = 0;
    private final double maxAge = 0.85;

    public FloatingText(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }

    /** Menggerakkan teks perlahan ke atas selama masa hidupnya */
    public void update(double dt) {
        age += dt;
        y -= 32.0 * dt;
    }

    public boolean isAlive() {
        return age < maxAge;
    }

    /** Menghitung transparansi memudar (fade-out) */
    public float getAlpha() {
        return (float) Math.max(0.0, 1.0 - (age / maxAge));
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getText() {
        return text;
    }

    public Color getColor() {
        return color;
    }
}
