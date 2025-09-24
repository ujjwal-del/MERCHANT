/*
@Author: Khristian Geminiano
@Date: 12/11/2024
 */
package com.hellocaptain.shop.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.item.LanguageAdapter;
import com.hellocaptain.shop.json.AllUserLanguageResponseJson;
import com.hellocaptain.shop.models.LanguageModel;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.SharedPrefrence;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import java.util.List;
import java.util.Objects;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StartUpLanguageActivity extends AppCompatActivity {

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPrefrence preference = SharedPrefrence.getInstance(this);

        setContentView(R.layout.activity_language);

        ImageView back_btn = findViewById(R.id.back_btn);
        back_btn.setOnClickListener(view -> finish());
        getLanguage();

        boolean isFirstOpen = preference.getBoolean("IS_FIRST_OPEN", true);
        final User user = BaseApp.getInstance(this).getLoginUser();

        if (isFirstOpen)
            back_btn.setVisibility(View.GONE);

        //Dont show this activity if not first open
        if (!isFirstOpen || user != null) {
            finish();
            startActivity(new Intent(this, SplashActivity.class));
        }
    }

    private void getLanguage() {

        User loginUser = BaseApp.getInstance(this).getLoginUser();
        MerchantService userService = ServiceGenerator.createService(
                MerchantService.class, "1234", "1234");
        userService.getMerchantLanguage().enqueue(new Callback<AllUserLanguageResponseJson>() {
            @Override
            public void onResponse(@NonNull Call<AllUserLanguageResponseJson> call, @NonNull Response<AllUserLanguageResponseJson> response) {

                if (response.isSuccessful()) {
                    RecyclerView rvLanguage = findViewById(R.id.rvLanguage);
                    LinearLayout lytNoData = findViewById(R.id.lytNoData);

                    List<LanguageModel> listData = Objects.requireNonNull(response.body()).getData();
                    LanguageModel lang = new LanguageModel();
                    lang.setId(-1);
                    lang.setLanguageName("Default");
                    lang.setType("User");
                    lang.setStatus(1);
                    lang.setJsonString("");
                    listData.add(0, lang);

                    LanguageAdapter langItem = new LanguageAdapter(StartUpLanguageActivity.this, listData);
                    rvLanguage.setLayoutManager(new LinearLayoutManager(StartUpLanguageActivity.this));
                    rvLanguage.setAdapter(langItem);
                    if (response.body().getData().isEmpty()) {
                        rvLanguage.setVisibility(View.GONE);
                        lytNoData.setVisibility(View.VISIBLE);
                    } else {
                        rvLanguage.setVisibility(View.VISIBLE);
                        lytNoData.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<AllUserLanguageResponseJson> call, @NonNull Throwable t) {
                //Log.d("CHECKLANGUAGE", "error");
            }
        });
    }
}
