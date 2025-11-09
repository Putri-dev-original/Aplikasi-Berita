package id.putri.newsapps.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import id.putri.newsapps.R;

public class SplashActivity extends AppCompatActivity {

    // Atur durasi splash screen (misal: 3 detik)
    private static final long SPLASH_DELAY = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogoAnimasi = findViewById(R.id.imgLogoAnimasi);

        // Gunakan Glide untuk memuat GIF
        Glide.with(this)
                .load(R.drawable.logo_animasi) // Ambil GIF dari drawable
                .into(imgLogoAnimasi);

        // Handler untuk menunda dan pindah ke MainActivity
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Buat Intent untuk pindah ke MainActivity
                Intent mainIntent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(mainIntent);

                // Tutup SplashActivity agar tidak bisa kembali
                finish();
            }
        }, SPLASH_DELAY);
    }
}