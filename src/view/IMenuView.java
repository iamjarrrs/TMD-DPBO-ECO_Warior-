package view;

import java.util.List;
import model.Achievement;

/**
 * Kontrak View untuk tampilan Menu Awal (MVP).
 */
public interface IMenuView {
    void displayAchievements(List<Achievement> achievements, boolean offlineMode);
    String getUsernameInput();
    void showError(String message);
    void navigateToGame(Achievement player);
}
