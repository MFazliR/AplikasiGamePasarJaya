package id.rangganfazli.pasarjayagame;

import android.app.AlertDialog;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Html;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvUang, tvGelembungTeks, tvTimer, tvStartCountdown;
    private LinearLayout layoutMenuAwal;
    private RelativeLayout layoutGameplay;
    private int totalUang = 0;
    private String makananDicari = "";
    private final String[] daftarMenu = {"Nasi Goreng", "Mie Ayam", "Sate", "Bakso"};

    // Timer & Counters
    private CountDownTimer gameTimer;
    private int gameDuration = 60000;
    private int cNasgor = 0, cMie = 0, cSate = 0, cBakso = 0, cSalah = 0;

    // Audio
    private MediaPlayer bgmPlayer, startSequencePlayer, endSequencePlayer;
    private SoundPool soundPool;
    private int sCorrect, sWrong;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        dbHelper = new DatabaseHelper(this);
        initViews();
        initAudio();

        findViewById(R.id.btnStart).setOnClickListener(v -> preGameCountdown());
        findViewById(R.id.btnLeaderboard).setOnClickListener(v -> showLeaderboard());
        findViewById(R.id.btnExtra).setOnClickListener(v -> showExtraMenu());

        findViewById(R.id.btnNasiGoreng).setOnClickListener(v -> cekJawaban("Nasi Goreng"));
        findViewById(R.id.btnMieAyam).setOnClickListener(v -> cekJawaban("Mie Ayam"));
        findViewById(R.id.btnSate).setOnClickListener(v -> cekJawaban("Sate"));
        findViewById(R.id.btnBakso).setOnClickListener(v -> cekJawaban("Bakso"));
    }

    private void initViews() {
        layoutMenuAwal = findViewById(R.id.layoutMenuAwal);
        layoutGameplay = findViewById(R.id.layoutGameplay);
        tvUang = findViewById(R.id.tvUang);
        tvTimer = findViewById(R.id.tvTimer);
        tvGelembungTeks = findViewById(R.id.tvGelembungTeks);
        tvStartCountdown = findViewById(R.id.tvStartCountdown);
    }

    private void initAudio() {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder().setMaxStreams(5).setAudioAttributes(attrs).build();

        sCorrect = soundPool.load(this, R.raw.sound_correct, 1);
        sWrong = soundPool.load(this, R.raw.sound_wrong, 1);
    }

    // Helper to lock/unlock gameplay [Requirement 3]
    private void setButtonsEnabled(boolean enabled) {
        findViewById(R.id.btnNasiGoreng).setEnabled(enabled);
        findViewById(R.id.btnMieAyam).setEnabled(enabled);
        findViewById(R.id.btnSate).setEnabled(enabled);
        findViewById(R.id.btnBakso).setEnabled(enabled);
    }

    private void preGameCountdown() {
        layoutMenuAwal.setVisibility(View.GONE);
        layoutGameplay.setVisibility(View.VISIBLE);
        tvStartCountdown.setVisibility(View.VISIBLE);
        tvGelembungTeks.setVisibility(View.INVISIBLE);
        setButtonsEnabled(false); // Locked during countdown

        startSequencePlayer = MediaPlayer.create(this, R.raw.audio_start_sequence);
        startSequencePlayer.start();

        new CountDownTimer(4000, 1000) {
            public void onTick(long millisUntilFinished) {
                int sec = (int) millisUntilFinished / 1000;
                if (sec > 0) {
                    tvStartCountdown.setText(String.valueOf(sec));
                } else {
                    tvStartCountdown.setText("GO!");
                }
            }
            public void onFinish() {
                tvStartCountdown.setVisibility(View.GONE);
                tvGelembungTeks.setVisibility(View.VISIBLE);
                setButtonsEnabled(true); // Unlock for gameplay
                if (startSequencePlayer != null) {
                    startSequencePlayer.release();
                    startSequencePlayer = null;
                }
                startGame();
            }
        }.start();
    }

    private void startGame() {
        totalUang = 0;
        cNasgor = 0; cMie = 0; cSate = 0; cBakso = 0; cSalah = 0;
        tvUang.setText("Uang: Rp " + formatRupiah(totalUang));

        startBGMWithFade();
        buatPesananBaru();

        gameTimer = new CountDownTimer(gameDuration, 1000) {
            @Override
            public void onTick(long millis) {
                int sec = (int) millis / 1000;
                tvTimer.setText("Waktu: " + sec + "s");

                if (sec == 3) {
                    tvTimer.setTextColor(Color.RED);
                    endSequencePlayer = MediaPlayer.create(MainActivity.this, R.raw.audio_end_sequence);
                    endSequencePlayer.start();
                }
            }
            @Override
            public void onFinish() {
                setButtonsEnabled(false); // STOP! Locked immediately [Requirement 3]
                tvTimer.setText("STOP!");
                stopBGMWithFade();
                new Handler().postDelayed(() -> {
                    if (endSequencePlayer != null) {
                        endSequencePlayer.release();
                        endSequencePlayer = null;
                    }
                    showSummary();
                }, 1500);
            }
        }.start();
    }

    private void cekJawaban(String pil) {
        if (pil.equals(makananDicari)) {
            totalUang += 15000;
            soundPool.play(sCorrect, 1, 1, 0, 0, 1);
            if (pil.equals("Nasi Goreng")) cNasgor++;
            else if (pil.equals("Mie Ayam")) cMie++;
            else if (pil.equals("Sate")) cSate++;
            else if (pil.equals("Bakso")) cBakso++;
        } else {
            totalUang -= 5000;
            cSalah++;
            soundPool.play(sWrong, 1, 1, 0, 0, 1);
        }
        tvUang.setText("Uang: Rp " + formatRupiah(totalUang));
        buatPesananBaru();
    }

    private void showSummary() {
        String html = "<font color='#2E7D32'>Nasi Goreng " + cNasgor + "x : Rp " + formatRupiah(cNasgor*15000) + "</font><br>" +
                "<font color='#2E7D32'>Mie Ayam " + cMie + "x : Rp " + formatRupiah(cMie*15000) + "</font><br>" +
                "<font color='#2E7D32'>Sate " + cSate + "x : Rp " + formatRupiah(cSate*15000) + "</font><br>" +
                "<font color='#2E7D32'>Bakso " + cBakso + "x : Rp " + formatRupiah(cBakso*15000) + "</font><br>" +
                "<font color='#C62828'>Salah Pesan " + cSalah + "x : -Rp " + formatRupiah(cSalah*5000) + "</font><br>" +
                "=============================<br>" +
                "<b>Total Keuntungan : Rp " + formatRupiah(totalUang) + "</b>";

        new AlertDialog.Builder(this)
                .setTitle("Ringkasan Penjualan")
                .setMessage(Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY))
                .setCancelable(false)
                .setPositiveButton("Lanjut", (d, w) -> {
                    // Skip name input if it was a 5-second test run
                    if (gameDuration == 5000) {
                        Toast.makeText(this, "Mode Testing Selesai (Skor tidak dicatat)", Toast.LENGTH_SHORT).show();
                        layoutGameplay.setVisibility(View.GONE);
                        layoutMenuAwal.setVisibility(View.VISIBLE);
                        tvTimer.setTextColor(Color.WHITE);
                    } else {
                        inputNamePopup();
                    }
                })
                .show();
    }

    private void inputNamePopup() {
        final EditText in = new EditText(this);
        in.setHint("Nama (3-12 Karakter)"); // Changed to 3 [Requirement 2]
        in.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(12)});

        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle("Simpan Skor")
                .setView(in).setCancelable(false)
                .setPositiveButton("Simpan", null).create();
        d.show();

        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = in.getText().toString().trim();
            if (n.length() >= 3 && n.length() <= 12) { // Logic changed to 3 [Requirement 2]
                dbHelper.addScore(n, totalUang);
                Toast.makeText(MainActivity.this, "Skor berhasil tercatat pada Leaderboard", Toast.LENGTH_SHORT).show(); // [Requirement 1]
                layoutGameplay.setVisibility(View.GONE);
                layoutMenuAwal.setVisibility(View.VISIBLE);
                tvTimer.setTextColor(Color.WHITE);
                d.dismiss();
            } else {
                in.setError("Minimal 3 Karakter!");
            }
        });
    }

    // Back Button Logic [Note Requirement]
    @Override
    public void onBackPressed() {
        if (layoutGameplay.getVisibility() == View.VISIBLE) {
            new AlertDialog.Builder(this)
                    .setTitle("Keluar?")
                    .setMessage("Apakah ingin mengakhiri sesi dan kembali ke halaman menu awal?")
                    .setCancelable(true)
                    .setPositiveButton("Iya", (dialog, which) -> {
                        if (gameTimer != null) gameTimer.cancel();
                        stopBGMWithFade();
                        layoutGameplay.setVisibility(View.GONE);
                        layoutMenuAwal.setVisibility(View.VISIBLE);
                        tvTimer.setTextColor(Color.WHITE);
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }

    private void showExtraMenu() {
        String[] extraOptions = {"Pengaturan Waktu", "Tentang Aplikasi"};
        new AlertDialog.Builder(this)
                .setTitle("Menu Extra")
                .setItems(extraOptions, (dialog, which) -> {
                    if (which == 0) showSettings();
                    else showTentangPopup();
                })
                .show();
    }

    private void showSettings() {
        String[] opt = {"10 Detik", "30 Detik", "60 Detik (Default)", "Testing (5 Detik)"};
        new AlertDialog.Builder(this).setTitle("Pilih Durasi Game")
                .setItems(opt, (d, which) -> {
                    int selectedDuration;

                    // Determine what the user clicked
                    if (which == 0) selectedDuration = 10000;
                    else if (which == 1) selectedDuration = 30000;
                    else if (which == 2) selectedDuration = 60000;
                    else selectedDuration = 5000;

                    // Check if it matches the current duration
                    if (gameDuration == selectedDuration) {
                        Toast.makeText(this, "Waktu yang dipilih sedang digunakan.", Toast.LENGTH_SHORT).show();
                    } else {
                        gameDuration = selectedDuration;
                        Toast.makeText(this, "Waktu diatur ke " + (gameDuration / 1000) + "s", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void showTentangPopup() {
        String deskripsi = "<b>Pasar Jaya Game</b><br><br>" +
                "Sebuah simulasi manajemen warung makanan di mana pemain harus " +
                "melayani pelanggan dengan cepat dan tepat.<br><br>" +
                "Dikembangkan oleh:<br>" +
                "- Rangga Ardi Firmansyah<br>" +
                "- Muhammad Fazli Rabbani";

        new AlertDialog.Builder(this)
                .setTitle("Tentang Aplikasi")
                .setMessage(Html.fromHtml(deskripsi, Html.FROM_HTML_MODE_LEGACY))
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void startBGMWithFade() {
        bgmPlayer = MediaPlayer.create(this, R.raw.bgm_game);
        bgmPlayer.setLooping(true);
        bgmPlayer.setVolume(0,0);
        bgmPlayer.start();
        new Handler().postDelayed(new Runnable() {
            float vol = 0;
            @Override
            public void run() {
                if (bgmPlayer != null && vol < 0.8f) {
                    vol += 0.1f;
                    bgmPlayer.setVolume(vol, vol);
                    new Handler().postDelayed(this, 200);
                }
            }
        }, 200);
    }

    private void stopBGMWithFade() {
        new Handler().postDelayed(new Runnable() {
            float vol = 0.8f;
            @Override
            public void run() {
                if (bgmPlayer != null && vol > 0) {
                    vol -= 0.1f;
                    bgmPlayer.setVolume(vol, vol);
                    new Handler().postDelayed(this, 100);
                } else if (bgmPlayer != null) {
                    bgmPlayer.stop();
                    bgmPlayer.release();
                    bgmPlayer = null;
                }
            }
        }, 100);
    }

    private String formatRupiah(int a) {
        return NumberFormat.getNumberInstance(Locale.GERMANY).format(a);
    }

    private void buatPesananBaru() {
        makananDicari = daftarMenu[new Random().nextInt(daftarMenu.length)];
        tvGelembungTeks.setText("Saya mau beli " + makananDicari + "!");
    }

    private void showLeaderboard() {
        List<String> scores = dbHelper.getTopScores();
        StringBuilder sb = new StringBuilder();
        if (scores.isEmpty()) sb.append("Belum ada data.");
        else {
            for (int i = 0; i < scores.size(); i++) sb.append(i + 1).append(". ").append(scores.get(i)).append("\n");
        }
        new AlertDialog.Builder(this).setTitle("Leaderboard")
                .setMessage(sb.toString()).setPositiveButton("Tutup", null)
                .setNeutralButton("Hapus", (d, w) -> konfirmasiHapusData()).show();
    }

    private void konfirmasiHapusData() {
        new AlertDialog.Builder(this).setTitle("Hapus Data?")
                .setPositiveButton("Ya", (d, w) -> {
                    dbHelper.clearLeaderboard();
                    Toast.makeText(this, "Dihapus!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Batal", null).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bgmPlayer != null) bgmPlayer.release();
        if (soundPool != null) soundPool.release();
        if (startSequencePlayer != null) startSequencePlayer.release();
        if (endSequencePlayer != null) endSequencePlayer.release();
    }
}