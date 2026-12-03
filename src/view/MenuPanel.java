package view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Achievement;
import presenter.MenuPresenter;

/**
 * Tampilan Menu Awal (View dalam pola MVP).
 * Menampilkan input Username, tabel seluruh data tachievement (scrollable),
 * tombol Play & Quit, serta pengatur volume suara (Bonus).
 */
public class MenuPanel extends JPanel implements IMenuView {
    private final MainFrame frame;
    private MenuPresenter presenter;

    private BufferedImage bgImage;
    private final JTextField txtUsername;
    private final DefaultTableModel tableModel;
    private final JTable tblAchievement;
    private final JLabel lblDbStatus;
    private final JSlider sldVolume;

    public MenuPanel(MainFrame frame) {
        this.frame = frame;
        setPreferredSize(new Dimension(960, 540));
        setBackground(new Color(18, 15, 36));
        setLayout(new BorderLayout(16, 14));
        setBorder(BorderFactory.createEmptyBorder(22, 54, 18, 54));

        loadBackground();

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("ECO WARRIOR : BIO-DEFENSE", SwingConstants.CENTER);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        lblTitle.setForeground(new Color(115, 240, 255));

        JLabel lblSub = new JLabel("Lindungi Tubuh dari Infeksi Virus! Klik Virus, Peluru Musuh, atau Titik Infeksi untuk Menembak", SwingConstants.CENTER);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(new Color(200, 210, 238));

        headerPanel.add(lblTitle);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(lblSub);

        // Input Username Card
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        inputPanel.setOpaque(false);
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblUser.setForeground(new Color(220, 235, 255));

        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtUsername.setBackground(new Color(30, 26, 58));
        txtUsername.setForeground(Color.WHITE);
        txtUsername.setCaretColor(new Color(115, 240, 255));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(95, 200, 245), 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));

        inputPanel.add(lblUser);
        inputPanel.add(txtUsername);
        headerPanel.add(Box.createVerticalStrut(12));
        headerPanel.add(inputPanel);

        add(headerPanel, BorderLayout.NORTH);

        // Tabel tachievement dengan ScrollPane bergaya gelap
        String[] columns = {"Username", "Achievement", "Destroyer", "Fire"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblAchievement = new JTable(tableModel);
        tblAchievement.setRowHeight(30);
        tblAchievement.setShowVerticalLines(false);
        tblAchievement.setIntercellSpacing(new Dimension(0, 1));
        tblAchievement.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tblAchievement.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tblAchievement.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tblAchievement.getTableHeader().setBackground(new Color(38, 32, 74));
        tblAchievement.getTableHeader().setForeground(new Color(135, 240, 255));
        tblAchievement.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(95, 190, 240, 140)));
        tblAchievement.setBackground(new Color(24, 20, 48));
        tblAchievement.setForeground(Color.WHITE);
        tblAchievement.setGridColor(new Color(52, 45, 92));
        tblAchievement.setSelectionBackground(new Color(45, 95, 145));
        tblAchievement.setSelectionForeground(Color.WHITE);

        // Klik baris tabel otomatis mengisi field Username agar praktis
        tblAchievement.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblAchievement.getSelectedRow();
                if (row >= 0) {
                    Object val = tableModel.getValueAt(row, 0);
                    if (val != null) {
                        txtUsername.setText(val.toString());
                    }
                }
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);

                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? new Color(24, 20, 48) : new Color(30, 26, 60));
                }

                if (column == 0 && row == 0) {
                    lbl.setForeground(new Color(255, 215, 100));
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                } else if (column == 1) {
                    lbl.setForeground(new Color(130, 245, 255));
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                } else {
                    lbl.setForeground(new Color(230, 235, 250));
                }
                return lbl;
            }
        };
        for (int i = 0; i < tblAchievement.getColumnCount(); i++) {
            tblAchievement.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(tblAchievement);
        scrollPane.getViewport().setBackground(new Color(24, 20, 48));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(85, 130, 195, 150), 1));
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        add(scrollPane, BorderLayout.CENTER);

        // Footer: Tombol Play, Quit, Volume Slider & Status
        JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
        footerPanel.setOpaque(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 4));
        buttonPanel.setOpaque(false);

        JButton btnPlay = createRoundedButton("Play", new Color(0, 175, 205), new Color(35, 210, 235));
        JButton btnQuit = createRoundedButton("Quit", new Color(185, 55, 80), new Color(220, 80, 105));

        btnPlay.addActionListener(e -> {
            if (presenter != null) {
                presenter.onPlayClicked();
            }
        });
        btnQuit.addActionListener(e -> System.exit(0));

        buttonPanel.add(btnPlay);
        buttonPanel.add(btnQuit);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JPanel volumePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        volumePanel.setOpaque(false);
        JLabel lblVol = new JLabel("Volume:");
        lblVol.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblVol.setForeground(new Color(200, 210, 240));
        sldVolume = new JSlider(0, 100, 70);
        sldVolume.setOpaque(false);
        sldVolume.setFocusable(false);
        sldVolume.setPreferredSize(new Dimension(130, 24));
        sldVolume.addChangeListener(e -> {
            if (presenter != null) {
                presenter.onVolumeChanged(sldVolume.getValue());
            }
        });
        volumePanel.add(lblVol);
        volumePanel.add(sldVolume);

        lblDbStatus = new JLabel("DB: Checking...", SwingConstants.RIGHT);
        lblDbStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDbStatus.setForeground(new Color(160, 165, 200));

        bottomBar.add(volumePanel, BorderLayout.WEST);
        bottomBar.add(lblDbStatus, BorderLayout.EAST);

        footerPanel.add(buttonPanel, BorderLayout.NORTH);
        footerPanel.add(bottomBar, BorderLayout.SOUTH);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void loadBackground() {
        File file = new File("assets/bg_arena.jpg");
        if (file.exists()) {
            try {
                bgImage = ImageIO.read(file);
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (bgImage != null) {
            g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
            g2.setColor(new Color(14, 11, 30, 190));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
    }

    private JButton createRoundedButton(String text, Color normalBg, Color hoverBg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : normalBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(255, 255, 255, hovered ? 140 : 60));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void setPresenter(MenuPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void displayAchievements(List<Achievement> achievements, boolean offlineMode) {
        tableModel.setRowCount(0);
        for (Achievement a : achievements) {
            tableModel.addRow(new Object[]{
                    a.getUsername(),
                    a.getAchievement(),
                    a.getDestroyer(),
                    a.getFire()
            });
        }
        if (offlineMode) {
            lblDbStatus.setText("DB: Mode Offline (Memori Sementara - MySQL belum aktif)");
            lblDbStatus.setForeground(new Color(255, 195, 110));
        } else {
            lblDbStatus.setText("DB: MySQL Terhubung (tachievement)");
            lblDbStatus.setForeground(new Color(120, 240, 175));
        }
    }

    @Override
    public String getUsernameInput() {
        return txtUsername.getText();
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void navigateToGame(Achievement player) {
        frame.showGame(player);
    }

    private static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(85, 125, 185);
            this.trackColor = new Color(24, 20, 48);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
