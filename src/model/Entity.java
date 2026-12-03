package model;

/**
 * Kelas abstrak induk untuk seluruh entitas di arena permainan.
 * Menerapkan konsep Abstraction, Encapsulation, dan Hierarchical Inheritance:
 * EcoWarrior, Destroyer, InfectionFire, Projectile, dan EnemyProjectile mewarisi kelas ini.
 */
public abstract class Entity {
    /** Koordinat posisi X entitas di arena */
    protected double x;
    /** Koordinat posisi Y entitas di arena */
    protected double y;
    /** Kecepatan gerak entitas dalam piksel per detik */
    protected double speed;
    /** Diameter/ukuran visual dan hitbox entitas dalam piksel */
    protected int size;
    /** Status aktif; jika false maka entitas akan dihapus dari arena pada akhir frame */
    protected boolean active = true;

    public Entity(double x, double y, double speed, int size) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.size = size;
    }

    /**
     * Memperbarui logika pergerakan dan state entitas setiap frame (Polymorphism).
     */
    public abstract void update(double dt, int arenaWidth, int arenaHeight);

    /**
     * Menghitung jarak Euclidean dari entitas ini ke titik target (tx, ty).
     * Digunakan untuk mencari EcoWarrior terdekat dan deteksi tumbukan.
     */
    public double distanceTo(double tx, double ty) {
        double dx = tx - this.x;
        double dy = ty - this.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Mengecek apakah titik klik mouse (px, py) berada dalam area hitbox entitas.
     */
    public boolean containsPoint(double px, double py, double hitPadding) {
        return distanceTo(px, py) <= (size / 2.0) + hitPadding;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getSize() {
        return size;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
