/*
@Author: Khristian Geminiano
@Date: 12/11/2024
 */
package com.hellocaptain.shop.activity;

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
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import java.util.List;
import java.util.Objects;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LanguageActivity extends AppCompatActivity {

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        ImageView back_btn = findViewById(R.id.back_btn);
        back_btn.setOnClickListener(view -> finish());
        getLanguage();
    }

    private void getLanguage() {

        User loginUser = BaseApp.getInstance(this).getLoginUser();
        MerchantService userService = ServiceGenerator.createService(
                MerchantService.class, loginUser.getNoTelepon(), loginUser.getPassword());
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

                    LanguageAdapter langItem = new LanguageAdapter(LanguageActivity.this, listData);
                    rvLanguage.setLayoutManager(new LinearLayoutManager(LanguageActivity.this));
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
