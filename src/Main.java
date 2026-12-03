/*
 * Saya Afit Fajar Rianto sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */

import javax.swing.SwingUtilities;
import view.MainFrame;

/**
 * Kelas Main sebagai entry point aplikasi Eco Warrior: Bio-Defense.
 * Memanggil modul View (MainFrame) pada Event Dispatch Thread.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
