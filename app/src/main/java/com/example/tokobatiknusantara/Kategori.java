package com.example.tokobatiknusantara;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class Kategori extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();

    private RegisterAPI api;
    private TextView tvKategoriTitle;

    private String receivedCategory = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kategori);

        tvKategoriTitle = findViewById(R.id.tvKategoriTitle);

        if (getIntent().getExtras() != null) {
            receivedCategory = getIntent().getExtras().getString("category");
            if (receivedCategory != null) {
                tvKategoriTitle.setText(receivedCategory);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(receivedCategory);
                }
            } else {
                tvKategoriTitle.setText("Produk Kategori");
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Produk Kategori");
                }
            }
        } else {
            tvKategoriTitle.setText("Produk Kategori");
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Produk Kategori");
            }
        }

        recyclerView = findViewById(R.id.rvKategoriProduk);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(filteredProducts, this);
        recyclerView.setAdapter(adapter);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ServerAPI.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(RegisterAPI.class);

        loadProducts();
    }

    private void loadProducts() {
        Call<List<Product>> call = api.getProducts();

        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allProducts.clear();
                    allProducts.addAll(response.body());
                    Log.d("KategoriDebug", "Jumlah produk yang dimuat dari API: " + allProducts.size());

                    filterProductsByCategory(receivedCategory);

                } else {
                    Log.e("KategoriDebug", "Respon API tidak berhasil atau body kosong. Code: " + response.code());
                    Toast.makeText(Kategori.this, "Gagal memuat data produk", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Log.e("KategoriDebug", "Koneksi API gagal: " + t.getMessage(), t);
                Toast.makeText(Kategori.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterProductsByCategory(String category) {
        Log.d("KategoriDebug", "Kategori yang diterima untuk filter (dari Intent): '" + (category != null ? category : "NULL/EMPTY") + "'");

        filteredProducts.clear();

        if (category == null || category.isEmpty() || category.equalsIgnoreCase("Semua")) {
            filteredProducts.addAll(allProducts);
            Log.d("KategoriDebug", "Tidak ada filter kategori diterapkan (atau 'Semua'). Total produk: " + filteredProducts.size());
        } else {
            int productsAdded = 0;
            String targetCategoryTrimmed = category.trim(); // Trim kategori yang diterima sekali saja

            for (Product p : allProducts) {
                String productCategory = p.getKategori() != null ? p.getKategori().trim() : "";
                String productName = p.getMerk() != null ? p.getMerk() : "Unknown Product";

                // Log perbandingan untuk setiap produk
                Log.d("KategoriDebug", "  Membandingkan Produk '" + productName + "' (Kategori: '" + productCategory + "') dengan Target Kategori: '" + targetCategoryTrimmed + "'");

                if (productCategory.equalsIgnoreCase(targetCategoryTrimmed)) {
                    filteredProducts.add(p);
                    productsAdded++;
                    Log.d("KategoriDebug", "  --> Produk '" + productName + "' DITAMBAHKAN ke daftar filter.");
                }
            }
            Log.d("KategoriDebug", "Jumlah produk setelah difilter untuk '" + category + "': " + productsAdded);
        }
        adapter.notifyDataSetChanged();
    }
}