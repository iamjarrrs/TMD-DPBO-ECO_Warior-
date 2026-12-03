package model;

/**
 * Proyektil semprotan antibodi/air yang ditembakkan oleh EcoWarrior terdekat
 * menuju target Destroyer, InfectionFire, atau EnemyProjectile.
 */
public class Projectile extends Entity {
    /** Referensi entitas target yang dikejar proyektil */
    private final Entity target;
    /** Titik awal tembakan (untuk menggambar garis jejak visual) */
    private final double startX;
    private final double startY;
    /** Penanda apakah proyektil berhasil mengenai target */
    private boolean hitTarget = false;

    public Projectile(double startX, double startY, Entity target, double speed) {
        super(startX, startY, speed, 16);
        this.startX = startX;
        this.startY = startY;
        this.target = target;
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        if (target == null || !target.isActive()) {
            active = false;
            return;
        }

        double dx = target.getX() - x;
        double dy = target.getY() - y;
        double dist = Math.sqrt(dx * dx + dy * dy);

        // Deteksi tumbukan dengan target berdasarkan jarak langkah frame ini
        if (dist <= speed * dt + (target.getSize() * 0.38)) {
            x = target.getX();
            y = target.getY();
            hitTarget = true;
            active = false;
        } else {
            x += (dx / dist) * speed * dt;
            y += (dy / dist) * speed * dt;
        }
    }

    public boolean hasHitTarget() {
        return hitTarget;
    }

    public Entity getTarget() {
        return target;
    }

    public double getStartX() {
        return startX;
    }

    public double getStartY() {
        return startY;
    }
}
