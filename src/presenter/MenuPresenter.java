package presenter;

import java.util.List;
import model.Achievement;
import model.AchievementDAO;
import util.AudioManager;
import view.IMenuView;

/**
 * Presenter untuk Menu Awal (MVP).
 * Mengatur validasi username, pembacaan/penyimpanan tachievement, dan kontrol BGM.
 */
public class MenuPresenter {
    private final IMenuView view;
    private final AchievementDAO dao;
    private final AudioManager audio;

    public MenuPresenter(IMenuView view, AchievementDAO dao, AudioManager audio) {
        this.view = view;
        this.dao = dao;
        this.audio = audio;
    }

    public void loadMenu() {
        List<Achievement> list = dao.getAllAchievements();
        view.displayAchievements(list, dao.isOfflineFallback());
        audio.playMenuBgm();
    }

    public void onPlayClicked() {
        String username = view.getUsernameInput().trim();
        if (username.isEmpty()) {
            view.showError("Username tidak boleh kosong!");
            return;
        }

        // Username disimpan ke tachievement hanya saat tombol Play diklik dan belum terdaftar
        Achievement player = dao.findByUsername(username);
        if (player == null) {
            player = new Achievement(username, 0, 0, 0);
            dao.insert(player);
        }

        audio.stopBgm();
        view.navigateToGame(player);
    }

    public void onVolumeChanged(int sliderValue) {
        audio.setVolume(sliderValue / 100.0f);
    }
}
