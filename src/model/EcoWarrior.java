package model;

import java.util.Random;

/**
 * Pasukan Eco Warrior (Sel Darah Putih).
 * Bergerak patroli di arena, memiliki HP (dapat gugur jika terkena serangan virus),
 * dan menembakkan antibodi jika menjadi unit terdekat dari target yang diklik pemain.
 */
public class EcoWarrior extends Entity {
    private static final Random RNG = new Random();

    /** Koordinat tujuan patroli sementara */
    private double waypointX;
    private double waypointY;
    /** Sisa waktu tunggu sebelum dapat menembak kembali (detik) */
    private double shootCooldown;
    /** Durasi jeda antar tembakan unit ini */
    private final double maxCooldown;
    /** Timer efek kilatan cahaya saat baru menembak */
    private double shootFlashTimer = 0;
    /** Timer efek kilatan merah saat terkena serangan musuh */
    private double hitFlashTimer = 0;

    /** Health Points (HP) unit saat ini */
    private int hp;
    /** Kapasitas maksimal HP unit */
    private final int maxHp;

    public EcoWarrior(double x, double y, double speed, double maxCooldown, int maxHp) {
        super(x, y, speed, 42);
        this.maxCooldown = maxCooldown;
        this.shootCooldown = 0;
        this.maxHp = maxHp;
        this.hp = maxHp;
        pickNewWaypoint(960, 540);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        if (shootCooldown > 0) {
            shootCooldown = Math.max(0, shootCooldown - dt);
        }
        if (shootFlashTimer > 0) {
            shootFlashTimer = Math.max(0, shootFlashTimer - dt);
        }
        if (hitFlashTimer > 0) {
            hitFlashTimer = Math.max(0, hitFlashTimer - dt);
        }

        // Bergerak menuju waypoint patroli; jika sudah dekat, pilih titik baru
        double dist = distanceTo(waypointX, waypointY);
        if (dist < 16) {
            pickNewWaypoint(arenaWidth, arenaHeight);
        } else {
            double dx = (waypointX - x) / dist;
            double dy = (waypointY - y) / dist;
            x += dx * speed * dt;
            y += dy * speed * dt;
        }

        // Batasi posisi agar tidak keluar arena atau menutupi kotak HUD kiri atas
        x = Math.max(40, Math.min(arenaWidth - 40, x));
        y = Math.max(145, Math.min(arenaHeight - 50, y));
    }

    /**
     * Memilih titik patroli acak di area aman arena (di bawah kotak HUD).
     */
    private void pickNewWaypoint(int arenaWidth, int arenaHeight) {
        int minX = Math.max(80, (int) (arenaWidth * 0.18));
        int maxX = Math.max(minX + 50, arenaWidth - 80);
        int minY = 150;
        int maxY = Math.max(minY + 50, arenaHeight - 80);
        this.waypointX = minX + RNG.nextInt(maxX - minX);
        this.waypointY = minY + RNG.nextInt(maxY - minY);
    }

    /**
     * Mengecek apakah unit ini aktif dan cooldown tembaknya sudah selesai.
     */
    public boolean canShoot() {
        return active && shootCooldown <= 0;
    }

    /**
     * Mengaktifkan cooldown dan efek visual sesaat setelah unit menembak.
     */
    public void triggerShoot() {
        this.shootCooldown = maxCooldown;
        this.shootFlashTimer = 0.22;
    }

    /**
     * Mengurangi HP unit saat terkena EnemyProjectile; menonaktifkan unit jika HP habis.
     */
    public void takeDamage(int amount) {
        this.hp = Math.max(0, this.hp - amount);
        this.hitFlashTimer = 0.25;
        if (this.hp <= 0) {
            this.active = false;
        }
    }

    public boolean isShootingFlash() {
        return shootFlashTimer > 0;
    }

    public boolean isHitFlash() {
        return hitFlashTimer > 0;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public double getHpRatio() {
        return maxHp <= 0 ? 0 : (double) hp / maxHp;
    }
}
