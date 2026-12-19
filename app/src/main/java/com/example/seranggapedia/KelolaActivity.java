
package com.example.seranggapedia;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class KelolaActivity extends Activity {

    private LinearLayout daftarKelola;
    private EditText edtCari;

    private DatabaseReference database;
    private DatabaseReference kategoriDatabase;

    private ArrayList<DataSnapshot> semuaData = new ArrayList<>();

    private LinkedHashMap<String, String> namaKategori =
            new LinkedHashMap<>();

    private final int HIJAU = Color.rgb(40, 92, 54);
    private final int KREM = Color.rgb(245, 248, 241);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola);

        daftarKelola = findViewById(R.id.daftarKelola);
        edtCari = findViewById(R.id.edtCariKelola);

        database = FirebaseDatabase.getInstance()
                .getReference("serangga");

        kategoriDatabase = FirebaseDatabase.getInstance()
                .getReference("kategori");

// Mengaktifkan penyimpanan cache offline
        database.keepSynced(true);
        kategoriDatabase.keepSynced(true);

        // NAVIGASI BERANDA
        findViewById(R.id.navBeranda).setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        // NAVIGASI KATALOG
        findViewById(R.id.navKatalog).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        // NAVIGASI KATEGORI
        findViewById(R.id.navKategori).setOnClickListener(v -> {
            startActivity(new Intent(this, KategoriActivity.class));
            finish();
        });

        // TOMBOL TAMBAH
        findViewById(R.id.btnTambahKelola).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("buka_form_tambah", true);
            startActivity(intent);
        });

        // PENCARIAN
        edtCari.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                tampilkanData(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ambilKategori();
    }

    // =====================================
    // AMBIL KATEGORI DARI FIREBASE
    // =====================================

    private void ambilKategori() {

        kategoriDatabase.get().addOnSuccessListener(snapshot -> {

            namaKategori.clear();

            for (DataSnapshot item : snapshot.getChildren()) {

                String id = item.getKey();
                String nama = item.child("nama").getValue(String.class);

                if (id != null && nama != null) {
                    namaKategori.put(id, nama);
                }
            }

            ambilData();

        }).addOnFailureListener(error -> {

            Toast.makeText(
                    this,
                    "Gagal mengambil kategori.",
                    Toast.LENGTH_SHORT
            ).show();

            ambilData();
        });
    }

    // =====================================
    // AMBIL DATA SERANGGA
    // =====================================

    private void ambilData() {

        database.get().addOnSuccessListener(snapshot -> {

            semuaData.clear();

            for (DataSnapshot item : snapshot.getChildren()) {
                semuaData.add(item);
            }

            tampilkanData(edtCari.getText().toString());

        }).addOnFailureListener(error -> {

            Toast.makeText(
                    this,
                    "Gagal mengambil data serangga.",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    // =====================================
    // TAMPILKAN DAFTAR SERANGGA
    // =====================================

    private void tampilkanData(String kataKunci) {

        daftarKelola.removeAllViews();

        boolean ditemukan = false;

        for (DataSnapshot data : semuaData) {

            String nama = ambilNilai(data, "nama");
            String idKategori = ambilNilai(data, "id_kategori");

            if (!nama.toLowerCase(Locale.ROOT)
                    .contains(kataKunci.toLowerCase(Locale.ROOT))) {
                continue;
            }

            ditemukan = true;

            String kategori = namaKategori.containsKey(idKategori)
                    ? namaKategori.get(idKategori)
                    : "Serangga";

            daftarKelola.addView(
                    buatKartu(data, nama, kategori)
            );
        }

        if (!ditemukan) {

            TextView pesan = new TextView(this);

            pesan.setText("Serangga tidak ditemukan.");
            pesan.setTextSize(14);
            pesan.setTextColor(Color.GRAY);
            pesan.setGravity(Gravity.CENTER);
            pesan.setPadding(10, 35, 10, 35);

            daftarKelola.addView(pesan);
        }
    }

    // =====================================
    // MEMBUAT KARTU SERANGGA
    // =====================================

    private LinearLayout buatKartu(
            DataSnapshot data,
            String nama,
            String kategori) {

        LinearLayout kartu = new LinearLayout(this);

        kartu.setOrientation(LinearLayout.VERTICAL);
        kartu.setPadding(dp(13), dp(12), dp(13), dp(12));

        GradientDrawable latar = new GradientDrawable();
        latar.setColor(Color.WHITE);
        latar.setCornerRadius(dp(13));
        latar.setStroke(dp(1), Color.rgb(230, 235, 225));

        kartu.setBackground(latar);

        LinearLayout.LayoutParams kartuParams =
                new LinearLayout.LayoutParams(-1, -2);

        kartuParams.bottomMargin = dp(12);

        kartu.setLayoutParams(kartuParams);

        TextView teksNama = new TextView(this);
        teksNama.setText(nama);
        teksNama.setTextSize(14);
        teksNama.setTextColor(Color.rgb(35, 58, 40));
        teksNama.setTypeface(null, Typeface.BOLD);

        TextView teksKategori = new TextView(this);
        teksKategori.setText("Kategori • " + kategori);
        teksKategori.setTextSize(11);
        teksKategori.setTextColor(Color.GRAY);

        LinearLayout barisTombol = new LinearLayout(this);
        barisTombol.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        barisTombol.setOrientation(LinearLayout.HORIZONTAL);

        TextView tombolEdit = new TextView(this);
        tombolEdit.setText("✎");
        tombolEdit.setTextSize(21);
        tombolEdit.setTextColor(HIJAU);
        tombolEdit.setGravity(Gravity.CENTER);
        tombolEdit.setPadding(dp(12), dp(3), dp(12), dp(3));

        TextView tombolHapus = new TextView(this);
        tombolHapus.setText("▣");
        tombolHapus.setTextSize(18);
        tombolHapus.setTextColor(Color.RED);
        tombolHapus.setGravity(Gravity.CENTER);
        tombolHapus.setPadding(dp(12), dp(3), dp(5), dp(3));

        barisTombol.addView(tombolEdit);
        barisTombol.addView(tombolHapus);

        kartu.addView(teksNama);
        kartu.addView(teksKategori);
        kartu.addView(barisTombol);

        // Ketuk area kartu untuk membuka halaman detail serangga.
        kartu.setOnClickListener(v -> tampilkanDetail(data));

        tombolEdit.setOnClickListener(v -> tampilkanEdit(data));

        tombolHapus.setOnClickListener(v -> konfirmasiHapus(data));

        return kartu;
    }

    // =====================================
    // DETAIL SERANGGA
    // =====================================

    private void tampilkanDetail(DataSnapshot data) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra("nama", ambilNilai(data, "nama"));
        intent.putExtra("ilmiah", ambilNilai(data, "nama_ilmiah"));
        intent.putExtra("karakteristik", ambilNilai(data, "karakteristik"));
        intent.putExtra("habitat", ambilNilai(data, "habitat"));
        intent.putExtra("makanan", ambilNilai(data, "makanan"));
        intent.putExtra("peran", ambilNilai(data, "peran"));
        intent.putExtra("gambar", ambilNilai(data, "gambar"));
        startActivity(intent);
    }

    // =====================================
    // EDIT DATA SERANGGA
    // =====================================

    private void tampilkanEdit(DataSnapshot data) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(10), dp(20), dp(5));

        EditText edtNama = buatInput("Nama serangga");
        EditText edtIlmiah = buatInput("Nama ilmiah");
        EditText edtHabitat = buatInput("Habitat");
        EditText edtMakanan = buatInput("Makanan");

        edtNama.setText(ambilNilai(data, "nama"));
        edtIlmiah.setText(ambilNilai(data, "nama_ilmiah"));
        edtHabitat.setText(ambilNilai(data, "habitat"));
        edtMakanan.setText(ambilNilai(data, "makanan"));

        layout.addView(edtNama);
        layout.addView(edtIlmiah);
        layout.addView(edtHabitat);
        layout.addView(edtMakanan);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Data Serangga")
                .setView(layout)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", null)
                .create();

        dialog.setOnShowListener(unused -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String nama = edtNama.getText().toString().trim();
                        String ilmiah = edtIlmiah.getText().toString().trim();
                        String habitat = edtHabitat.getText().toString().trim();
                        String makanan = edtMakanan.getText().toString().trim();

                        if (nama.isEmpty() ||
                                ilmiah.isEmpty() ||
                                habitat.isEmpty() ||
                                makanan.isEmpty()) {

                            Toast.makeText(
                                    this,
                                    "Semua data harus diisi.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        Map<String, Object> perubahan = new HashMap<>();

                        perubahan.put("nama", nama);
                        perubahan.put("nama_ilmiah", ilmiah);
                        perubahan.put("habitat", habitat);
                        perubahan.put("makanan", makanan);

                        database.child(data.getKey())
                                .updateChildren(perubahan)
                                .addOnSuccessListener(result -> {

                                    Toast.makeText(
                                            this,
                                            "Data berhasil diperbarui.",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    dialog.dismiss();
                                    ambilData();
                                })
                                .addOnFailureListener(error -> {

                                    Toast.makeText(
                                            this,
                                            "Gagal memperbarui data.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                    });
        });

        dialog.show();
    }

    // =====================================
    // KONFIRMASI HAPUS DATA
    // =====================================

    private void konfirmasiHapus(DataSnapshot data) {

        new AlertDialog.Builder(this)
                .setTitle("Hapus Data")
                .setMessage(
                        "Yakin ingin menghapus " +
                                ambilNilai(data, "nama") + "?"
                )
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus", (dialog, which) -> {

                    database.child(data.getKey())
                            .removeValue()
                            .addOnSuccessListener(result -> {

                                Toast.makeText(
                                        this,
                                        "Data berhasil dihapus.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                ambilData();
                            })
                            .addOnFailureListener(error -> {

                                Toast.makeText(
                                        this,
                                        "Gagal menghapus data.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            });
                })
                .show();
    }

    // =====================================
    // INPUT EDIT
    // =====================================

    private EditText buatInput(String hint) {

        EditText input = new EditText(this);

        input.setHint(hint);
        input.setSingleLine(true);
        input.setTextSize(13);

        return input;
    }

    // =====================================
    // AMBIL NILAI FIREBASE
    // =====================================

    private String ambilNilai(DataSnapshot data, String kolom) {

        String nilai = data.child(kolom).getValue(String.class);

        return nilai != null ? nilai : "-";
    }

    // =====================================
    // KONVERSI DP
    // =====================================

    private int dp(int nilai) {

        return (int) (
                nilai * getResources()
                        .getDisplayMetrics().density
        );
    }
}
