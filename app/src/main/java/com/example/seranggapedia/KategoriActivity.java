
package com.example.seranggapedia;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class KategoriActivity extends Activity {

    private LinearLayout daftarKategori;
    private DatabaseReference kategoriDatabase;

    private final int HIJAU = Color.rgb(40, 92, 54);
    private final int KREM = Color.rgb(245, 248, 241);
    private final int HIJAU_MUDA = Color.rgb(232, 241, 211);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kategori);

        daftarKategori = findViewById(R.id.daftarKategori);

        kategoriDatabase = FirebaseDatabase.getInstance()
                .getReference("kategori");

        kategoriDatabase.keepSynced(true);

        findViewById(R.id.navBeranda).setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        findViewById(R.id.navKatalog).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        findViewById(R.id.navKelola).setOnClickListener(v -> {
            startActivity(new Intent(this, KelolaActivity.class));
            finish();
        });

        ambilKategori();
    }

    private void ambilKategori() {

        kategoriDatabase.get().addOnSuccessListener(snapshot -> {

            daftarKategori.removeAllViews();

            ArrayList<DataSnapshot> dataKategori = new ArrayList<>();

            for (DataSnapshot item : snapshot.getChildren()) {
                dataKategori.add(item);
            }

            if (dataKategori.isEmpty()) {
                tampilkanPesan("Belum ada kategori tersedia.");
                return;
            }

            LinearLayout baris = null;

            for (int i = 0; i < dataKategori.size(); i++) {

                if (i % 2 == 0) {
                    baris = new LinearLayout(this);
                    baris.setOrientation(LinearLayout.HORIZONTAL);

                    LinearLayout.LayoutParams rowParams =
                            new LinearLayout.LayoutParams(-1, -2);

                    rowParams.bottomMargin = dp(14);

                    daftarKategori.addView(baris, rowParams);
                }

                DataSnapshot data = dataKategori.get(i);

                String id = data.getKey();
                String nama = data.child("nama").getValue(String.class);

                if (nama == null) nama = "Kategori";

                LinearLayout kartu = buatKartu(nama, id);

                LinearLayout.LayoutParams cardParams =
                        new LinearLayout.LayoutParams(0, dp(145), 1);

                cardParams.setMargins(
                        dp(4), dp(3), dp(4), dp(3));

                baris.addView(kartu, cardParams);
            }

            if (dataKategori.size() % 2 != 0) {
                View ruang = new View(this);
                baris.addView(ruang,
                        new LinearLayout.LayoutParams(0, dp(145), 1));
            }

        }).addOnFailureListener(e ->
                Toast.makeText(this,
                        "Gagal mengambil kategori.",
                        Toast.LENGTH_SHORT).show()
        );
    }

    private LinearLayout buatKartu(String nama, String id) {

        LinearLayout kartu = new LinearLayout(this);
        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setGravity(Gravity.CENTER);
        kartu.setPadding(dp(8), dp(8), dp(8), dp(8));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(15));
        background.setStroke(dp(1), Color.rgb(230, 235, 225));

        kartu.setBackground(background);
        kartu.setElevation(dp(2));

        TextView gambar = new TextView(this);
        gambar.setText(ambilEmoji(nama));
        gambar.setTextSize(31);
        gambar.setGravity(Gravity.CENTER);

        GradientDrawable bgGambar = new GradientDrawable();
        bgGambar.setColor(HIJAU_MUDA);
        bgGambar.setCornerRadius(dp(12));

        gambar.setBackground(bgGambar);

        LinearLayout.LayoutParams gambarParams =
                new LinearLayout.LayoutParams(-1, dp(78));

        kartu.addView(gambar, gambarParams);

        TextView teksNama = new TextView(this);
        teksNama.setText(nama);
        teksNama.setTextColor(HIJAU);
        teksNama.setTextSize(13);
        teksNama.setTypeface(null, Typeface.BOLD);
        teksNama.setGravity(Gravity.CENTER);
        teksNama.setPadding(0, dp(8), 0, 0);

        kartu.addView(teksNama);

        kartu.setOnClickListener(v -> {

            Intent intent = new Intent(this, MainActivity.class);

            intent.putExtra("kategori_dipilih", id);

            startActivity(intent);
            finish();

        });

        return kartu;
    }

    private String ambilEmoji(String nama) {

        String n = nama.toLowerCase();

        if (n.contains("kupu")) return "🦋";
        if (n.contains("kumbang")) return "🐞";
        if (n.contains("lebah")) return "🐝";
        if (n.contains("semut")) return "🐜";
        if (n.contains("capung")) return "🪰";
        if (n.contains("belalang")) return "🦗";
        if (n.contains("nyamuk")) return "🦟";
        if (n.contains("kecoa")) return "🪳";

        return "🐛";
    }

    private void tampilkanPesan(String pesan) {
        TextView teks = new TextView(this);
        teks.setText(pesan);
        teks.setTextColor(Color.GRAY);
        teks.setGravity(Gravity.CENTER);
        teks.setPadding(dp(20), dp(30), dp(20), dp(30));
        daftarKategori.addView(teks);
    }

    private int dp(int nilai) {
        return (int) (nilai *
                getResources().getDisplayMetrics().density);
    }
}
