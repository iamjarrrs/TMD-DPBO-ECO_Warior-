package model;

/**
 * Proyektil racun/spora yang ditembakkan oleh Destroyer ke arah EcoWarrior atau Lymph Base.
 * Memiliki kecepatan, ukuran, dan damage berbeda sesuai tipe Virus penembaknya,
 * serta dapat diklik pemain untuk dihalau oleh EcoWarrior terdekat.
 */
public class EnemyProjectile extends Entity {
    /** Komponen kecepatan horizontal dan vertikal */
    private final double vx;
    private final double vy;
    /** Damage jika mengenai pasukan EcoWarrior */
    private final int warriorDamage;
    /** Damage jika mengenai markas Lymph Base */
    private final double baseDamage;
    /** Jenis virus penembak (menentukan warna & ukuran peluru) */
    private final Destroyer.VirusType sourceType;
    /** Batas waktu hidup peluru agar tidak bertahan selamanya */
    private double lifeTime = 4.5;

    public EnemyProjectile(double startX, double startY, double targetX, double targetY,
                           double speed, int warriorDamage, double baseDamage,
                           int size, Destroyer.VirusType sourceType) {
        super(startX, startY, speed, size);
        this.warriorDamage = warriorDamage;
        this.baseDamage = baseDamage;
        this.sourceType = sourceType;
        double dx = targetX - startX;
        double dy = targetY - startY;
        double dist = Math.max(1.0, Math.sqrt(dx * dx + dy * dy));
        this.vx = (dx / dist) * speed;
        this.vy = (dy / dist) * speed;
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        x += vx * dt;
        y += vy * dt;
        lifeTime -= dt;
        if (lifeTime <= 0 || x < 0 || x > arenaWidth || y < 0 || y > arenaHeight) {
            active = false;
        }
    }

    public int getWarriorDamage() {
        return warriorDamage;
    }

    public double getBaseDamage() {
        return baseDamage;
    }

    public Destroyer.VirusType getSourceType() {
        return sourceType;
    }
}
