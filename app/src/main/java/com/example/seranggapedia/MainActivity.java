
package com.example.seranggapedia;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.ScrollView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.io.File;
import java.io.InputStream;
import java.io.FileOutputStream;

public class MainActivity extends Activity {

    private static final int REQUEST_PILIH_FOTO = 100;

    private DatabaseReference database;
    private DatabaseReference kategoriDatabase;

    private LinearLayout daftarSerangga;
    private LinearLayout daftarKategori;
    private EditText edtCari;

    private TextView navBeranda;
    private TextView navKatalog;
    private TextView navTentang;
    private TextView navKategori;
    private TextView navKelola;

    private String kategoriDipilih = "Semua";

    private ArrayList<DataSnapshot> semuaData = new ArrayList<>();

    private LinkedHashMap<String, String> daftarNamaKategori =
            new LinkedHashMap<>();

    private ImageView previewFotoForm;
    private String gambarTerpilih = "";
    private boolean bukaFormDariKelola = false;

    private static final int HIJAU = Color.rgb(40, 92, 54);
    private static final int HIJAU_TUA = Color.rgb(30, 91, 59);
    private static final int KREM = Color.rgb(245, 248, 241);
    private static final int HIJAU_MUDA = Color.rgb(232, 241, 211);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        daftarSerangga = findViewById(R.id.daftarSerangga);
        daftarKategori = findViewById(R.id.daftarKategori);
        edtCari = findViewById(R.id.edtCari);

        navBeranda = findViewById(R.id.navBeranda);
        navKatalog = findViewById(R.id.navKatalog);
        navTentang = findViewById(R.id.navTentang);
        navKategori = findViewById(R.id.navKategori);
        navKelola = findViewById(R.id.navKelola);

        // Membaca kategori yang dikirim dari Beranda
        String kategoriDariBeranda =
                getIntent().getStringExtra("kategori_dipilih");

        if (kategoriDariBeranda != null &&
                !kategoriDariBeranda.isEmpty()) {

            kategoriDipilih = kategoriDariBeranda;

        } else {

            kategoriDipilih = "Semua";
        }

        bukaFormDariKelola = getIntent().getBooleanExtra(
                "buka_form_tambah", false);

        database = FirebaseDatabase.getInstance()
                .getReference("serangga");

        kategoriDatabase = FirebaseDatabase.getInstance()
                .getReference("kategori");

// Mengaktifkan penyimpanan data serangga secara offline
        database.keepSynced(true);

// Mengaktifkan penyimpanan data kategori secara offline
        kategoriDatabase.keepSynced(true);

        // Navigasi Beranda
        navBeranda.setOnClickListener(v -> {

            startActivity(new Intent(
                    MainActivity.this,
                    HomeActivity.class
            ));

            finish();
        });

        // Navigasi Katalog: tampilkan semua kategori
        navKatalog.setOnClickListener(v -> {

            kategoriDipilih = "Semua";

            edtCari.setText("");

            tampilkanKategori();

            tampilkanData("");
        });

        // Navigasi Kategori
        navKategori.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, KategoriActivity.class));
        });

        // Navigasi Kelola Data
        navKelola.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, KelolaActivity.class));
        });

        // Navigasi Tentang
        navTentang.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    TentangActivity.class
            );

            startActivity(intent);
        });

        ambilData();
        ambilKategori();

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
    }

    // ==========================================
    // PILIH FOTO DARI GALERI
    // ==========================================

    private void bukaGaleri() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, REQUEST_PILIH_FOTO);
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_PILIH_FOTO &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getData() != null) {

            Uri uri = data.getData();

            try {

                String namaFile = "foto_serangga_" +
                        System.currentTimeMillis() + ".jpg";

                File fileTujuan = new File(
                        getFilesDir(), namaFile);

                try (
                        InputStream input =
                                getContentResolver().openInputStream(uri);

                        FileOutputStream output =
                                new FileOutputStream(fileTujuan)
                ) {

                    if (input == null) {
                        throw new Exception("Foto tidak dapat dibaca");
                    }

                    byte[] buffer = new byte[8192];
                    int jumlah;

                    while ((jumlah = input.read(buffer)) != -1) {
                        output.write(buffer, 0, jumlah);
                    }
                }

                gambarTerpilih = namaFile;

                tampilkanPreview(
                        previewFotoForm,
                        gambarTerpilih
                );

                Toast.makeText(
                        this,
                        "Foto berhasil dipilih.",
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Gagal menyimpan foto.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    // ==========================================
    // MENAMPILKAN FOTO
    // ==========================================

    private void tampilkanPreview(
            ImageView imageView, String namaGambar) {

        if (imageView == null ||
                namaGambar == null ||
                namaGambar.isEmpty() ||
                namaGambar.equals("-")) {

            if (imageView != null) {
                imageView.setImageResource(
                        android.R.drawable.ic_menu_gallery);
            }

            return;
        }

        if (namaGambar.startsWith("foto_serangga_")) {

            File file = new File(getFilesDir(), namaGambar);

            if (file.exists()) {

                BitmapFactory.Options options =
                        new BitmapFactory.Options();

                options.inJustDecodeBounds = true;

                BitmapFactory.decodeFile(
                        file.getAbsolutePath(), options);

                options.inJustDecodeBounds = false;
                options.inSampleSize = 2;

                imageView.setImageBitmap(
                        BitmapFactory.decodeFile(
                                file.getAbsolutePath(), options)
                );

            } else {

                imageView.setImageResource(
                        android.R.drawable.ic_menu_gallery);
            }

        } else {

            int idGambar = getResources().getIdentifier(
                    namaGambar,
                    "drawable",
                    getPackageName()
            );

            if (idGambar != 0) {

                imageView.setImageResource(idGambar);

            } else {

                imageView.setImageResource(
                        android.R.drawable.ic_menu_gallery);
            }
        }
    }

    // ==========================================
    // AMBIL DATA SERANGGA
    // ==========================================

    private void ambilData() {

        database.get().addOnSuccessListener(snapshot -> {

            semuaData.clear();

            for (DataSnapshot data : snapshot.getChildren()) {
                semuaData.add(data);
            }

            tampilkanData(edtCari.getText().toString());

        }).addOnFailureListener(error -> {

            daftarSerangga.removeAllViews();

            tambahPesan("Gagal mengambil data Firebase.");
        });
    }

    // ==========================================
    // AMBIL KATEGORI
    // ==========================================

    private void ambilKategori() {

        kategoriDatabase.get().addOnSuccessListener(snapshot -> {

            daftarNamaKategori.clear();

            for (DataSnapshot data : snapshot.getChildren()) {

                String id = data.getKey();

                String nama = data.child("nama")
                        .getValue(String.class);

                if (id != null && nama != null) {
                    daftarNamaKategori.put(id, nama);
                }
            }

            tampilkanKategori();

            // Jika halaman dibuka dari tombol Tambah di Kelola Data,
            // buka formulir setelah kategori Firebase selesai dimuat.
            if (bukaFormDariKelola) {
                bukaFormDariKelola = false;
                tampilkanForm(null);
            }

        }).addOnFailureListener(error -> {

            Toast.makeText(
                    this,
                    "Gagal mengambil kategori.",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    // ==========================================
    // TAMPILKAN KATEGORI
    // ==========================================

    private void tampilkanKategori() {

        daftarKategori.removeAllViews();

        buatTombolKategori("Semua", "Semua");

        for (String id : daftarNamaKategori.keySet()) {

            buatTombolKategori(
                    daftarNamaKategori.get(id),
                    id
            );
        }
    }

    private void buatTombolKategori(
            String nama, String id) {

        TextView tombol = new TextView(this);

        tombol.setText(nama);
        tombol.setTextSize(14);
        tombol.setGravity(Gravity.CENTER);

        tombol.setPadding(
                dp(18), dp(10), dp(18), dp(10));

        tombol.setTextColor(HIJAU);

        GradientDrawable bentuk = new GradientDrawable();

        if (kategoriDipilih.equals(id)) {

            bentuk.setColor(Color.rgb(220, 235, 216));

            tombol.setTypeface(null, Typeface.BOLD);

        } else {

            bentuk.setColor(Color.WHITE);
        }

        bentuk.setCornerRadius(dp(30));

        tombol.setBackground(bentuk);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-2, -2);

        params.rightMargin = dp(10);

        tombol.setLayoutParams(params);

        tombol.setOnClickListener(v -> {

            kategoriDipilih = id;

            tampilkanKategori();

            tampilkanData(edtCari.getText().toString());
        });

        daftarKategori.addView(tombol);
    }

    // ==========================================
    // TAMPILKAN DAFTAR SERANGGA
    // ==========================================

    private void tampilkanData(String kataKunci) {

        daftarSerangga.removeAllViews();

        TextView tombolTambah = new TextView(this);

        tombolTambah.setText("+ Tambah Serangga");
        tombolTambah.setTextSize(16);
        tombolTambah.setTextColor(Color.WHITE);

        tombolTambah.setTypeface(null, Typeface.BOLD);
        tombolTambah.setGravity(Gravity.CENTER);

        tombolTambah.setPadding(
                dp(15), dp(15), dp(15), dp(15));

        tombolTambah.setBackground(buatLatarTombol());

        LinearLayout.LayoutParams tombolParams =
                new LinearLayout.LayoutParams(-1, -2);

        tombolParams.bottomMargin = dp(20);

        daftarSerangga.addView(tombolTambah, tombolParams);

        tombolTambah.setOnClickListener(v ->
                tampilkanForm(null));

        boolean ditemukan = false;

        for (DataSnapshot data : semuaData) {

            String nama = ambilNilai(data, "nama");
            String ilmiah = ambilNilai(data, "nama_ilmiah");
            String habitat = ambilNilai(data, "habitat");
            String idKategori = ambilNilai(data, "id_kategori");

            if (!nama.toLowerCase(Locale.ROOT)
                    .contains(kataKunci.toLowerCase(Locale.ROOT))) {

                continue;
            }

            if (!kategoriDipilih.equals("Semua") &&
                    !kategoriDipilih.equals(idKategori)) {

                continue;
            }

            ditemukan = true;

            LinearLayout kartu = new LinearLayout(this);

            kartu.setOrientation(LinearLayout.VERTICAL);

            kartu.setPadding(
                    dp(15), dp(15), dp(15), dp(15));

            GradientDrawable bentuk = new GradientDrawable();

            bentuk.setColor(Color.WHITE);
            bentuk.setCornerRadius(dp(18));

            kartu.setBackground(bentuk);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-1, -2);

            params.bottomMargin = dp(15);

            kartu.setLayoutParams(params);

            ImageView gambar = new ImageView(this);

            gambar.setLayoutParams(
                    new LinearLayout.LayoutParams(-1, dp(170)));

            gambar.setScaleType(
                    ImageView.ScaleType.CENTER_CROP);

            tampilkanPreview(
                    gambar,
                    ambilNilai(data, "gambar")
            );

            kartu.addView(gambar);

            TextView teksNama = new TextView(this);

            teksNama.setText(nama);
            teksNama.setTextSize(18);
            teksNama.setTextColor(HIJAU);
            teksNama.setTypeface(null, Typeface.BOLD);

            TextView teksIlmiah = new TextView(this);

            teksIlmiah.setText(ilmiah);
            teksIlmiah.setTextSize(14);
            teksIlmiah.setTextColor(Color.GRAY);

            TextView teksHabitat = new TextView(this);

            teksHabitat.setText("Habitat: " + habitat);
            teksHabitat.setTextSize(14);
            teksHabitat.setTextColor(Color.DKGRAY);

            kartu.addView(teksNama);
            kartu.addView(teksIlmiah);
            kartu.addView(teksHabitat);

            kartu.setOnClickListener(v ->
                    tampilkanPilihan(data));

            daftarSerangga.addView(kartu);
        }

        if (!ditemukan) {
            tambahPesan("Serangga tidak ditemukan.");
        }
    }

    // ==========================================
    // PILIHAN DETAIL, EDIT, HAPUS
    // ==========================================

    private void tampilkanPilihan(DataSnapshot data) {

        String[] pilihan = {
                "Lihat Detail",
                "Edit Data",
                "Hapus Data"
        };

        new AlertDialog.Builder(this)
                .setTitle(ambilNilai(data, "nama"))
                .setItems(pilihan, (dialog, posisi) -> {

                    if (posisi == 0) {

                        tampilkanDetail(data);

                    } else if (posisi == 1) {

                        tampilkanForm(data);

                    } else {

                        konfirmasiHapus(data);
                    }
                })
                .show();
    }

    // ==========================================
    // DETAIL SERANGGA
    // ==========================================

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

    // ==========================================
    // FORM TAMBAH DAN EDIT SERANGGA
    // ==========================================

    private void tampilkanForm(DataSnapshot data) {

        if (daftarNamaKategori.isEmpty()) {

            Toast.makeText(
                    this,
                    "Kategori belum tersedia.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        boolean modeEdit = data != null;

        gambarTerpilih = modeEdit ?
                ambilNilai(data, "gambar") : "";

        LinearLayout utama = new LinearLayout(this);

        utama.setOrientation(LinearLayout.VERTICAL);

        utama.setPadding(
                dp(20), dp(25), dp(20), dp(20));

        utama.setBackgroundColor(KREM);

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(true);

        LinearLayout isi = new LinearLayout(this);

        isi.setOrientation(LinearLayout.VERTICAL);

        TextView judul = new TextView(this);

        judul.setText(
                modeEdit ?
                        "Edit Data Serangga" :
                        "Tambah Data Serangga"
        );

        judul.setTextSize(23);
        judul.setTextColor(Color.rgb(35, 58, 40));
        judul.setTypeface(null, Typeface.BOLD);

        isi.addView(judul);

        TextView subjudul = new TextView(this);

        subjudul.setText(
                "Lengkapi informasi serangga berikut");

        subjudul.setTextSize(13);

        subjudul.setTextColor(
                Color.rgb(125, 135, 120));

        LinearLayout.LayoutParams subParams =
                new LinearLayout.LayoutParams(-1, -2);

        subParams.bottomMargin = dp(18);

        isi.addView(subjudul, subParams);

        // AREA FOTO

        LinearLayout areaFoto = new LinearLayout(this);

        areaFoto.setOrientation(LinearLayout.VERTICAL);
        areaFoto.setGravity(Gravity.CENTER);

        GradientDrawable latarFoto = new GradientDrawable();

        latarFoto.setColor(HIJAU_MUDA);
        latarFoto.setCornerRadius(dp(15));

        areaFoto.setBackground(latarFoto);

        LinearLayout.LayoutParams areaParams =
                new LinearLayout.LayoutParams(-1, dp(125));

        areaParams.bottomMargin = dp(18);

        previewFotoForm = new ImageView(this);

        previewFotoForm.setLayoutParams(
                new LinearLayout.LayoutParams(
                        dp(55), dp(55)));

        previewFotoForm.setScaleType(
                ImageView.ScaleType.CENTER_CROP);

        previewFotoForm.setImageResource(
                android.R.drawable.ic_menu_gallery);

        TextView keteranganFoto = new TextView(this);

        keteranganFoto.setText(
                "Pilih gambar serangga");

        keteranganFoto.setTextSize(14);

        keteranganFoto.setTypeface(
                null, Typeface.BOLD);

        keteranganFoto.setTextColor(HIJAU);

        areaFoto.addView(previewFotoForm);
        areaFoto.addView(keteranganFoto);

        if (!gambarTerpilih.isEmpty() &&
                !gambarTerpilih.equals("-")) {

            tampilkanPreview(
                    previewFotoForm,
                    gambarTerpilih
            );
        }

        areaFoto.setOnClickListener(v -> bukaGaleri());

        isi.addView(areaFoto, areaParams);

        // NAMA SERANGGA

        isi.addView(buatLabelForm("Nama Serangga"));

        EditText edtNama = buatInputForm(
                "Masukkan nama serangga");

        isi.addView(edtNama);

        // NAMA ILMIAH

        isi.addView(buatLabelForm("Nama Ilmiah"));

        EditText edtIlmiah = buatInputForm(
                "Masukkan nama ilmiah");

        isi.addView(edtIlmiah);

        // KATEGORI

        isi.addView(buatLabelForm("Kategori"));

        ArrayList<String> idKategori = new ArrayList<>();
        ArrayList<String> namaKategori = new ArrayList<>();

        for (String id : daftarNamaKategori.keySet()) {

            idKategori.add(id);
            namaKategori.add(daftarNamaKategori.get(id));
        }

        Spinner spinner = new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        namaKategori
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinner.setAdapter(adapter);

        spinner.setPadding(
                dp(8), 0, dp(8), 0);

        spinner.setBackground(buatLatarInput());

        LinearLayout.LayoutParams spinnerParams =
                new LinearLayout.LayoutParams(-1, dp(46));

        spinnerParams.bottomMargin = dp(12);

        isi.addView(spinner, spinnerParams);

        // KARAKTERISTIK

        isi.addView(buatLabelForm("Karakteristik"));

        EditText edtKarakteristik = buatInputForm(
                "Masukkan karakteristik serangga");

        isi.addView(edtKarakteristik);

        // HABITAT

        isi.addView(buatLabelForm("Habitat"));

        EditText edtHabitat = buatInputForm(
                "Masukkan habitat");

        isi.addView(edtHabitat);

        // MAKANAN

        isi.addView(buatLabelForm("Makanan"));

        EditText edtMakanan = buatInputForm(
                "Masukkan jenis makanan");

        isi.addView(edtMakanan);

        // PERAN EKOSISTEM

        isi.addView(buatLabelForm("Peran Ekosistem"));

        EditText edtPeran = buatInputForm(
                "Masukkan peran dalam ekosistem");

        isi.addView(edtPeran);

        // ISI DATA JIKA MODE EDIT

        if (modeEdit) {

            edtNama.setText(
                    ambilNilai(data, "nama"));

            edtIlmiah.setText(
                    ambilNilai(data, "nama_ilmiah"));

            edtKarakteristik.setText(
                    ambilNilai(data, "karakteristik"));

            edtHabitat.setText(
                    ambilNilai(data, "habitat"));

            edtMakanan.setText(
                    ambilNilai(data, "makanan"));

            edtPeran.setText(
                    ambilNilai(data, "peran"));

            String kategoriLama =
                    ambilNilai(data, "id_kategori");

            int posisi =
                    idKategori.indexOf(kategoriLama);

            if (posisi >= 0) {
                spinner.setSelection(posisi);
            }
        }

        scroll.addView(isi);

        // TOMBOL SIMPAN

        TextView tombolSimpan = new TextView(this);

        tombolSimpan.setText(
                modeEdit ?
                        "Simpan Perubahan" :
                        "Simpan Data"
        );

        tombolSimpan.setTextSize(14);

        tombolSimpan.setTypeface(
                null, Typeface.BOLD);

        tombolSimpan.setTextColor(Color.WHITE);

        tombolSimpan.setGravity(Gravity.CENTER);

        tombolSimpan.setBackground(buatLatarTombol());

        tombolSimpan.setPadding(
                dp(10), dp(16), dp(10), dp(16));

        LinearLayout.LayoutParams simpanParams =
                new LinearLayout.LayoutParams(-1, -2);

        simpanParams.topMargin = dp(18);

        utama.addView(
                scroll,
                new LinearLayout.LayoutParams(
                        -1, 0, 1
                )
        );

        utama.addView(tombolSimpan, simpanParams);

        // DIALOG

        AlertDialog dialog =
                new AlertDialog.Builder(this).create();

        dialog.setView(utama);

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent);

            dialog.getWindow().setLayout(
                    -1, -1);
        }

        // SIMPAN DATA KE FIREBASE

        tombolSimpan.setOnClickListener(v -> {

            String nama =
                    edtNama.getText().toString().trim();

            String ilmiah =
                    edtIlmiah.getText().toString().trim();

            String karakteristik =
                    edtKarakteristik.getText().toString().trim();

            String habitat =
                    edtHabitat.getText().toString().trim();

            String makanan =
                    edtMakanan.getText().toString().trim();

            String peran =
                    edtPeran.getText().toString().trim();

            if (nama.isEmpty() ||
                    ilmiah.isEmpty() ||
                    habitat.isEmpty() ||
                    makanan.isEmpty() ||
                    gambarTerpilih.isEmpty() ||
                    gambarTerpilih.equals("-")) {

                Toast.makeText(
                        this,
                        "Lengkapi data dan pilih foto.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (spinner.getSelectedItemPosition() < 0) {

                Toast.makeText(
                        this,
                        "Pilih kategori terlebih dahulu.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Map<String, Object> nilai =
                    new java.util.HashMap<>();

            nilai.put("nama", nama);
            nilai.put("nama_ilmiah", ilmiah);

            nilai.put(
                    "karakteristik",
                    karakteristik.isEmpty() ? "-" : karakteristik
            );

            nilai.put("habitat", habitat);
            nilai.put("makanan", makanan);

            nilai.put(
                    "peran",
                    peran.isEmpty() ? "-" : peran
            );

            nilai.put("gambar", gambarTerpilih);

            nilai.put(
                    "id_kategori",
                    idKategori.get(
                            spinner.getSelectedItemPosition()
                    )
            );

            if (modeEdit) {

                database.child(data.getKey())
                        .updateChildren(nilai)

                        .addOnSuccessListener(unused -> {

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
                                    "Gagal mengedit data.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        });

            } else {

                String key = database.push().getKey();

                if (key == null) {

                    Toast.makeText(
                            this,
                            "Gagal membuat ID data.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                database.child(key)
                        .setValue(nilai)

                        .addOnSuccessListener(unused -> {

                            Toast.makeText(
                                    this,
                                    "Data berhasil ditambahkan.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            dialog.dismiss();

                            ambilData();
                        })

                        .addOnFailureListener(error -> {

                            Toast.makeText(
                                    this,
                                    "Gagal menambahkan data.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        });
            }
        });
    }

    // ==========================================
    // LABEL FORM
    // ==========================================

    private TextView buatLabelForm(String teks) {

        TextView label = new TextView(this);

        label.setText(teks);
        label.setTextSize(12);

        label.setTextColor(
                Color.rgb(40, 65, 43));

        label.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.topMargin = dp(2);
        params.bottomMargin = dp(6);

        label.setLayoutParams(params);

        return label;
    }

    // ==========================================
    // INPUT FORM
    // ==========================================

    private EditText buatInputForm(String hint) {

        EditText input = new EditText(this);

        input.setHint(hint);
        input.setTextSize(12);
        input.setSingleLine(true);

        input.setTextColor(
                Color.rgb(45, 60, 45));

        input.setHintTextColor(
                Color.rgb(145, 150, 140));

        input.setPadding(
                dp(12), 0, dp(12), 0);

        input.setBackground(buatLatarInput());

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(46));

        params.bottomMargin = dp(10);

        input.setLayoutParams(params);

        return input;
    }

    // ==========================================
    // BACKGROUND INPUT
    // ==========================================

    private GradientDrawable buatLatarInput() {

        GradientDrawable bentuk =
                new GradientDrawable();

        bentuk.setColor(Color.WHITE);

        bentuk.setCornerRadius(dp(11));

        bentuk.setStroke(
                dp(1),
                Color.rgb(225, 229, 220)
        );

        return bentuk;
    }

    // ==========================================
    // BACKGROUND TOMBOL
    // ==========================================

    private GradientDrawable buatLatarTombol() {

        GradientDrawable bentuk =
                new GradientDrawable();

        bentuk.setColor(HIJAU_TUA);

        bentuk.setCornerRadius(dp(12));

        return bentuk;
    }

    // ==========================================
    // KONFIRMASI HAPUS
    // ==========================================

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

                            .addOnSuccessListener(unused -> {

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

    // ==========================================
    // AMBIL NILAI FIREBASE
    // ==========================================

    private String ambilNilai(
            DataSnapshot data, String kolom) {

        String nilai =
                data.child(kolom).getValue(String.class);

        return nilai != null ? nilai : "-";
    }

    // ==========================================
    // PESAN KOSONG
    // ==========================================

    private void tambahPesan(String pesan) {

        TextView teks = new TextView(this);

        teks.setText(pesan);
        teks.setTextSize(15);
        teks.setTextColor(Color.GRAY);

        teks.setGravity(Gravity.CENTER);

        teks.setPadding(
                dp(10), dp(20), dp(10), dp(20));

        daftarSerangga.addView(teks);
    }

    // ==========================================
    // KONVERSI DP
    // ==========================================

    private int dp(int nilai) {

        return (int) (
                nilai *
                        getResources().getDisplayMetrics().density
        );
    }
}
