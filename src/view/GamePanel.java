package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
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
import presenter.GamePresenter;

/**
 * Tampilan Arena Permainan (View dalam pola MVP).
 * Menampilkan background 16:9, Bunker, pasukan Eco Warrior, variasi Virus,
 * proyektil kedua belah pihak, indikator bidik terdekat, efek partikel, dan HUD.
 */
public class GamePanel extends JPanel implements IGameView {
    private final MainFrame frame;
    private GamePresenter presenter;
    private GameState currentState;
    private BufferedImage bgImage;
    private BufferedImage warriorSprite;
    private BufferedImage bunkerWarriorSprite;
    private BufferedImage bunkerVirusSprite;
    private BufferedImage virusNormalSprite;
    private BufferedImage virusSpeederSprite;
    private BufferedImage virusMutantSprite;
    private BufferedImage fireSprite;

    // State untuk Overlay Game Over / Victory kustom
    private boolean endOverlayVisible = false;
    private boolean endVictory = false;
    private int endAchievement = 0;
    private int endDestroyer = 0;
    private int endFire = 0;
    private String endReason = "";
    private final Rectangle btnMenuBounds = new Rectangle(380, 355, 200, 42);
    private boolean hoverReturnBtn = false;

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(960, 540));
        setBackground(new Color(26, 20, 52));
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        loadAssets();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (endOverlayVisible) {
                    if (btnMenuBounds.contains(e.getPoint())) {
                        closeOverlayAndReturn();
                    }
                    return;
                }
                if (presenter != null) {
                    presenter.handleMouseClick(e.getX(), e.getY());
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (endOverlayVisible) {
                    hoverReturnBtn = btnMenuBounds.contains(e.getPoint());
                    setCursor(Cursor.getPredefinedCursor(hoverReturnBtn ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                    return;
                }
                setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                if (presenter != null) {
                    presenter.handleMouseMove(e.getX(), e.getY());
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (endOverlayVisible && (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER)) {
                    closeOverlayAndReturn();
                    return;
                }
                if (e.getKeyCode() == KeyEvent.VK_SPACE && presenter != null) {
                    presenter.handleSpacePressed();
                }
            }
        });
    }

    private void closeOverlayAndReturn() {
        endOverlayVisible = false;
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        navigateToMenu();
    }

    private void loadAssets() {
        bgImage = loadImage("assets/bg_arena.jpg");
        warriorSprite = loadImage("assets/warrior.png");
        bunkerWarriorSprite = loadImage("assets/bunker_warrior.png");
        bunkerVirusSprite = loadImage("assets/bunker_virus.png");
        virusNormalSprite = loadImage("assets/virus_normal.png");
        virusSpeederSprite = loadImage("assets/virus_speeder.png");
        virusMutantSprite = loadImage("assets/virus_mutant.png");
        fireSprite = loadImage("assets/fire.png");
    }

    private BufferedImage loadImage(String path) {
        File file = new File(path);
        if (file.exists()) {
            try {
                BufferedImage img = ImageIO.read(file);
                if (img != null && path.endsWith(".png")) {
                    return trimTransparentBounds(img);
                }
                return img;
            } catch (IOException e) {
                System.err.println("[View] Gagal memuat " + path + ": " + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Menggambar sprite dengan mempertahankan rasio aspek asli agar tidak gepeng.
     */
    private void drawProportionalSprite(Graphics2D g2, BufferedImage sprite, int cx, int cy, int maxDim) {
        int sw = sprite.getWidth();
        int sh = sprite.getHeight();
        double ratio = (double) maxDim / Math.max(sw, sh);
        int dw = Math.max(8, (int) Math.round(sw * ratio));
        int dh = Math.max(8, (int) Math.round(sh * ratio));
        g2.drawImage(sprite, cx - dw / 2, cy - dh / 2, dw, dh, null);
    }

    /**
     * Memotong ruang transparan berlebih di pinggir sprite PNG agar ukuran karakter pas penuh.
     */
    private BufferedImage trimTransparentBounds(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int alpha = (img.getRGB(x, y) >>> 24) & 0xff;
                if (alpha > 15) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return img;
        }
        return img.getSubimage(minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
    }

    public void setPresenter(GamePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void renderGame(GameState state) {
        this.currentState = state;
        if (state != null && !state.isGameOver()) {
            this.endOverlayVisible = false;
        }
        repaint();
    }

    @Override
    public void showGameEndDialog(boolean victory, int sessionAchievement, int sessionDestroyer, int sessionFire, String reason) {
        this.endVictory = victory;
        this.endAchievement = sessionAchievement;
        this.endDestroyer = sessionDestroyer;
        this.endFire = sessionFire;
        this.endReason = reason;
        this.endOverlayVisible = true;
        this.hoverReturnBtn = false;
        repaint();
    }

    @Override
    public void navigateToMenu() {
        frame.showMenu();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (bgImage != null) {
            g2.drawImage(bgImage, 0, 0, w, h, null);
        } else {
            g2.setColor(new Color(28, 22, 56));
            g2.fillRect(0, 0, w, h);
        }

        drawBunkers(g2, w, h);

        if (currentState != null) {
            drawHoverTargeting(g2, currentState);

            for (InfectionFire fire : currentState.getFires()) {
                drawInfectionFire(g2, fire);
            }

            for (Destroyer d : currentState.getDestroyers()) {
                drawDestroyer(g2, d);
            }

            for (EcoWarrior warrior : currentState.getWarriors()) {
                drawEcoWarrior(g2, warrior);
            }

            for (Projectile p : currentState.getProjectiles()) {
                drawProjectile(g2, p);
            }

            for (EnemyProjectile ep : currentState.getEnemyProjectiles()) {
                drawEnemyProjectile(g2, ep);
            }

            for (Particle pt : currentState.getParticles()) {
                drawParticle(g2, pt);
            }

            for (FloatingText ft : currentState.getFloatingTexts()) {
                drawFloatingText(g2, ft);
            }

            drawHud(g2, currentState);
        }

        if (endOverlayVisible) {
            drawEndOverlay(g2, w, h);
        }

        g2.dispose();
    }

    private void drawEndOverlay(Graphics2D g2, int w, int h) {
        // Backdrop gelap transparan
        g2.setColor(new Color(10, 8, 24, 195));
        g2.fillRect(0, 0, w, h);

        int cardW = 460;
        int cardH = 290;
        int cardX = (w - cardW) / 2;
        int cardY = (h - cardH) / 2;

        Color accent = endVictory ? new Color(90, 245, 190) : new Color(255, 80, 110);

        // Kartu utama
        g2.setColor(new Color(24, 20, 48, 245));
        g2.fillRoundRect(cardX, cardY, cardW, cardH, 20, 20);
        g2.setColor(accent);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(cardX, cardY, cardW, cardH, 20, 20);

        // Judul
        String title = endVictory ? "VICTORY!" : "GAME OVER";
        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.setColor(accent);
        g2.drawString(title, cardX + (cardW - fmTitle.stringWidth(title)) / 2, cardY + 52);

        // Alasan
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        FontMetrics fmReason = g2.getFontMetrics();
        g2.setColor(new Color(210, 215, 240));
        String reasonLine = endReason;
        if (fmReason.stringWidth(reasonLine) > cardW - 40) {
            reasonLine = reasonLine.substring(0, Math.min(reasonLine.length(), 58)) + "...";
        }
        g2.drawString(reasonLine, cardX + (cardW - fmReason.stringWidth(reasonLine)) / 2, cardY + 84);

        // Kotak Statistik Sesi
        int boxX = cardX + 34;
        int boxY = cardY + 104;
        int boxW = cardW - 68;
        int boxH = 102;
        g2.setColor(new Color(34, 29, 68, 220));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);
        g2.setColor(new Color(80, 72, 130));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 12, 12);

        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(new Color(130, 245, 255));
        g2.drawString("Achievement Diperoleh", boxX + 20, boxY + 30);
        g2.drawString("+" + endAchievement, boxX + boxW - 75, boxY + 30);

        g2.setColor(new Color(255, 135, 155));
        g2.drawString("Virus Dilumpuhkan", boxX + 20, boxY + 58);
        g2.drawString(String.valueOf(endDestroyer), boxX + boxW - 75, boxY + 58);

        g2.setColor(new Color(255, 205, 110));
        g2.drawString("Infeksi Dipadamkan", boxX + 20, boxY + 86);
        g2.drawString(String.valueOf(endFire), boxX + boxW - 75, boxY + 86);

        // Tombol Kembali ke Menu
        btnMenuBounds.setBounds(cardX + (cardW - 210) / 2, cardY + 224, 210, 42);
        g2.setColor(hoverReturnBtn ? accent.brighter() : accent.darker());
        g2.fillRoundRect(btnMenuBounds.x, btnMenuBounds.y, btnMenuBounds.width, btnMenuBounds.height, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        String btnText = "Kembali ke Menu [SPACE]";
        FontMetrics fmBtn = g2.getFontMetrics();
        g2.drawString(btnText,
                btnMenuBounds.x + (btnMenuBounds.width - fmBtn.stringWidth(btnText)) / 2,
                btnMenuBounds.y + 26);
    }

    private void drawBunkers(Graphics2D g2, int w, int h) {
        // Bunker Destroyer (Kiri Bawah)
        int bxLeft = 75;
        int byBottom = h - 75;
        if (bunkerVirusSprite != null) {
            g2.drawImage(bunkerVirusSprite, bxLeft - 46, byBottom - 46, 92, 92, null);
        } else {
            g2.setColor(new Color(110, 15, 45, 195));
            g2.fillOval(bxLeft - 42, byBottom - 42, 84, 84);
            g2.setColor(new Color(255, 65, 100));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(bxLeft - 42, byBottom - 42, 84, 84);
        }
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(Color.WHITE);
        g2.drawString("Virus Hive", bxLeft - 28, byBottom + 56);

        // Bunker Eco Warrior (Kanan Bawah)
        int bxRight = w - 75;
        if (bunkerWarriorSprite != null) {
            g2.drawImage(bunkerWarriorSprite, bxRight - 46, byBottom - 46, 92, 92, null);
        } else {
            g2.setColor(new Color(15, 120, 160, 195));
            g2.fillOval(bxRight - 42, byBottom - 42, 84, 84);
            g2.setColor(new Color(120, 245, 255));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(bxRight - 42, byBottom - 42, 84, 84);
        }
        g2.setColor(Color.WHITE);
        g2.drawString("Lymph Base", bxRight - 34, byBottom + 56);

        // Bar respawn unit di atas Lymph Base
        if (currentState != null) {
            g2.setColor(new Color(20, 30, 50, 200));
            g2.fillRoundRect(bxRight - 32, byBottom - 54, 64, 7, 4, 4);
            g2.setColor(new Color(110, 245, 255));
            int fillW = (int) (64 * currentState.getWarriorRespawnProgress());
            g2.fillRoundRect(bxRight - 32, byBottom - 54, fillW, 7, 4, 4);
        }
    }

    private void drawHoverTargeting(Graphics2D g2, GameState state) {
        Entity target = state.getHoverTarget();
        if (target == null || !target.isActive()) {
            return;
        }
        Graphics2D tg = (Graphics2D) g2.create();
        float[] dash = {6f, 5f};
        tg.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));

        int tr = target.getSize() / 2 + 8;
        tg.setColor(new Color(120, 255, 240, 200));
        tg.drawOval((int) target.getX() - tr, (int) target.getY() - tr, tr * 2, tr * 2);

        EcoWarrior nearest = state.getNearestHoverWarrior();
        if (nearest != null && nearest.isActive()) {
            tg.setColor(new Color(120, 255, 240, 125));
            tg.drawLine((int) nearest.getX(), (int) nearest.getY(), (int) target.getX(), (int) target.getY());
        }
        tg.dispose();
    }

    private void drawEcoWarrior(Graphics2D g2, EcoWarrior w) {
        int x = (int) w.getX();
        int y = (int) w.getY();
        int r = w.getSize() / 2;

        g2.setColor(w.isHitFlash() ? new Color(255, 80, 100, 160)
                : (w.isShootingFlash() ? new Color(150, 255, 255, 140) : new Color(80, 215, 255, 65)));
        g2.fillOval(x - r - 5, y - r - 5, (r + 5) * 2, (r + 5) * 2);

        if (warriorSprite != null) {
            drawProportionalSprite(g2, warriorSprite, x, y, w.getSize() + 14);
        } else {
            g2.setColor(w.isHitFlash() ? new Color(255, 190, 200) : new Color(235, 250, 255));
            g2.fillOval(x - r, y - r, r * 2, r * 2);

            g2.setColor(new Color(40, 195, 235));
            g2.fillOval(x - r / 2, y - r / 2, r, r);

            g2.setColor(new Color(15, 75, 120));
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(x - r, y - r, r * 2, r * 2);
        }

        if (w.canShoot()) {
            g2.setColor(new Color(120, 255, 190));
            g2.fillOval(x - 4, y - r - 11, 8, 8);
        }

        // HP Bar jika terluka
        if (w.getHp() < w.getMaxHp()) {
            int barW = 32;
            g2.setColor(new Color(40, 20, 35, 200));
            g2.fillRect(x - barW / 2, y + r + 6, barW, 5);
            g2.setColor(new Color(100, 245, 165));
            g2.fillRect(x - barW / 2, y + r + 6, (int) (barW * w.getHpRatio()), 5);
        }
    }

    private void drawDestroyer(Graphics2D g2, Destroyer d) {
        Graphics2D dg = (Graphics2D) g2.create();
        int x = (int) d.getX();
        int y = (int) d.getY();
        double scale = d.getSpawnScale();
        int r = Math.max(6, (int) ((d.getSize() / 2.0) * scale));

        if (d.getState() == Destroyer.SpawnState.SPAWNING) {
            float alpha = (float) Math.max(0.35, d.getSpawnProgress());
            dg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            // Perisai bunker sementara selama transisi keluar sarang
            dg.setColor(new Color(220, 120, 255, 160));
            dg.setStroke(new BasicStroke(2f));
            dg.drawOval(x - r - 5, y - r - 5, (r + 5) * 2, (r + 5) * 2);
        }

        BufferedImage virusSprite = switch (d.getType()) {
            case SPEEDER -> virusSpeederSprite;
            case MUTANT -> virusMutantSprite;
            default -> virusNormalSprite;
        };

        if (virusSprite != null) {
            int maxDim = Math.max(12, (int) ((d.getSize() + 10) * scale));
            drawProportionalSprite(dg, virusSprite, x, y, maxDim);
        } else {
            Color bodyColor;
            Color spikeColor;
            if (d.isHitFlash()) {
                bodyColor = Color.WHITE;
                spikeColor = new Color(255, 210, 220);
            } else if (d.getType() == VirusType.SPEEDER) {
                bodyColor = new Color(235, 95, 30);
                spikeColor = new Color(255, 190, 50);
            } else if (d.getType() == VirusType.MUTANT) {
                bodyColor = new Color(125, 15, 70);
                spikeColor = new Color(255, 45, 120);
            } else {
                bodyColor = new Color(175, 25, 75);
                spikeColor = new Color(255, 65, 95);
            }

            dg.setColor(spikeColor);
            dg.setStroke(new BasicStroke(d.getType() == VirusType.MUTANT ? 4f : 3f));
            int spikes = d.getType() == VirusType.MUTANT ? 10 : 8;
            for (int i = 0; i < spikes; i++) {
                double ang = (2 * Math.PI * i) / spikes;
                int sx = x + (int) (Math.cos(ang) * (r + 7 * scale));
                int sy = y + (int) (Math.sin(ang) * (r + 7 * scale));
                dg.drawLine(x, y, sx, sy);
                dg.fillOval(sx - 3, sy - 3, 6, 6);
            }

            dg.setColor(bodyColor);
            dg.fillOval(x - r, y - r, r * 2, r * 2);
            dg.setColor(new Color(45, 10, 25));
            dg.setStroke(new BasicStroke(2f));
            dg.drawOval(x - r, y - r, r * 2, r * 2);

            if (scale > 0.55) {
                dg.setColor(new Color(255, 230, 80));
                dg.fillOval(x - r / 2, y - r / 4, 6, 6);
                dg.fillOval(x + r / 2 - 6, y - r / 4, 6, 6);
            }
        }

        // HP Bar untuk Mutant Virus
        if (d.getMaxHp() > 1 && d.getState() == Destroyer.SpawnState.ACTIVE) {
            int barW = 40;
            dg.setColor(new Color(30, 10, 20, 210));
            dg.fillRect(x - barW / 2, y - r - 12, barW, 5);
            dg.setColor(new Color(255, 75, 130));
            dg.fillRect(x - barW / 2, y - r - 12, (int) (barW * ((double) d.getHp() / d.getMaxHp())), 5);
        }

        dg.dispose();
    }

    private void drawInfectionFire(Graphics2D g2, InfectionFire fire) {
        int x = (int) fire.getX();
        int y = (int) fire.getY();
        int r = (int) ((fire.getSize() / 2.0) * fire.getPulseScale());

        if (fireSprite != null) {
            int maxDim = Math.max(16, (int) ((fire.getSize() + 10) * fire.getPulseScale()));
            drawProportionalSprite(g2, fireSprite, x, y, maxDim);
            return;
        }

        g2.setColor(new Color(255, 120, 20, 95));
        g2.fillOval(x - r - 4, y - r - 4, (r + 4) * 2, (r + 4) * 2);

        g2.setColor(new Color(255, 165, 30));
        g2.fillOval(x - r, y - r, r * 2, r * 2);

        g2.setColor(new Color(255, 240, 90));
        g2.fillOval(x - r / 2, y - r / 2, r, r);
    }

    private void drawProjectile(Graphics2D g2, Projectile p) {
        int x = (int) p.getX();
        int y = (int) p.getY();

        if (p.getTarget() != null) {
            g2.setColor(new Color(100, 240, 255, 95));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine((int) p.getStartX(), (int) p.getStartY(), x, y);
        }

        g2.setColor(new Color(120, 245, 255));
        g2.fillOval(x - 7, y - 7, 14, 14);
        g2.setColor(Color.WHITE);
        g2.fillOval(x - 3, y - 3, 6, 6);
    }

    private void drawEnemyProjectile(Graphics2D g2, EnemyProjectile ep) {
        int x = (int) ep.getX();
        int y = (int) ep.getY();
        int r = ep.getSize() / 2;

        Color outerColor;
        Color innerColor;
        if (ep.getSourceType() == VirusType.SPEEDER) {
            outerColor = new Color(255, 130, 30, 170);
            innerColor = new Color(255, 225, 110);
        } else if (ep.getSourceType() == VirusType.MUTANT) {
            outerColor = new Color(180, 15, 95, 190);
            innerColor = new Color(255, 70, 140);
        } else {
            outerColor = new Color(255, 40, 90, 145);
            innerColor = new Color(255, 120, 150);
        }

        g2.setColor(outerColor);
        g2.fillOval(x - r - 2, y - r - 2, (r + 2) * 2, (r + 2) * 2);
        g2.setColor(innerColor);
        g2.fillOval(x - r / 2, y - r / 2, r, r);
    }

    private void drawParticle(Graphics2D g2, Particle pt) {
        Graphics2D pg = (Graphics2D) g2.create();
        pg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, pt.getAlpha()));
        pg.setColor(pt.getColor());
        int s = pt.getSize();
        pg.fillOval((int) pt.getX() - s / 2, (int) pt.getY() - s / 2, s, s);
        pg.dispose();
    }

    private void drawFloatingText(Graphics2D g2, FloatingText ft) {
        Graphics2D fg = (Graphics2D) g2.create();
        fg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, ft.getAlpha()));
        fg.setFont(new Font("SansSerif", Font.BOLD, 13));
        fg.setColor(ft.getColor());
        fg.drawString(ft.getText(), (int) ft.getX(), (int) ft.getY());
        fg.dispose();
    }

    private void drawHud(Graphics2D g2, GameState state) {
        g2.setColor(new Color(18, 16, 38, 210));
        g2.fillRoundRect(14, 12, 255, 118, 12, 12);
        g2.setColor(new Color(100, 220, 255, 180));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(14, 12, 255, 118, 12, 12);

        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(new Color(140, 245, 255));
        String comboInfo = state.getComboCount() >= 3 ? "  [COMBO x" + Math.min(4, 1 + state.getComboCount() / 3) + "]" : "";
        g2.drawString("achievement: " + state.getSessionAchievement() + comboInfo, 26, 34);

        g2.setColor(new Color(255, 135, 155));
        g2.drawString("destroyer: " + state.getSessionDestroyer() + "  (Pasukan: " + state.getWarriors().size() + ")", 26, 54);

        g2.setColor(new Color(255, 200, 100));
        g2.drawString("fire: " + state.getSessionFire() + "  (Aktif: " + state.getFires().size() + "/18)", 26, 74);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        String waveLabel = state.getWave() == 5 ? "Wave 5/5 (FINAL)" : "Wave " + state.getWave() + "/5";
        g2.drawString("Body Health (" + (int) state.getBodyHealth() + "%)  |  " + waveLabel, 26, 94);

        g2.setColor(new Color(60, 50, 80));
        g2.fillRoundRect(26, 100, 228, 11, 6, 6);
        int hpWidth = (int) (228 * (state.getBodyHealth() / 100.0));
        g2.setColor(state.getBodyHealth() > 40 ? new Color(80, 235, 160) : new Color(255, 80, 95));
        g2.fillRoundRect(26, 100, hpWidth, 11, 6, 6);

        g2.setColor(new Color(18, 16, 38, 185));
        g2.fillRoundRect(getWidth() - 220, 12, 204, 30, 10, 10);
        g2.setColor(new Color(210, 220, 245));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.drawString("[SPACE] Selesai & Ke Menu", getWidth() - 205, 31);
    }
}
