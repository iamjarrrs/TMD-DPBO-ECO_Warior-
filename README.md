# Eco Warrior: Bio-Defense (TMD DPBO)

Aplikasi game desktop 2D berbasis Java Swing dengan arsitektur **MVP (Model–View–Presenter)** dan animasi *game loop* menggunakan `Thread`/`Runnable`.

---

## Prasyarat

1. **Java Development Kit (JDK)** versi 17 atau lebih baru (`javac` dan `java`).
2. **MySQL / MariaDB** (opsional saat uji UI, namun wajib untuk penyimpanan tabel `tachievement`).
3. **MySQL Connector/J** (`.jar`) diletakkan di dalam folder `lib/` (misal: `lib/mysql-connector-j-8.4.0.jar`).

---

## Persiapan Database

Jalankan script SQL pada `sql/tachievement.sql` di MySQL/MariaDB lokal Anda:

```sql
CREATE DATABASE IF NOT EXISTS db_ecowarrior;
USE db_ecowarrior;

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(100),
    destroyer INT DEFAULT 0,
    fire INT DEFAULT 0,
    achievement INT DEFAULT 0
);
```

*(Jika username/password MySQL lokal berbeda dari `root` dan password kosong `""`, sesuaikan di `src/model/DatabaseConnection.java`).*

---

## Cara Compile & Menjalankan

Buka terminal di direktori utama proyek (`/home/iamjarrr/Documents/TMD`), lalu jalankan perintah berikut:

### 1. Compile Program
Perintah ini berlaku untuk **Linux** maupun **Windows**:
```bash
javac -d out -sourcepath src src/Main.java
```

### 2. Menjalankan Program (dengan MySQL Driver di `lib/`)

* **Linux / macOS** (pemisah classpath menggunakan `:`):
  ```bash
  java -cp "out:lib/*" Main
  ```

* **Windows** (pemisah classpath menggunakan `;`):
  ```cmd
  java -cp "out;lib/*" Main
  ```

### 3. Menjalankan Tanpa Database (Mode Fallback Memori)
Jika belum memasang driver MySQL atau server database belum aktif, game tetap dapat dijalankan dengan penyimpanan sementara di memori:
```bash
java -cp out Main
```

---

## Kontrol Permainan

* **Menu Awal:** Masukkan `Username`, lalu klik **Play** untuk memulai (atau **Quit** untuk keluar). Gunakan slider **Volume** untuk mengatur suara.
* **Mouse (Klik Kiri):** Klik pada **Virus (Destroyer)** atau **Titik Infeksi (Fire)** agar **Eco Warrior terdekat** menembakkan antibodi ke target tersebut.
* **Keyboard (`Space`):** Menghentikan permainan, menyimpan perolehan skor ke `tachievement`, dan kembali ke Menu Awal.
