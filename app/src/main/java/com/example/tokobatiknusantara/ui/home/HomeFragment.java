package com.example.tokobatiknusantara.ui.home;

import static com.example.tokobatiknusantara.ServerAPI.BASE_URL_Image;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.example.tokobatiknusantara.R;
import com.example.tokobatiknusantara.RegisterAPI;
import com.example.tokobatiknusantara.Product;
import com.example.tokobatiknusantara.RetrofitClientInstance;
import com.example.tokobatiknusantara.ServerAPI;
import com.example.tokobatiknusantara.databinding.FragmentHomeBinding;
import com.example.tokobatiknusantara.Kategori;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    private HomeViewModel mViewModel;
    private TextView tvGreeting;
    private RecyclerView rvBestSeller;
    private BestSellerAdapter bestSellerAdapter;
    private RegisterAPI registerAPI;

    private LinearLayout ktPakaian, ktAksesoris, ktInterior, ktKerajinan;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        loadProfile();

        ImageSlider imageSlider = root.findViewById(R.id.imageSlider);
        ArrayList<SlideModel> slideModels = new ArrayList<>();
        slideModels.add(new SlideModel(R.drawable.banner1, ScaleTypes.CENTER_CROP));
        slideModels.add(new SlideModel(R.drawable.banner2, ScaleTypes.CENTER_CROP));
        slideModels.add(new SlideModel(R.drawable.banner3, ScaleTypes.CENTER_CROP));
        imageSlider.setImageList(slideModels, ScaleTypes.CENTER_CROP);

        binding.rvBestSeller.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        bestSellerAdapter = new BestSellerAdapter();
        binding.rvBestSeller.setAdapter(bestSellerAdapter);

        registerAPI = RetrofitClientInstance.getRetrofitInstance().create(RegisterAPI.class);

        loadBestSellerProducts();

        ktPakaian = root.findViewById(R.id.ktpakaian);
        ktAksesoris = root.findViewById(R.id.ktaksesoris);
        ktInterior = root.findViewById(R.id.ktinterior);
        ktKerajinan = root.findViewById(R.id.ttkerajinan);

        setupCategoryListeners();

        return root;
    }

    private void setupCategoryListeners() {
        ktPakaian.setOnClickListener(v -> startCategoryActivity("Pakaian Batik"));
        ktAksesoris.setOnClickListener(v -> startCategoryActivity("Aksesoris Batik"));
        ktInterior.setOnClickListener(v -> startCategoryActivity("Produk Interior"));
        ktKerajinan.setOnClickListener(v -> startCategoryActivity("Kerajinan Batik"));
    }

    private void startCategoryActivity(String category) {
        Intent intent = new Intent(requireContext(), Kategori.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }

    private void loadProfile() {
        Log.d("HomeFragment", "Memuat profil...");
        SharedPreferences sharedPreferences = requireActivity()
                .getSharedPreferences("user_session", Context.MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "Guest@gmail.com");

        ServerAPI urlAPI = new ServerAPI();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(urlAPI.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        RegisterAPI api = retrofit.create(RegisterAPI.class);
        api.getProfile(email).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    if (response.isSuccessful() && response.body() != null) {
                        JSONObject json = new JSONObject(response.body().string());
                        if (json.getInt("result") == 1) {
                            JSONObject data = json.getJSONObject("data");
                            updateUI(
                                    data.getString("nama"),
                                    data.getString("foto")
                            );
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showError("Gagal memuat data profil");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                showError("Koneksi gagal: " + t.getMessage());
            }
        });
    }

    private void updateUI(String nama, String foto) {
        binding.tvGreeting.setText("Hai " + nama + " \uD83D\uDC4B");
        Glide.with(requireContext())
                .load(BASE_URL_Image + "avatar/" + foto)
                .centerCrop()
                .placeholder(R.drawable.ic_profile_black_24dp)
                .error(R.drawable.ic_profile_black_24dp)
                .into(binding.imgProfile);
    }

    private void showError(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        } else {
            Log.e("HomeFragment", "Fragment tidak terpasang ke konteks. Error: " + message);
        }
    }

    private void loadBestSellerProducts() {
        registerAPI.getBestSellerProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    bestSellerAdapter.setProductList(response.body());
                } else {
                    Toast.makeText(getContext(), "Gagal memuat produk terlaris", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
    }
}