package model;

/**
 * Titik Api / Infeksi (InfectionFire) yang disebarkan oleh Destroyer.
 * Selama aktif, titik ini berdenyut dan menguras Body Health secara perlahan.
 */
public class InfectionFire extends Entity {
    /** Lama waktu titik infeksi berada di arena (untuk animasi denyut) */
    private double age = 0;

    public InfectionFire(double x, double y) {
        super(x, y, 0, 34);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        age += dt;
    }

    /**
     * Menghasilkan faktor skala berdenyut (0.78 - 1.06) menggunakan fungsi sinus.
     */
    public double getPulseScale() {
        return 0.92 + 0.14 * Math.sin(age * 6.0);
    }

    public double getAge() {
        return age;
    }
}
