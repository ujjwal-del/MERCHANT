package com.hellocaptain.shop.activity;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;


import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.json.ChangePassRequestJson;
import com.hellocaptain.shop.json.LoginResponseJson;
import com.hellocaptain.shop.models.FirebaseToken;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import io.realm.Realm;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ChangepassActivity extends AppCompatActivity {

    ImageView backbtn;
    Button submit;
    EditText pass, passbaru;
    TextView notiftext;
    RelativeLayout rlnotif, rlprogress;
    String disableback;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_changepassword);

        backbtn = findViewById(R.id.back_btn_verify);
        submit = findViewById(R.id.buttonconfirm);
        pass = findViewById(R.id.password);
        passbaru = findViewById(R.id.newpassword);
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
                if (pass.getText().toString().isEmpty()) {
                    notif("empty_oldpass_toast",getString(R.string.empty_oldpass_toast));
                } else if (passbaru.getText().toString().isEmpty()) {
                    notif("empty_newpass_toast",getString(R.string.empty_newpass_toast));
                } else {
                    get();
                }

            }
        });

        setLanguage();
    }

    public void setLanguage() {
        Language lang = Language.getInstance(this);

        // Find TextViews with string references
        TextView passwordHint = findViewById(R.id.password);
        passwordHint.setHint(lang.get("old_pass_hint", getString(R.string.old_pass_hint)));

        TextView newPasswordHint = findViewById(R.id.newpassword);
        newPasswordHint.setHint(lang.get("new_pass_hint", getString(R.string.new_pass_hint)));

        // Find Button with string reference
        Button confirmButton = findViewById(R.id.buttonconfirm);
        confirmButton.setText(lang.get("confirm", getString(R.string.confirm)));
    }

    private void get() {
        progressshow();
        ChangePassRequestJson request = new ChangePassRequestJson();
        User loginuser = BaseApp.getInstance(ChangepassActivity.this).getLoginUser();
        request.setNotelepon(loginuser.getNoTelepon());
        request.setPassword(pass.getText().toString());
        request.setNewPassword(passbaru.getText().toString());

        MerchantService service = ServiceGenerator.createService(MerchantService.class, request.getNotelepon(), request.getPassword());
        service.changepass(request).enqueue(new Callback<LoginResponseJson>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponseJson> call,@NonNull Response<LoginResponseJson> response) {
                progresshide();
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("found")) {

                        User user = response.body().getData().get(0);
                        saveUser(user);
                        finish();


                    } else {
                        notif("",response.body().getMessage());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponseJson> call,@NonNull Throwable t) {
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
        notiftext.setText(lang.get(key,defaultText));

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

    private void saveUser(User user) {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        realm.delete(User.class);
        realm.copyToRealm(user);
        realm.commitTransaction();
        BaseApp.getInstance(ChangepassActivity.this).setLoginUser(user);
    }

    @SuppressWarnings("unused")
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void onMessageEvent(FirebaseToken response) {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        realm.delete(FirebaseToken.class);
        realm.copyToRealm(response);
        realm.commitTransaction();
    }


}
