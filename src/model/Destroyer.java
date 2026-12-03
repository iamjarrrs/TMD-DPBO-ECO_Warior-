package model;

import java.util.Random;

/**
 * Pasukan Destroyer (Virus/Bakteri).
 * Memiliki 3 variasi tipe (NORMAL, SPEEDER, MUTANT), animasi transisi keluar bunker
 * dari bulat kecil ke ukuran normal (kebal sementara agar tidak di-spawn-camp),
 * menyebarkan titik infeksi (InfectionFire), serta dapat menembak balik.
 */
public class Destroyer extends Entity {
    /** Fase hidup virus: SPAWNING (keluar bunker, kebal) -> ACTIVE (siap bertarung) */
    public enum SpawnState {
        SPAWNING,
        ACTIVE
    }

    /** Variasi jenis virus dengan ukuran, kecepatan, HP, dan damage berbeda */
    public enum VirusType {
        NORMAL,
        SPEEDER,
        MUTANT
    }

    private static final Random RNG = new Random();

    private final VirusType type;
    private SpawnState state = SpawnState.SPAWNING;
    /** Progres animasi spawn (0.0 sampai 1.0 selama 0.65 detik) */
    private double spawnProgress = 0.0;
    /** Faktor skala ukuran saat transisi membesar dari bulat kecil */
    private double spawnScale = 0.15;

    private int hp;
    private final int maxHp;

    private double waypointX;
    private double waypointY;
    /** Timer penyebaran titik infeksi (InfectionFire) */
    private double fireSpreadTimer;
    private final double fireSpreadInterval;
    private boolean readyToSpawnFire = false;

    /** Timer serangan balik proyektil racun ke EcoWarrior / Lymph Base */
    private double attackTimer;
    private final double attackInterval;
    private boolean readyToAttack = false;
    private double hitFlashTimer = 0;

    public Destroyer(double x, double y, VirusType type, int maxHp, double speed, double fireSpreadInterval, double attackInterval) {
        super(x, y, speed, type == VirusType.MUTANT ? 58 : (type == VirusType.SPEEDER ? 36 : 44));
        this.type = type;
        this.maxHp = maxHp;
        this.hp = this.maxHp;
        this.fireSpreadInterval = fireSpreadInterval;
        this.fireSpreadTimer = fireSpreadInterval * 0.55;
        this.attackInterval = attackInterval;
        // Tembakan pertama terjadi cepat setelah keluar dari perisai spawn
        this.attackTimer = (type == VirusType.MUTANT) ? 0.55 : (0.7 + RNG.nextDouble() * 0.6);
        pickNewWaypoint(960, 540);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        if (hitFlashTimer > 0) {
            hitFlashTimer = Math.max(0, hitFlashTimer - dt);
        }

        // Fase SPAWNING: transisi membesar + keluar perlahan dari bunker sarang
        if (state == SpawnState.SPAWNING) {
            spawnProgress += dt / 0.65;
            x += 55.0 * dt;
            y -= 45.0 * dt;
            if (spawnProgress >= 1.0) {
                spawnProgress = 1.0;
                spawnScale = 1.0;
                state = SpawnState.ACTIVE;
            } else {
                // Kurva membal (overshoot): membesar ke 1.15 lalu kembali ke 1.0
                if (spawnProgress < 0.75) {
                    spawnScale = 0.15 + (spawnProgress / 0.75) * 1.0;
                } else {
                    double tail = (spawnProgress - 0.75) / 0.25;
                    spawnScale = 1.15 - tail * 0.15;
                }
            }
            return;
        }

        // Fase ACTIVE: bergerak menuju waypoint
        double dist = distanceTo(waypointX, waypointY);
        if (dist < 18) {
            pickNewWaypoint(arenaWidth, arenaHeight);
        } else {
            double dx = (waypointX - x) / dist;
            double dy = (waypointY - y) / dist;
            x += dx * speed * dt;
            y += dy * speed * dt;
        }

        // Batasi posisi agar tetap di area permainan dan di bawah kotak HUD
        x = Math.max(45, Math.min(arenaWidth - 45, x));
        y = Math.max(145, Math.min(arenaHeight - 55, y));

        fireSpreadTimer -= dt;
        if (fireSpreadTimer <= 0) {
            fireSpreadTimer = fireSpreadInterval;
            readyToSpawnFire = true;
        }

        attackTimer -= dt;
        if (attackTimer <= 0) {
            attackTimer = attackInterval;
            readyToAttack = true;
        }
    }

    private void pickNewWaypoint(int arenaWidth, int arenaHeight) {
        if (type == VirusType.SPEEDER) {
            // Speeder cenderung menyusup mendekati sisi kanan (area Lymph Base)
            int minX = (int) (arenaWidth * 0.45);
            int maxX = arenaWidth - 70;
            int minY = 150;
            int maxY = arenaHeight - 70;
            this.waypointX = minX + RNG.nextInt(Math.max(40, maxX - minX));
            this.waypointY = minY + RNG.nextInt(Math.max(40, maxY - minY));
        } else {
            int minX = 90;
            int maxX = Math.max(minX + 60, (int) (arenaWidth * 0.85));
            int minY = 150;
            int maxY = Math.max(minY + 60, arenaHeight - 85);
            this.waypointX = minX + RNG.nextInt(maxX - minX);
            this.waypointY = minY + RNG.nextInt(maxY - minY);
        }
    }

    /**
     * Mengurangi HP virus saat terkena tembakan antibodi; mengembalikan true jika hancur.
     */
    public boolean takeDamage(int amount) {
        this.hp = Math.max(0, this.hp - amount);
        this.hitFlashTimer = 0.18;
        if (this.hp <= 0) {
            this.active = false;
            return true;
        }
        // Mutant membalas lebih cepat setiap kali ditembak
        if (this.type == VirusType.MUTANT) {
            this.attackTimer = Math.min(this.attackTimer, 0.35);
        }
        return false;
    }

    public boolean consumeFireSpawnReady() {
        if (readyToSpawnFire && state == SpawnState.ACTIVE) {
            readyToSpawnFire = false;
            return true;
        }
        return false;
    }

    public boolean consumeAttackReady() {
        if (readyToAttack && state == SpawnState.ACTIVE) {
            readyToAttack = false;
            return true;
        }
        return false;
    }

    public VirusType getType() {
        return type;
    }

    public SpawnState getState() {
        return state;
    }

    public double getSpawnScale() {
        return spawnScale;
    }

    public double getSpawnProgress() {
        return spawnProgress;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public boolean isHitFlash() {
        return hitFlashTimer > 0;
    }
}
