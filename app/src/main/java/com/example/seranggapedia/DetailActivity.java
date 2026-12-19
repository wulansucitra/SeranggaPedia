
package com.example.seranggapedia;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;

import java.io.File;

public class DetailActivity extends Activity {

    ImageView imgSerangga;
    TextView txtNama, txtIlmiah;
    TextView txtKarakteristik, txtHabitat;
    TextView txtMakanan, txtPeran;
    Button btnKembali;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        imgSerangga = findViewById(R.id.imgSerangga);
        txtNama = findViewById(R.id.txtNama);
        txtIlmiah = findViewById(R.id.txtIlmiah);
        txtKarakteristik = findViewById(R.id.txtKarakteristik);
        txtHabitat = findViewById(R.id.txtHabitat);
        txtMakanan = findViewById(R.id.txtMakanan);
        txtPeran = findViewById(R.id.txtPeran);
        btnKembali = findViewById(R.id.btnKembali);

        // Menerima data dari MainActivity
        Intent intent = getIntent();

        String nama = intent.getStringExtra("nama");
        String ilmiah = intent.getStringExtra("ilmiah");
        String karakteristik = intent.getStringExtra("karakteristik");
        String habitat = intent.getStringExtra("habitat");
        String makanan = intent.getStringExtra("makanan");
        String peran = intent.getStringExtra("peran");
        String gambar = intent.getStringExtra("gambar");

        txtNama.setText(nama);
        txtIlmiah.setText(ilmiah);
        txtKarakteristik.setText(karakteristik);
        txtHabitat.setText(habitat);
        txtMakanan.setText(makanan);
        txtPeran.setText(peran);

        tampilkanGambar(gambar);

        btnKembali.setOnClickListener(v -> finish());
    }

    private void tampilkanGambar(String namaGambar) {

        if (namaGambar == null || namaGambar.isEmpty()
                || namaGambar.equals("-")) {
            imgSerangga.setImageResource(
                    android.R.drawable.ic_menu_gallery);
            return;
        }

        // Jika gambar berasal dari galeri
        if (namaGambar.startsWith("foto_serangga_")) {

            File file = new File(getFilesDir(), namaGambar);

            if (file.exists()) {
                BitmapFactory.Options options =
                        new BitmapFactory.Options();

                options.inSampleSize = 2;

                imgSerangga.setImageBitmap(
                        BitmapFactory.decodeFile(
                                file.getAbsolutePath(), options));
            } else {
                imgSerangga.setImageResource(
                        android.R.drawable.ic_menu_gallery);
            }

        } else {

            // Jika gambar berasal dari drawable
            int idGambar = getResources().getIdentifier(
                    namaGambar,
                    "drawable",
                    getPackageName()
            );

            if (idGambar != 0) {
                imgSerangga.setImageResource(idGambar);
            } else {
                imgSerangga.setImageResource(
                        android.R.drawable.ic_menu_gallery);
            }
        }
    }
}
