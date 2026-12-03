package view;

import model.GameState;

/**
 * Kontrak View untuk tampilan Arena Permainan (MVP).
 */
public interface IGameView {
    void renderGame(GameState state);
    void showGameEndDialog(boolean victory, int sessionAchievement, int sessionDestroyer, int sessionFire, String reason);
    void navigateToMenu();
}
