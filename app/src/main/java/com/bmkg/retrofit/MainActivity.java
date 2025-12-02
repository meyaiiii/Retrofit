/*
package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;

import com.bmkg.retrofit.model.Location;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvLokasi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvLokasi = findViewById(R.id.rvLokasi);
        rvLokasi.setLayoutManager(new LinearLayoutManager(this));

        List<Location> list = loadLocations();

        LocationAdapter adapter = new LocationAdapter(list, loc -> {
            Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
            intent.putExtra("kode_wilayah", loc.getCode());
            startActivity(intent);
        });

        rvLokasi.setAdapter(adapter);
    }

    private List<Location> loadLocations() {
        List<Location> list = new ArrayList<>();

        try {
            InputStream is = getAssets().open("lokasi.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");

            Gson gson = new Gson();
            Type listType = new TypeToken<List<Location>>() {}.getType();
            list = gson.fromJson(json, listType);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

}
*/


/*package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.bmkg.retrofit.model.Location;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Deklarasi UI Komponen
    Spinner spinProv, spinKab, spinKec, spinDesa;
    Button btnCek;

    // Variabel untuk menampung master data dari JSON
    List<Location> allLocations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        spinProv = findViewById(R.id.spinProvinsi);
        spinKab = findViewById(R.id.spinKabupaten);
        spinKec = findViewById(R.id.spinKecamatan);
        spinDesa = findViewById(R.id.spinDesa);
        btnCek = findViewById(R.id.btnCekCuaca);

        // 1. Baca data JSON sekali saja di awal
        loadJsonData();

        // 2. Setup Awal: Masukkan data Provinsi ke Spinner pertama
        setupSpinner(spinProv, getFilteredList("provinsi", null));

        // 3. Listener: Jika Provinsi dipilih, isi Kabupaten
        spinProv.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Location selectedProv = (Location) parent.getItemAtPosition(position);
                // Filter kabupaten yang parent-nya adalah kode provinsi ini
                setupSpinner(spinKab, getFilteredList("kabupaten", selectedProv.getCode()));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 4. Listener: Jika Kabupaten dipilih, isi Kecamatan
        spinKab.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Location selectedKab = (Location) parent.getItemAtPosition(position);
                // Filter kecamatan yang parent-nya adalah kode kabupaten ini
                setupSpinner(spinKec, getFilteredList("kecamatan", selectedKab.getCode()));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 5. Listener: Jika Kecamatan dipilih, isi Desa
        spinKec.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Location selectedKec = (Location) parent.getItemAtPosition(position);
                // Filter desa yang parent-nya adalah kode kecamatan ini
                setupSpinner(spinDesa, getFilteredList("desa", selectedKec.getCode()));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 6. Tombol Klik: Ambil kode dari Spinner Desa (level paling bawah)
        btnCek.setOnClickListener(v -> {
            Location selectedDesa = (Location) spinDesa.getSelectedItem();

            if (selectedDesa != null) {
                Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
                // Kirim kode wilayah (adm4) ke Activity Weather
                intent.putExtra("kode_wilayah", selectedDesa.getCode());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Mohon pilih lokasi sampai level desa", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Fungsi membaca file JSON dari folder assets
    private void loadJsonData() {
        try {
            InputStream is = getAssets().open("lokasi.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");

            Gson gson = new Gson();
            Type listType = new TypeToken<List<Location>>() {}.getType();
            allLocations = gson.fromJson(json, listType);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal memuat data lokasi", Toast.LENGTH_SHORT).show();
        }
    }

    // Fungsi Filter Logic
    private List<Location> getFilteredList(String level, String parentCode) {
        List<Location> results = new ArrayList<>();
        for (Location loc : allLocations) {
            // Cek apakah levelnya sesuai (misal "kabupaten")
            if (loc.getLevel() != null && loc.getLevel().equalsIgnoreCase(level)) {

                // Khusus Provinsi (level paling atas), parentCode-nya null
                if (parentCode == null) {
                    results.add(loc);
                }
                // Untuk level lain, parentCode harus cocok dengan yang diminta
                else if (loc.getParent() != null && loc.getParent().equals(parentCode)) {
                    results.add(loc);
                }
            }
        }
        return results;
    }

    // Fungsi Helper untuk memasang data ke Spinner
    private void setupSpinner(Spinner spinner, List<Location> data) {
        ArrayAdapter<Location> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                data
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }
}*/

package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.bmkg.retrofit.model.Location;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvLokasi;
    TextView tvTitle;
    LocationAdapter adapter;
    List<Location> allLocations = new ArrayList<>();

    // Menyimpan state saat ini
    String currentLevel = "provinsi";
    String currentParent = null;

    // Menyimpan judul history untuk tombol back (Opsional, biar rapi)
    String selectedKecamatanName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvLokasi = findViewById(R.id.rvLokasi);
        tvTitle = findViewById(R.id.tvTitle);
        rvLokasi.setLayoutManager(new LinearLayoutManager(this));

        // 1. Load semua data JSON ke memori
        loadLocations();

        // 2. Setup Adapter awal (Tampilkan Provinsi)
        List<Location> initialData = filterLocations("provinsi", null);

        adapter = new LocationAdapter(initialData, new LocationAdapter.OnItemClick() {
            @Override
            public void onClick(Location location) {
                handleItemClick(location);
            }
        });
        rvLokasi.setAdapter(adapter);
    }

    // Fungsi logic klik bertahap
    private void handleItemClick(Location loc) {
        String level = loc.getLevel();
        String code = loc.getCode();
        String name = loc.getName();

        if (level.equalsIgnoreCase("provinsi")) {
            // Jika klik Provinsi -> Tampilkan Kabupaten
            updateUI("kabupaten", code, "Pilih Kabupaten");
        }
        else if (level.equalsIgnoreCase("kabupaten")) {
            // Jika klik Kabupaten -> Tampilkan Kecamatan
            updateUI("kecamatan", code, "Pilih Kecamatan");
        }
        else if (level.equalsIgnoreCase("kecamatan")) {
            // Jika klik Kecamatan -> Tampilkan Desa
            selectedKecamatanName = name; // Simpan nama kecamatan untuk judul
            updateUI("desa", code, "Pilih Desa / Kelurahan");
        }
        else if (level.equalsIgnoreCase("desa")) {
            // Jika klik Desa -> Buka WeatherActivity
            Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
            intent.putExtra("kode_wilayah", code);

            // Fix nama lokasi: Gabungkan nama desa + kecamatan yang disimpan tadi
            String judulLengkap = name + ", " + selectedKecamatanName;
            intent.putExtra("nama_wilayah", judulLengkap);

            startActivity(intent);
        }
    }

    // Fungsi untuk memperbarui isi RecyclerView dan Judul
    private void updateUI(String nextLevel, String parentCode, String titleText) {
        List<Location> nextData = filterLocations(nextLevel, parentCode);

        if (nextData.isEmpty()) {
            Toast.makeText(this, "Data tidak ditemukan untuk wilayah ini", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update state
        currentLevel = nextLevel;
        currentParent = parentCode;
        tvTitle.setText(titleText);

        // Refresh adapter
        adapter.updateList(nextData);
    }

    // Logic Tombol Back: Agar tidak langsung keluar aplikasi, tapi naik level dulu
    @Override
    public void onBackPressed() {
        if (currentLevel.equals("desa")) {
            // Kembali ke Kecamatan (cari parent dari desa saat ini, yaitu kecamatan)
            // Cara gampang: Kita tahu struktur kode, misal 33.15.19 (Kec) -> 33.15 (Kab)
            // Tapi agar aman, kita hardcode flow mundur:

            // Desa -> Kecamatan (ambil 2 level kode pertama, misal 33.15.19)
            String grandParent = currentParent.substring(0, currentParent.lastIndexOf(".")); // jadi 33.15
            updateUI("kecamatan", grandParent, "Pilih Kecamatan");

        } else if (currentLevel.equals("kecamatan")) {
            // Kembali ke Kabupaten
            String grandParent = currentParent.substring(0, currentParent.lastIndexOf(".")); // jadi 33
            updateUI("kabupaten", grandParent, "Pilih Kabupaten");

        } else if (currentLevel.equals("kabupaten")) {
            // Kembali ke Provinsi
            updateUI("provinsi", null, "Pilih Provinsi");

        } else {
            // Sudah di Provinsi, keluar aplikasi
            super.onBackPressed();
        }
    }

    private void loadLocations() {
        try {
            InputStream is = getAssets().open("lokasi.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Location>>() {}.getType();
            allLocations = gson.fromJson(json, listType);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<Location> filterLocations(String level, String parentCode) {
        List<Location> filtered = new ArrayList<>();
        for (Location loc : allLocations) {
            if (loc.getLevel().equalsIgnoreCase(level)) {
                if (parentCode == null) {
                    filtered.add(loc);
                } else if (loc.getParent() != null && loc.getParent().equals(parentCode)) {
                    filtered.add(loc);
                }
            }
        }
        return filtered;
    }
}