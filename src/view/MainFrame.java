package view;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import model.Achievement;
import model.AchievementDAO;
import presenter.GamePresenter;
import presenter.MenuPresenter;
import util.AudioManager;

/**
 * Jendela utama aplikasi (View container) menggunakan CardLayout
 * untuk berpindah antara Menu Awal dan Arena Permainan.
 */
public class MainFrame extends JFrame {
    private static final String MENU_CARD = "MENU";
    private static final String GAME_CARD = "GAME";

    private final CardLayout cardLayout;
    private final JPanel container;

    private final MenuPanel menuPanel;
    private final GamePanel gamePanel;
    private final MenuPresenter menuPresenter;
    private final GamePresenter gamePresenter;

    public MainFrame() {
        setTitle("Eco Warrior: Bio-Defense (TMD DPBO)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        AchievementDAO dao = new AchievementDAO();
        AudioManager audio = new AudioManager();

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);

        menuPresenter = new MenuPresenter(menuPanel, dao, audio);
        gamePresenter = new GamePresenter(gamePanel, dao, audio);

        menuPanel.setPresenter(menuPresenter);
        gamePanel.setPresenter(gamePresenter);

        container.add(menuPanel, MENU_CARD);
        container.add(gamePanel, GAME_CARD);
        add(container);

        pack();
        setLocationRelativeTo(null);

        showMenu();
    }

    public void showMenu() {
        cardLayout.show(container, MENU_CARD);
        menuPresenter.loadMenu();
    }

    public void showGame(Achievement player) {
        cardLayout.show(container, GAME_CARD);
        gamePanel.requestFocusInWindow();
        gamePresenter.startGame(player);
    }
}
