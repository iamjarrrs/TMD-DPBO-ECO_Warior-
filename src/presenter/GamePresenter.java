package presenter;

import java.awt.Color;
import java.util.Random;
import javax.swing.SwingUtilities;
import model.Achievement;
import model.AchievementDAO;
import model.Destroyer;
import model.Destroyer.VirusType;
import model.EcoWarrior;
import model.EnemyProjectile;
import model.Entity;
import model.FloatingText;
import model.GameState;
import model.InfectionFire;
import model.Particle;
import model.Projectile;
import util.AudioManager;
import view.IGameView;

/**
 * Presenter untuk Arena Permainan (pola MVP).
 * Mengimplementasikan Runnable untuk menjalankan Game Loop 60 FPS pada Thread terpisah.
 * Mengatur mekanik pasukan Eco Warrior, serangan balik 3 tipe Virus, pencegatan peluru,
 * sistem Combo, progresi 5 Wave, serta penyimpanan skor ke database tachievement.
 */
public class GamePresenter implements Runnable {
    /** Target frame rate (60 FPS) dan durasi per frame dalam detik */
    private static final int TARGET_FPS = 60;
    private static final double FRAME_TIME_SEC = 1.0 / TARGET_FPS;
    /** Jeda waktu respawn pasukan Eco Warrior di Lymph Base */
    private static final double WARRIOR_SPAWN_INTERVAL = 4.4;
    /** Total gelombang serangan untuk mencapai kondisi menang (Victory) */
    private static final int MAX_WAVES = 5;
    /** Durasi tiap gelombang dalam detik (5 wave x 15 detik = 75 detik) */
    private static final double WAVE_DURATION_SEC = 15.0;
    private static final Random RNG = new Random();

    private final IGameView view;
    private final AchievementDAO dao;
    private final AudioManager audio;

    private Thread gameThread;
    private volatile boolean running = false;
    private boolean savedThisSession = false;

    private Achievement currentPlayer;
    private GameState state;

    private double destroyerSpawnTimer = 0;
    private double warriorSpawnTimer = WARRIOR_SPAWN_INTERVAL;
    private double elapsedTime = 0;
    private boolean finalPhaseAnnounced = false;
    private int lastHoverX = -1;
    private int lastHoverY = -1;

    // Bonus dari akumulasi achievement sebelumnya
    private double warriorCooldown = 0.50;
    private int bonusMaxCap = 0;
    private int warriorMaxHp = 3;

    public GamePresenter(IGameView view, AchievementDAO dao, AudioManager audio) {
        this.view = view;
        this.dao = dao;
        this.audio = audio;
    }

    /**
     * Memulai sesi permainan baru untuk pemain terpilih dan menjalankan Thread Game Loop.
     */
    public void startGame(Achievement player) {
        stopLoopOnly();
        this.currentPlayer = player;
        this.state = new GameState();
        this.savedThisSession = false;
        this.destroyerSpawnTimer = 0.8;
        this.warriorSpawnTimer = WARRIOR_SPAWN_INTERVAL;
        this.elapsedTime = 0;
        this.finalPhaseAnnounced = false;

        // Reward dari achievement sebelumnya: bonus kecil awal, cooldown lebih cepat, HP lebih tebal
        int bonusTier = Math.min(3, player.getAchievement() / 250);
        int initialWarriors = (bonusTier >= 2) ? 3 : 2;
        this.bonusMaxCap = (bonusTier >= 1) ? 1 : 0;
        this.warriorCooldown = Math.max(0.28, 0.50 - (bonusTier * 0.06));
        this.warriorMaxHp = 3 + (bonusTier >= 2 ? 1 : 0);

        for (int i = 0; i < initialWarriors; i++) {
            spawnEcoWarrior();
        }
        spawnDestroyer();

        running = true;
        gameThread = new Thread(this, "BioDefense-GameLoop");
        gameThread.start();
    }

    /**
     * Loop utama permainan pada Thread terpisah: menghitung delta time (dt),
     * memperbarui logika game, lalu meminta View merender ulang di EDT.
     */
    @Override
    public void run() {
        long lastTime = System.nanoTime();

        while (running) {
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1_000_000_000.0;
            lastTime = now;
            if (dt > 0.05) {
                dt = 0.05;
            }

            if (!state.isGameOver()) {
                updateGame(dt);
            }

            SwingUtilities.invokeLater(() -> view.renderGame(state));

            long sleepMs = (long) ((FRAME_TIME_SEC - ((System.nanoTime() - now) / 1_000_000_000.0)) * 1000);
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void updateGame(double dt) {
        elapsedTime += dt;
        int currentWave = Math.min(MAX_WAVES, 1 + (int) (elapsedTime / WAVE_DURATION_SEC));
        if (currentWave > state.getWave()) {
            state.setWave(currentWave);
            String waveMsg = (currentWave == MAX_WAVES) ? "FINAL WAVE " + currentWave + "!" : "WAVE " + currentWave + "!";
            state.getFloatingTexts().add(new FloatingText(
                    state.getArenaWidth() / 2.0 - 55, 70,
                    waveMsg, new Color(130, 245, 255)
            ));
        }

        boolean spawningFinished = elapsedTime >= (MAX_WAVES * WAVE_DURATION_SEC);
        if (spawningFinished && !finalPhaseAnnounced) {
            finalPhaseAnnounced = true;
            state.getFloatingTexts().add(new FloatingText(
                    state.getArenaWidth() / 2.0 - 110, 95,
                    "BERSIHKAN SISA VIRUS UNTUK MENANG!", new Color(130, 255, 175)
            ));
        }

        // Update Combo Timer
        if (state.getComboTimer() > 0) {
            state.setComboTimer(Math.max(0, state.getComboTimer() - dt));
            if (state.getComboTimer() == 0) {
                state.setComboCount(0);
            }
        }

        int w = state.getArenaWidth();
        int h = state.getArenaHeight();

        // 1. Auto-spawn Destroyer (berhenti jika durasi Wave 5 sudah selesai)
        if (!spawningFinished) {
            double spawnInterval = Math.max(1.05, 2.4 - (currentWave - 1) * 0.26);
            destroyerSpawnTimer -= dt;
            if (destroyerSpawnTimer <= 0 && state.getDestroyers().size() < 9 + currentWave) {
                spawnDestroyer();
                destroyerSpawnTimer = spawnInterval;
            }
        }

        // 2. Auto-spawn Eco Warrior bertahap per wave (Wave 1: maks 3, naik +1 tiap wave)
        int currentMaxWarriors = Math.min(8, 2 + state.getWave() + bonusMaxCap);
        if (state.getWarriors().size() < currentMaxWarriors) {
            warriorSpawnTimer -= dt;
            state.setWarriorRespawnProgress(1.0 - Math.max(0, warriorSpawnTimer / WARRIOR_SPAWN_INTERVAL));
            if (warriorSpawnTimer <= 0) {
                spawnEcoWarrior();
                warriorSpawnTimer = WARRIOR_SPAWN_INTERVAL;
            }
        } else {
            warriorSpawnTimer = WARRIOR_SPAWN_INTERVAL;
            state.setWarriorRespawnProgress(1.0);
        }

        // 3. Update seluruh entitas (Polymorphism)
        for (EcoWarrior warrior : state.getWarriors()) {
            warrior.update(dt, w, h);
        }

        double baseRightX = w - 75.0;
        double baseRightY = h - 75.0;

        for (Destroyer d : state.getDestroyers()) {
            d.update(dt, w, h);
            if (d.consumeFireSpawnReady() && state.getFires().size() < 24) {
                state.getFires().add(new InfectionFire(d.getX(), d.getY()));
            }
            if (d.consumeAttackReady()) {
                fireEnemyProjectile(d, baseRightX, baseRightY);
            }
            // Speeder yang berhasil menerobos ke Lymph Base melukai Body Health
            if (d.getType() == VirusType.SPEEDER && d.distanceTo(baseRightX, baseRightY) < 50) {
                d.setActive(false);
                state.damageHealth(10.0);
                state.getFloatingTexts().add(new FloatingText(baseRightX - 30, baseRightY - 45, "-10 HP!", new Color(255, 85, 100)));
                spawnBurstParticles(d.getX(), d.getY(), new Color(255, 110, 60), 10);
                audio.playDestroyerHitSfx();
            }
        }

        for (InfectionFire fire : state.getFires()) {
            fire.update(dt, w, h);
        }

        for (Projectile p : state.getProjectiles()) {
            p.update(dt, w, h);
            if (p.hasHitTarget()) {
                handlePlayerProjectileHit(p.getTarget());
            }
        }

        for (EnemyProjectile ep : state.getEnemyProjectiles()) {
            ep.update(dt, w, h);
            if (ep.isActive()) {
                checkEnemyProjectileCollision(ep, baseRightX, baseRightY);
            }
        }

        for (FloatingText ft : state.getFloatingTexts()) {
            ft.update(dt);
        }
        for (Particle pt : state.getParticles()) {
            pt.update(dt);
        }

        // 4. Bersihkan entitas mati
        state.getWarriors().removeIf(ew -> !ew.isActive());
        state.getDestroyers().removeIf(d -> !d.isActive());
        state.getFires().removeIf(f -> !f.isActive());
        state.getProjectiles().removeIf(p -> !p.isActive());
        state.getEnemyProjectiles().removeIf(ep -> !ep.isActive());
        state.getFloatingTexts().removeIf(ft -> !ft.isAlive());
        state.getParticles().removeIf(pt -> !pt.isAlive());

        // 5. Punishment: titik infeksi aktif menguras Body Health
        if (!state.getFires().isEmpty()) {
            double drain = state.getFires().size() * 1.15 * dt;
            state.damageHealth(drain);
        }

        // Update indikator hover target & nearest warrior
        updateHoverIndicator();

        // 6. Cek kondisi Game Over atau Victory
        if (state.getBodyHealth() <= 0) {
            triggerGameEnd(false, "Kesehatan Tubuh (Body Health) habis akibat serangan virus & infeksi!");
        } else if (state.getFires().size() >= 18) {
            triggerGameEnd(false, "Infeksi menyebar tak terkendali (>= 18 titik aktif)!");
        } else if (spawningFinished && state.getDestroyers().isEmpty()) {
            state.addBonusAchievement(100);
            triggerGameEnd(true, "Selamat! Seluruh 5 Wave Virus berhasil dibasmi! (+100 Bonus Achievement)");
        }
    }

    private void fireEnemyProjectile(Destroyer d, double baseRightX, double baseRightY) {
        EcoWarrior targetWarrior = findNearestAnyWarrior(d.getX(), d.getY());
        double tx = baseRightX;
        double ty = baseRightY;
        if (targetWarrior != null && (d.distanceTo(targetWarrior.getX(), targetWarrior.getY()) < 260 || RNG.nextDouble() < 0.7)) {
            tx = targetWarrior.getX();
            ty = targetWarrior.getY();
        }

        int wave = state.getWave();
        int waveBonusSpeed = (wave - 1) * 14;
        double projSpeed;
        int warriorDmg;
        double baseDmg;
        int projSize;

        switch (d.getType()) {
            case SPEEDER -> {
                projSpeed = 295.0 + waveBonusSpeed;
                warriorDmg = (wave >= 5) ? 2 : 1;
                baseDmg = 6.0 + (wave * 1.2);
                projSize = 10;
            }
            case MUTANT -> {
                projSpeed = 175.0 + (waveBonusSpeed * 0.65);
                warriorDmg = 2;
                baseDmg = 9.5 + (wave * 1.6);
                projSize = 19;
            }
            default -> {
                projSpeed = 215.0 + waveBonusSpeed;
                warriorDmg = (wave >= 5) ? 2 : 1;
                baseDmg = 4.5 + wave;
                projSize = 12;
            }
        }

        state.getEnemyProjectiles().add(new EnemyProjectile(
                d.getX(), d.getY(), tx, ty,
                projSpeed, warriorDmg, baseDmg, projSize, d.getType()
        ));

        // Di Wave 5 (Final), Mutant menembakkan 1 proyektil tambahan ke arah Lymph Base
        if (d.getType() == VirusType.MUTANT && wave >= 5) {
            state.getEnemyProjectiles().add(new EnemyProjectile(
                    d.getX(), d.getY(), baseRightX, baseRightY,
                    projSpeed * 0.92, 1, baseDmg * 0.75, projSize - 2, d.getType()
            ));
        }
    }

    private void checkEnemyProjectileCollision(EnemyProjectile ep, double baseRightX, double baseRightY) {
        // Kena Eco Warrior
        for (EcoWarrior ew : state.getWarriors()) {
            if (ew.isActive() && ew.distanceTo(ep.getX(), ep.getY()) <= (ew.getSize() * 0.5 + ep.getSize() * 0.4)) {
                ep.setActive(false);
                ew.takeDamage(ep.getWarriorDamage());
                spawnBurstParticles(ew.getX(), ew.getY(), new Color(255, 90, 140), 6);
                if (!ew.isActive()) {
                    state.getFloatingTexts().add(new FloatingText(ew.getX() - 25, ew.getY() - 15, "Unit Gugur!", new Color(255, 100, 115)));
                } else {
                    state.getFloatingTexts().add(new FloatingText(ew.getX() - 12, ew.getY() - 15, "-" + ep.getWarriorDamage(), new Color(255, 140, 150)));
                }
                return;
            }
        }
        // Kena Lymph Base
        if (ep.distanceTo(baseRightX, baseRightY) <= 44) {
            ep.setActive(false);
            state.damageHealth(ep.getBaseDamage());
            state.getFloatingTexts().add(new FloatingText(baseRightX - 24, baseRightY - 45, "-" + (int) ep.getBaseDamage() + " HP", new Color(255, 95, 110)));
            spawnBurstParticles(ep.getX(), ep.getY(), new Color(255, 70, 110), 7);
        }
    }

    private void handlePlayerProjectileHit(Entity target) {
        if (target instanceof Destroyer d) {
            boolean destroyed = d.takeDamage(1);
            if (destroyed) {
                int mult = advanceCombo();
                int pts = state.incrementDestroyer(mult);
                String label = mult > 1 ? "+" + pts + " (x" + mult + "!)" : "+" + pts;
                state.getFloatingTexts().add(new FloatingText(d.getX(), d.getY() - 10, label, new Color(130, 250, 255)));
                spawnBurstParticles(d.getX(), d.getY(), new Color(255, 90, 130), 12);
                audio.playDestroyerHitSfx();
            } else {
                state.getFloatingTexts().add(new FloatingText(d.getX(), d.getY() - 15, "Armor Hit!", new Color(255, 220, 110)));
                spawnBurstParticles(d.getX(), d.getY(), new Color(120, 240, 255), 5);
            }
        } else if (target instanceof InfectionFire f) {
            if (f.isActive()) {
                f.setActive(false);
                int mult = advanceCombo();
                int pts = state.incrementFire(mult);
                state.healHealth(1.0);
                String label = mult > 1 ? "+" + pts + " (x" + mult + "!)" : "+" + pts;
                state.getFloatingTexts().add(new FloatingText(f.getX(), f.getY() - 10, label, new Color(140, 255, 175)));
                spawnBurstParticles(f.getX(), f.getY(), new Color(100, 240, 255), 10);
                audio.playFireExtinguishSfx();
            }
        } else if (target instanceof EnemyProjectile ep) {
            if (ep.isActive()) {
                ep.setActive(false);
                state.addBonusAchievement(5);
                state.getFloatingTexts().add(new FloatingText(ep.getX(), ep.getY() - 10, "Blocked! +5", new Color(130, 245, 255)));
                spawnBurstParticles(ep.getX(), ep.getY(), new Color(255, 160, 200), 8);
                audio.playFireExtinguishSfx();
            }
        }
    }

    private int advanceCombo() {
        state.setComboCount(state.getComboCount() + 1);
        state.setComboTimer(2.6);
        return Math.min(4, 1 + (state.getComboCount() / 3));
    }

    private void spawnBurstParticles(double x, double y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double ang = RNG.nextDouble() * Math.PI * 2;
            double spd = 45 + RNG.nextDouble() * 110;
            state.getParticles().add(new Particle(
                    x, y,
                    Math.cos(ang) * spd,
                    Math.sin(ang) * spd,
                    color,
                    4 + RNG.nextInt(4),
                    0.35 + RNG.nextDouble() * 0.25
            ));
        }
    }

    public void handleMouseMove(int mouseX, int mouseY) {
        this.lastHoverX = mouseX;
        this.lastHoverY = mouseY;
        updateHoverIndicator();
    }

    private void updateHoverIndicator() {
        if (state == null || lastHoverX < 0 || lastHoverY < 0) {
            return;
        }
        Entity target = findTargetAt(lastHoverX, lastHoverY);
        state.setHoverTarget(target);
        if (target != null) {
            state.setNearestHoverWarrior(findNearestReadyWarrior(target.getX(), target.getY()));
        } else {
            state.setNearestHoverWarrior(null);
        }
    }

    public void handleMouseClick(int mouseX, int mouseY) {
        if (!running || state == null || state.isGameOver()) {
            return;
        }

        Entity target = findTargetAt(mouseX, mouseY);
        if (target == null) {
            state.getFloatingTexts().add(new FloatingText(mouseX - 12, mouseY, "Miss", new Color(180, 180, 210)));
            return;
        }

        EcoWarrior nearest = findNearestReadyWarrior(target.getX(), target.getY());
        if (nearest != null) {
            nearest.triggerShoot();
            double projSpeed = (target instanceof EnemyProjectile) ? 760.0 : 600.0;
            state.getProjectiles().add(new Projectile(nearest.getX(), nearest.getY(), target, projSpeed));
            audio.playShootSfx();
        } else {
            state.getFloatingTexts().add(new FloatingText(mouseX - 25, mouseY - 10, "Reloading!", new Color(255, 210, 110)));
        }
    }

    /**
     * Mencari target valid pada koordinat klik/hover mouse.
     * Prioritas: Peluru Musuh -> Virus Aktif -> Titik Infeksi.
     */
    private Entity findTargetAt(int mx, int my) {
        for (EnemyProjectile ep : state.getEnemyProjectiles()) {
            if (ep.isActive() && ep.containsPoint(mx, my, 18)) {
                return ep;
            }
        }
        for (Destroyer d : state.getDestroyers()) {
            // Virus yang masih SPAWNING (keluar bunker) kebal sementara agar tidak bisa di-spawn-camp
            if (d.isActive() && d.getState() == Destroyer.SpawnState.ACTIVE && d.containsPoint(mx, my, 15)) {
                return d;
            }
        }
        for (InfectionFire f : state.getFires()) {
            if (f.isActive() && f.containsPoint(mx, my, 15)) {
                return f;
            }
        }
        return null;
    }

    /**
     * Mencari pasukan Eco Warrior yang siap menembak dengan jarak terdekat ke target.
     */
    private EcoWarrior findNearestReadyWarrior(double tx, double ty) {
        EcoWarrior best = null;
        double minDist = Double.MAX_VALUE;
        for (EcoWarrior w : state.getWarriors()) {
            if (w.canShoot()) {
                double dist = w.distanceTo(tx, ty);
                if (dist < minDist) {
                    minDist = dist;
                    best = w;
                }
            }
        }
        return best;
    }

    private EcoWarrior findNearestAnyWarrior(double tx, double ty) {
        EcoWarrior best = null;
        double minDist = Double.MAX_VALUE;
        for (EcoWarrior w : state.getWarriors()) {
            if (w.isActive()) {
                double dist = w.distanceTo(tx, ty);
                if (dist < minDist) {
                    minDist = dist;
                    best = w;
                }
            }
        }
        return best;
    }

    private void spawnEcoWarrior() {
        double bx = state.getArenaWidth() - 75;
        double by = state.getArenaHeight() - 75;
        double speed = 98 + (state.getWave() * 4);
        state.getWarriors().add(new EcoWarrior(bx, by, speed, warriorCooldown, warriorMaxHp));
    }

    private void spawnDestroyer() {
        double bx = 75;
        double by = state.getArenaHeight() - 75;
        int wave = state.getWave();

        VirusType type = VirusType.NORMAL;
        double roll = RNG.nextDouble();
        if (wave >= 3 && roll < 0.24) {
            type = VirusType.MUTANT;
        } else if (wave >= 2 && roll < 0.52) {
            type = VirusType.SPEEDER;
        }

        int virusHp = switch (type) {
            case MUTANT -> 1 + wave;          // Wave 3: 4 HP, Wave 4: 5 HP, Wave 5: 6 HP
            case SPEEDER -> (wave >= 5) ? 2 : 1;
            default -> (wave >= 3) ? 2 : 1;   // Normal jadi 2 HP mulai Wave 3
        };

        double speed = switch (type) {
            case SPEEDER -> 122 + (wave * 8);
            case MUTANT -> 56 + (wave * 4.5);
            default -> 76 + (wave * 6);
        };
        double fireInterval = Math.max(1.5, 3.5 - (wave * 0.24));
        double attackInterval = switch (type) {
            case SPEEDER -> Math.max(1.4, 2.5 - (wave * 0.16));
            case MUTANT -> Math.max(1.6, 2.8 - (wave * 0.16));
            default -> Math.max(1.7, 3.3 - (wave * 0.20));
        };

        state.getDestroyers().add(new Destroyer(bx, by, type, virusHp, speed, fireInterval, attackInterval));
    }

    private void triggerGameEnd(boolean victory, String reason) {
        state.setVictory(victory);
        state.setGameOver(true, reason);
        running = false;
        saveProgressOnce();
        if (victory) {
            audio.playFireExtinguishSfx();
        } else {
            audio.playGameOverSfx();
        }

        SwingUtilities.invokeLater(() -> view.showGameEndDialog(
                victory,
                state.getSessionAchievement(),
                state.getSessionDestroyer(),
                state.getSessionFire(),
                reason
        ));
    }

    /**
     * Menangani penekanan tombol Space: menghentikan game loop, menyimpan progres ke DB,
     * dan kembali ke Menu Awal.
     */
    public void handleSpacePressed() {
        if (!running && (state == null || state.isGameOver())) {
            view.navigateToMenu();
            return;
        }
        stopLoopOnly();
        saveProgressOnce();
        view.navigateToMenu();
    }

    private synchronized void saveProgressOnce() {
        if (!savedThisSession && currentPlayer != null && state != null) {
            currentPlayer.addStats(
                    state.getSessionDestroyer(),
                    state.getSessionFire(),
                    state.getSessionAchievement()
            );
            dao.update(currentPlayer);
            savedThisSession = true;
        }
    }

    private void stopLoopOnly() {
        running = false;
        if (gameThread != null && gameThread.isAlive()) {
            gameThread.interrupt();
        }
    }
}
