package com.hellocaptain.shop.activity;

import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;


import com.hellocaptain.shop.R;
import com.hellocaptain.shop.json.LoginRequestJson;
import com.hellocaptain.shop.json.LoginResponseJson;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ForgotPassActivity extends AppCompatActivity {

    ImageView backbtn;
    Button submit;
    TextView email, notiftext;
    RelativeLayout rlnotif, rlprogress;
    String disableback;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_lupapassword);

        backbtn = findViewById(R.id.back_btn_verify);
        submit = findViewById(R.id.buttonconfirm);
        email = findViewById(R.id.email);
        notiftext = findViewById(R.id.textnotif2);
        rlnotif = findViewById(R.id.rlnotif2);
        rlprogress = findViewById(R.id.rlprogress);

        disableback = "false";

        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();

            }
        });

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (email.getText().toString().isEmpty()) {
                    notif("emailempty",getString(R.string.emailempty));
                } else {
                    get();
                }

            }
        });

        setLanguage();
    }

    public void setLanguage() {
        Language lang = Language.getInstance(this);

        // Find elements with @string for text
        EditText email = findViewById(R.id.email);
        email.setHint(lang.get("email", getString(R.string.email)));

        Button buttonConfirm = findViewById(R.id.buttonconfirm);
        buttonConfirm.setText(lang.get("confirm", getString(R.string.confirm)));
    }

    private void get() {
        progressshow();
        LoginRequestJson request = new LoginRequestJson();
        request.setEmail(email.getText().toString());

        MerchantService service = ServiceGenerator.createService(MerchantService.class, request.getEmail(), "12345");
        service.forgot(request).enqueue(new Callback<LoginResponseJson>() {
            @Override
            public void onResponse(Call<LoginResponseJson> call, Response<LoginResponseJson> response) {
                progresshide();
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("found")) {
                        notif("email_send",getString(R.string.email_send));

                    } else {
                        notif("phoneemailwrong", getString(R.string.phoneemailwrong));
                    }
                }
            }

            @Override
            public void onFailure(Call<LoginResponseJson> call, Throwable t) {
                progresshide();
                t.printStackTrace();
                notif("error",getString(R.string.error));
            }
        });
    }

    public void progressshow() {
        rlprogress.setVisibility(View.VISIBLE);
        disableback = "true";
    }

    public void progresshide() {
        rlprogress.setVisibility(View.GONE);
        disableback = "false";
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (!disableback.equals("true")) {
            finish();
        }
    }

    public void notif(String key, String defaultText) {
        Language lang = Language.getInstance(this);
        rlnotif.setVisibility(View.VISIBLE);
        notiftext.setText(lang.get(key, defaultText));

        if (key.isEmpty())
            notiftext.setText(lang.translate(defaultText));
        else
            notiftext.setText(lang.get(key,defaultText));

        new Handler().postDelayed(new Runnable() {
            public void run() {
                rlnotif.setVisibility(View.GONE);
            }
        }, 3000);
    }


}
