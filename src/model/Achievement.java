package model;

/**
 * Kelas Model (POJO) yang merepresentasikan satu baris data pada tabel tachievement.
 * Menerapkan konsep Encapsulation dengan seluruh atribut bersifat private.
 */
public class Achievement {
    /** Nama unik pemain pada tabel tachievement */
    private String username;
    /** Akumulasi jumlah Destroyer (virus) yang berhasil dilumpuhkan */
    private int destroyer;
    /** Akumulasi jumlah titik infeksi (api) yang berhasil dipadamkan */
    private int fire;
    /** Total skor achievement yang menentukan bonus kekuatan di permainan berikutnya */
    private int achievement;

    /**
     * Konstruktor untuk menginisialisasi data pemain dari database atau pemain baru.
     */
    public Achievement(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getDestroyer() {
        return destroyer;
    }

    public void setDestroyer(int destroyer) {
        this.destroyer = destroyer;
    }

    public int getFire() {
        return fire;
    }

    public void setFire(int fire) {
        this.fire = fire;
    }

    public int getAchievement() {
        return achievement;
    }

    public void setAchievement(int achievement) {
        this.achievement = achievement;
    }

    /**
     * Menambahkan perolehan skor sesi permainan ke total statistik pemain.
     */
    public void addStats(int deltaDestroyer, int deltaFire, int deltaAchievement) {
        this.destroyer += deltaDestroyer;
        this.fire += deltaFire;
        this.achievement += deltaAchievement;
    }
}
