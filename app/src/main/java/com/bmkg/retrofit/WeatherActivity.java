/*package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import com.bmkg.retrofit.api.ApiClient;
import com.bmkg.retrofit.api.ApiService;
import com.bmkg.retrofit.model.CuacaItem;
import com.bmkg.retrofit.model.DailyForecast;
import com.bmkg.retrofit.model.DataItem;
import com.bmkg.retrofit.model.ResponseData;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WeatherActivity extends AppCompatActivity {

    TextView tvLokasi, tvSuhu, tvCuaca;
    RecyclerView rvJam;
    //    tambahan baru
    RecyclerView rvDaily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        tvLokasi = findViewById(R.id.tvLokasi);
        tvSuhu = findViewById(R.id.tvSuhu);
        tvCuaca = findViewById(R.id.tvCuaca);

        rvJam = findViewById(R.id.rvJam);
        rvJam.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        rvDaily = findViewById(R.id.rvDaily);
        rvDaily.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );

        String kodeAdm4 = getIntent().getStringExtra("kode_wilayah");
        loadWeather(kodeAdm4);
    }

    private void loadWeather(String adm4Code) {

        ApiService api = ApiClient.getClient().create(ApiService.class);
        api.getWeatherByAdm4(adm4Code).enqueue(new Callback<ResponseData>() {
            @Override
            public void onResponse(Call<ResponseData> call, Response<ResponseData> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Log.e("API", "Response error");
                    return;
                }

                DataItem item = response.body().data.get(0);

                // Set lokasi
                tvLokasi.setText(item.lokasi.desa + ", " + item.lokasi.kecamatan);

                // Ambil cuaca jam pertama
                CuacaItem first = item.cuaca.get(0).get(0);
                tvSuhu.setText(first.t + "°");
                tvCuaca.setText(first.weather_desc);

                // Buat list semua cuaca
                List<CuacaItem> jamList = new ArrayList<>();

                for (List<CuacaItem> inner : item.cuaca) {
                    jamList.addAll(inner);
                }

                rvJam.setAdapter(new WeatherHourAdapter(jamList, WeatherActivity.this));
//                tambah baru

                // --- Prakiraan 5 Hari ---
                List<DailyForecast> dailyList = new ArrayList<>();

                int maxHari = Math.min(item.cuaca.size(), 5); // ambil maksimal 5 hari

                for (int d = 0; d < maxHari; d++) {
                    List<CuacaItem> hariList = item.cuaca.get(d);
                    if (hariList == null || hariList.isEmpty()) continue;

                    // Suhu max & min hari ini
                    int maxTemp = Integer.MIN_VALUE;
                    int minTemp = Integer.MAX_VALUE;
                    double totalTp = 0;

                    for (CuacaItem c : hariList) {
                        if (c.t > maxTemp) maxTemp = c.t;
                        if (c.t < minTemp) minTemp = c.t;
                        totalTp += c.tp;
                    }

                    double avgTp = totalTp / hariList.size();
                    int rainChance = (int) Math.min(100, Math.round(avgTp * 20)); // pendekatan sederhana

                    // Ambil 1 cuaca representatif (tengah hari)
                    CuacaItem rep = hariList.get(hariList.size() / 2);

                    // Format label tanggal (simple: ambil "dd-MM")
                    String localDate = rep.local_datetime.substring(0, 10); // "2025-11-23"
                    String dayLabel = localDate.substring(8, 10) + "/" + localDate.substring(5, 7);

                    DailyForecast df = new DailyForecast(
                            dayLabel,
                            maxTemp,
                            minTemp,
                            rep.weather_desc,
                            rep.image,
                            rainChance
                    );

                    dailyList.add(df);
                }

                // set adapter ke RecyclerView harian
                rvDaily.setAdapter(new DailyForecastAdapter(dailyList, WeatherActivity.this));

            }

            @Override
            public void onFailure(Call<ResponseData> call, Throwable t) {
                Log.e("API ERROR", t.getMessage());
            }
        });

    }
}*/

package com.bmkg.retrofit;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.bmkg.retrofit.api.ApiClient;
import com.bmkg.retrofit.api.ApiService;
import com.bmkg.retrofit.model.CuacaItem;
import com.bmkg.retrofit.model.DailyForecast;
import com.bmkg.retrofit.model.DataItem;
import com.bmkg.retrofit.model.ResponseData;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WeatherActivity extends AppCompatActivity {

    TextView tvLokasi, tvSuhu, tvCuaca;
    RecyclerView rvJam, rvDaily;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        // 1. Inisialisasi View
        tvLokasi = findViewById(R.id.tvLokasi);
        tvSuhu = findViewById(R.id.tvSuhu);
        tvCuaca = findViewById(R.id.tvCuaca);
        rvJam = findViewById(R.id.rvJam);
        rvDaily = findViewById(R.id.rvDaily);

        // 2. Setup RecyclerView Layout Manager (Horizontal)
        rvJam.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvDaily.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // 3. TERIMA DATA DARI INTENT (MAIN ACTIVITY)
        String kodeAdm4 = getIntent().getStringExtra("kode_wilayah");
        String namaWilayah = getIntent().getStringExtra("nama_wilayah");

        // 4. SET JUDUL LOKASI MANUAL
        // Kita set langsung dari nama yang dikirim MainActivity agar akurat.
        if (namaWilayah != null) {
            tvLokasi.setText(namaWilayah);
        } else {
            tvLokasi.setText(kodeAdm4); // Fallback jika nama null
        }

        // 5. Panggil API
        loadWeather(kodeAdm4);
    }

    private void loadWeather(String adm4Code) {
        ApiService api = ApiClient.getClient().create(ApiService.class);

        // Panggilan Asynchronous ke API BMKG
        api.getWeatherByAdm4(adm4Code).enqueue(new Callback<ResponseData>() {
            @Override
            public void onResponse(Call<ResponseData> call, Response<ResponseData> response) {
                // Cek validitas response
                if (!response.isSuccessful() || response.body() == null || response.body().data.isEmpty()) {
                    Log.e("API", "Response error atau data kosong");
                    Toast.makeText(WeatherActivity.this, "Data cuaca tidak tersedia", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Ambil data pertama (biasanya cuma ada 1 item data)
                DataItem item = response.body().data.get(0);

                // --- BAGIAN HEADER (CUACA SAAT INI) ---
                // Mengambil data jam pertama (indeks 0,0) sebagai cuaca "Saat Ini"
                if (!item.cuaca.isEmpty() && !item.cuaca.get(0).isEmpty()) {
                    CuacaItem now = item.cuaca.get(0).get(0);
                    tvSuhu.setText(now.t + "°");
                    tvCuaca.setText(now.weather_desc);
                }

                // --- BAGIAN 1: LIST CUACA PER JAM (FLAT LIST) ---
                List<CuacaItem> jamList = new ArrayList<>();
                // API BMKG mengembalikan List<List<CuacaItem>>, kita ratakan jadi satu List panjang
                for (List<CuacaItem> inner : item.cuaca) {
                    jamList.addAll(inner);
                }
                // Pasang ke Adapter Jam
                rvJam.setAdapter(new WeatherHourAdapter(jamList, WeatherActivity.this));


                // --- BAGIAN 2: LIST PRAKIRAAN 3-5 HARI KEDEPAN ---
                List<DailyForecast> dailyList = new ArrayList<>();

                // Batasi maksimal 5 hari atau sesuai jumlah data yang ada
                int maxHari = Math.min(item.cuaca.size(), 5);

                for (int d = 0; d < maxHari; d++) {
                    List<CuacaItem> hariList = item.cuaca.get(d);

                    // Lewati jika data hari tersebut kosong
                    if (hariList == null || hariList.isEmpty()) continue;

                    // Logika mencari Min/Max Suhu dalam satu hari
                    int maxTemp = Integer.MIN_VALUE;
                    int minTemp = Integer.MAX_VALUE;
                    double totalTp = 0; // curah hujan

                    for (CuacaItem c : hariList) {
                        if (c.t > maxTemp) maxTemp = c.t;
                        if (c.t < minTemp) minTemp = c.t;
                        totalTp += c.tp;
                    }

                    // Ambil item tengah hari (siang) sebagai representasi ikon cuaca harian
                    int middleIndex = hariList.size() / 2;
                    CuacaItem rep = hariList.get(middleIndex);

                    // Format Tanggal (ambil dari local_datetime string)
                    // Format asli: "YYYY-MM-DD HH:mm:ss" -> Kita ambil Tanggal/Bulan
                    String rawDate = rep.local_datetime;
                    String dayLabel = "Hari Ini";
                    try {
                        // Mengambil substring tanggal (dd) dan bulan (MM)
                        String tanggal = rawDate.substring(8, 10);
                        String bulan = rawDate.substring(5, 7);
                        dayLabel = tanggal + "/" + bulan;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    // Hitung peluang hujan sederhana (Rumus estimasi dari curah hujan)
                    double avgTp = totalTp / hariList.size();
                    int rainChance = (int) Math.min(100, Math.round(avgTp * 20));

                    // Masukkan ke model DailyForecast
                    DailyForecast df = new DailyForecast(
                            dayLabel,
                            maxTemp,
                            minTemp,
                            rep.weather_desc, // deskripsi cuaca siang hari
                            rep.image,        // icon cuaca siang hari
                            rainChance
                    );
                    dailyList.add(df);
                }

                // Pasang ke Adapter Harian
                rvDaily.setAdapter(new DailyForecastAdapter(dailyList, WeatherActivity.this));
            }

            @Override
            public void onFailure(Call<ResponseData> call, Throwable t) {
                Log.e("API ERROR", "Gagal fetch data: " + t.getMessage());
                Toast.makeText(WeatherActivity.this, "Gagal terhubung ke server BMKG", Toast.LENGTH_LONG).show();
            }
        });
    }
}