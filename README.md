# Pasar Jaya Game

An Android-based time-management casual game simulation inspired by traditional Indonesian market transactions.

## 📝 Deskripsi Aplikasi
**Pasar Jaya Game** adalah sebuah simulasi manajemen warung makanan di mana pemain harus melayani pelanggan dengan cepat dan tepat. Game ini dirancang untuk melatih konsentrasi serta *reaction time* pemain berdasarkan permintaan yang sesuai, dalam jangka waktu yang ditentukan.

## 🚀 Fitur Utama
* **Gameplay Loop Dinamis:** Tantangan melayani pesanan makanan lokal (Nasi Goreng, Mie Ayam, Sate, Bakso) dalam batas waktu tertentu.
* **Sistem Reward & Penalty:** Keuntungan finansial (+Rp 15.000) untuk jawaban benar dan penalti kerugian (-Rp 5.000) untuk jawaban salah.
* **Audio Sekuensial Interaktif:** Trek suara (3-2-1-GO!) di awal game dan peringatan visual/audio (3-2-1-STOP!) saat waktu tersisa 3 detik untuk meningkatkan tekanan bermain (*gameplay pressure*).
* **Local Leaderboard Terintegrasi:** Papan skor lokal berbasis **SQLite** untuk mencatat peringkat 5 besar pemain terbaik lengkap dengan sistem validasi nama (3–12 karakter).
* **Menu Extra & Kontrol Durasi:** Pengaturan fleksibel untuk durasi game (10s, 30s, 60s) serta *Testing Mode* khusus (5s) untuk kebutuhan debugging tanpa memengaruhi data papan skor utama.
* **Fitur Anti-Cheat Sesi:** Dialog konfirmasi keluar (*back navigation confirmation*) saat gameplay berlangsung, memastikan permainan tetap adil tanpa bisa di-pause secara curang.

## 🛠️ Teknologi yang Digunakan
* **IDE & Bahasa Pemrograman:** Android Studio & Java
* **User Interface (UI):** XML Layouting (`RelativeLayout`, `LinearLayout`) & Google Material Design Components
* **Database Manajemen:** SQLite (`SQLiteOpenHelper`) untuk penyimpanan data skor lokal secara terstruktur
* **Audio Management:** `MediaPlayer` (BGM dengan efek *fade-in/fade-out*) & `SoundPool` (efek suara aksi interaktif berlatensi rendah)

## 👥 Tim Pengembang
Proyek ini dikembangkan oleh:
* **Rangga Ardi Firmansyah**
* **Muhammad Fazli Rabbani**

---
*Dikembangkan sebagai bagian dari proyek akademik Teknik Informatika - Universitas Pamulang.*
