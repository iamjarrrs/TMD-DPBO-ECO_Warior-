package model;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Menyimpan seluruh state arena permainan selama satu sesi berlangsung.
 * Menggunakan CopyOnWriteArrayList agar aman diakses bersamaan oleh Thread Game Loop
 * dan Swing Event Dispatch Thread saat rendering.
 */
public class GameState {
    private final List<EcoWarrior> warriors = new CopyOnWriteArrayList<>();
    private final List<Destroyer> destroyers = new CopyOnWriteArrayList<>();
    private final List<InfectionFire> fires = new CopyOnWriteArrayList<>();
    private final List<Projectile> projectiles = new CopyOnWriteArrayList<>();
    private final List<EnemyProjectile> enemyProjectiles = new CopyOnWriteArrayList<>();
    private final List<FloatingText> floatingTexts = new CopyOnWriteArrayList<>();
    private final List<Particle> particles = new CopyOnWriteArrayList<>();

    /** Perolehan statistik pada sesi permainan saat ini */
    private int sessionDestroyer = 0;
    private int sessionFire = 0;
    private int sessionAchievement = 0;

    /** Kesehatan tubuh (0 - 100%); jika habis maka Game Over */
    private double bodyHealth = 100.0;
    /** Gelombang serangan saat ini (1 s/d 5) */
    private int wave = 1;
    /** Jumlah hit beruntun untuk pengali skor Combo */
    private int comboCount = 0;
    private double comboTimer = 0;
    /** Progres respawn pasukan baru di Lymph Base (0.0 - 1.0) */
    private double warriorRespawnProgress = 0;

    /** Target yang sedang disorot kursor & EcoWarrior terdekat yang siap menembak */
    private Entity hoverTarget = null;
    private EcoWarrior nearestHoverWarrior = null;

    private boolean gameOver = false;
    private boolean victory = false;
    private String gameOverReason = "";

    private final int arenaWidth = 960;
    private final int arenaHeight = 540;

    public List<EcoWarrior> getWarriors() {
        return warriors;
    }

    public List<Destroyer> getDestroyers() {
        return destroyers;
    }

    public List<InfectionFire> getFires() {
        return fires;
    }

    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    public List<EnemyProjectile> getEnemyProjectiles() {
        return enemyProjectiles;
    }

    public List<FloatingText> getFloatingTexts() {
        return floatingTexts;
    }

    public List<Particle> getParticles() {
        return particles;
    }

    public int getSessionDestroyer() {
        return sessionDestroyer;
    }

    public int incrementDestroyer(int bonusMultiplier) {
        this.sessionDestroyer++;
        int points = 15 * bonusMultiplier;
        this.sessionAchievement += points;
        return points;
    }

    public int getSessionFire() {
        return sessionFire;
    }

    public int incrementFire(int bonusMultiplier) {
        this.sessionFire++;
        int points = 10 * bonusMultiplier;
        this.sessionAchievement += points;
        return points;
    }

    public int getSessionAchievement() {
        return sessionAchievement;
    }

    public double getBodyHealth() {
        return bodyHealth;
    }

    public void damageHealth(double amount) {
        this.bodyHealth = Math.max(0, this.bodyHealth - amount);
    }

    public void healHealth(double amount) {
        this.bodyHealth = Math.min(100.0, this.bodyHealth + amount);
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public int getComboCount() {
        return comboCount;
    }

    public void setComboCount(int comboCount) {
        this.comboCount = comboCount;
    }

    public double getComboTimer() {
        return comboTimer;
    }

    public void setComboTimer(double comboTimer) {
        this.comboTimer = comboTimer;
    }

    public double getWarriorRespawnProgress() {
        return warriorRespawnProgress;
    }

    public void setWarriorRespawnProgress(double warriorRespawnProgress) {
        this.warriorRespawnProgress = warriorRespawnProgress;
    }

    public Entity getHoverTarget() {
        return hoverTarget;
    }

    public void setHoverTarget(Entity hoverTarget) {
        this.hoverTarget = hoverTarget;
    }

    public EcoWarrior getNearestHoverWarrior() {
        return nearestHoverWarrior;
    }

    public void setNearestHoverWarrior(EcoWarrior nearestHoverWarrior) {
        this.nearestHoverWarrior = nearestHoverWarrior;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isVictory() {
        return victory;
    }

    public void setVictory(boolean victory) {
        this.victory = victory;
    }

    public void addBonusAchievement(int bonus) {
        this.sessionAchievement += bonus;
    }

    public void setGameOver(boolean gameOver, String reason) {
        this.gameOver = gameOver;
        this.gameOverReason = reason;
    }

    public String getGameOverReason() {
        return gameOverReason;
    }

    public int getArenaWidth() {
        return arenaWidth;
    }

    public int getArenaHeight() {
        return arenaHeight;
    }
}
