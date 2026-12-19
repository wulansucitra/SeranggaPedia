
package com.example.seranggapedia;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "seranggapedia.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String kategori = "CREATE TABLE kategori (" +
                "id_kategori INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama_kategori TEXT NOT NULL, " +
                "deskripsi TEXT)";

        db.execSQL(kategori);

        String serangga = "CREATE TABLE serangga (" +
                "id_serangga INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_kategori INTEGER NOT NULL, " +
                "nama_serangga TEXT NOT NULL, " +
                "nama_ilmiah TEXT, " +
                "karakteristik TEXT, " +
                "habitat TEXT, " +
                "makanan TEXT, " +
                "peran TEXT, " +
                "gambar TEXT, " +
                "FOREIGN KEY(id_kategori) " +
                "REFERENCES kategori(id_kategori) " +
                "ON DELETE RESTRICT " +
                "ON UPDATE CASCADE)";

        db.execSQL(serangga);

        tambahKategoriAwal(db);
        tambahSeranggaAwal(db);
    }

    private void tambahKategoriAwal(SQLiteDatabase db) {

        String[] kategori = {
                "Kupu-kupu",
                "Kumbang",
                "Lebah",
                "Semut",
                "Capung",
                "Belalang"
        };

        for (String nama : kategori) {

            ContentValues values = new ContentValues();
            values.put("nama_kategori", nama);
            values.put("deskripsi", "Kategori " + nama);

            db.insert("kategori", null, values);
        }
    }

    private void tambahSeranggaAwal(SQLiteDatabase db) {

        tambahSerangga(db, 1, "Kupu-kupu",
                "Papilio demoleus",
                "Memiliki sayap berwarna menarik",
                "Taman dan hutan",
                "Nektar bunga",
                "Membantu proses penyerbukan");

        tambahSerangga(db, 3, "Lebah",
                "Apis cerana",
                "Memiliki tubuh berbulu dan hidup berkoloni",
                "Kebun dan taman",
                "Nektar dan serbuk sari",
                "Membantu penyerbukan tanaman");

        tambahSerangga(db, 2, "Kumbang",
                "Coccinella septempunctata",
                "Memiliki sayap keras sebagai pelindung",
                "Tanah dan pepohonan",
                "Kutu daun dan tumbuhan",
                "Sebagian membantu mengendalikan hama");

        tambahSerangga(db, 5, "Capung",
                "Orthetrum sabina",
                "Memiliki dua pasang sayap dan mata besar",
                "Sekitar sungai dan kolam",
                "Nyamuk dan serangga kecil",
                "Membantu mengendalikan populasi nyamuk");

        tambahSerangga(db, 6, "Belalang",
                "Valanga nigricornis",
                "Memiliki kaki belakang kuat untuk melompat",
                "Padang rumput dan kebun",
                "Daun dan rumput",
                "Bagian dari rantai makanan");
    }

    private void tambahSerangga(
            SQLiteDatabase db,
            int idKategori,
            String nama,
            String ilmiah,
            String ciri,
            String habitat,
            String makanan,
            String peran) {

        ContentValues values = new ContentValues();

        values.put("id_kategori", idKategori);
        values.put("nama_serangga", nama);
        values.put("nama_ilmiah", ilmiah);
        values.put("karakteristik", ciri);
        values.put("habitat", habitat);
        values.put("makanan", makanan);
        values.put("peran", peran);
        values.put("gambar", "");

        db.insert("serangga", null, values);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS serangga");
        db.execSQL("DROP TABLE IF EXISTS kategori");

        onCreate(db);
    }
}
