
package com.example.seranggapedia;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;

public class HomeActivity extends Activity {

    private Button btnJelajahi;

    private TextView navBeranda;
    private TextView navKatalog;
    private TextView navTentang;

    private TextView btnKategoriKupu;
    private TextView btnKategoriKumbang;
    private TextView btnKategoriLebah;
    private TextView btnKategoriSemut;
    private TextView btnKategoriCapung;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_home);

        btnJelajahi = findViewById(R.id.btnJelajahi);

        navBeranda = findViewById(R.id.navBeranda);
        navKatalog = findViewById(R.id.navKatalog);
        navTentang = findViewById(R.id.navTentang);

        btnKategoriKupu = findViewById(R.id.btnKategoriKupu);
        btnKategoriKumbang = findViewById(R.id.btnKategoriKumbang);
        btnKategoriLebah = findViewById(R.id.btnKategoriLebah);
        btnKategoriSemut = findViewById(R.id.btnKategoriSemut);
        btnKategoriCapung = findViewById(R.id.btnKategoriCapung);

        // Tombol Jelajahi
        btnJelajahi.setOnClickListener(v ->
                bukaKatalog(null));

        // Navigasi Beranda
        navBeranda.setOnClickListener(v -> {
            // Sudah berada di halaman Beranda
        });

        // Navigasi Katalog
        navKatalog.setOnClickListener(v ->
                bukaKatalog(null));

        // Navigasi Tentang
        navTentang.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    TentangActivity.class
            );

            startActivity(intent);
        });

        // Kategori Serangga
        btnKategoriKupu.setOnClickListener(v ->
                bukaKatalog("K001"));

        btnKategoriKumbang.setOnClickListener(v ->
                bukaKatalog("K002"));

        btnKategoriLebah.setOnClickListener(v ->
                bukaKatalog("K003"));

        btnKategoriSemut.setOnClickListener(v ->
                bukaKatalog("K004"));

        btnKategoriCapung.setOnClickListener(v ->
                bukaKatalog("K005"));
    }

    private void bukaKatalog(String kategori) {

        Intent intent = new Intent(
                HomeActivity.this,
                MainActivity.class
        );

        if (kategori != null) {
            intent.putExtra("kategori_dipilih", kategori);
        }

        startActivity(intent);
    }
}
