package com.hellocaptain.shop.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.item.BankItem;
import com.hellocaptain.shop.json.BankResponseJson;
import com.hellocaptain.shop.json.ResponseJson;
import com.hellocaptain.shop.json.WithdrawRequestJson;
import com.hellocaptain.shop.json.fcm.FCMMessage;
import com.hellocaptain.shop.models.Notif;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.SettingPreference;
import com.hellocaptain.shop.utils.Utility;
import com.hellocaptain.shop.utils.api.FCMHelper;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WithdrawActivity extends AppCompatActivity {

    EditText amount, bank, accnumber, nama;
    Button submit;
    TextView notif;
    ImageView backbtn, images;
    RelativeLayout rlnotif, rlprogress;
    String disableback, type, nominal;
    SettingPreference sp;
    RecyclerView petunjuk;
    LinearLayout llpentunjuk;
    BankItem bankItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_withdraw);
        disableback = "false";
        amount = findViewById(R.id.amount);
        bank = findViewById(R.id.bank);
        accnumber = findViewById(R.id.accnumber);
        backbtn = findViewById(R.id.back_btn);
        submit = findViewById(R.id.submit);
        rlnotif = findViewById(R.id.rlnotif);
        notif = findViewById(R.id.textnotif);
        rlprogress = findViewById(R.id.rlprogress);
        nama = findViewById(R.id.namanumber);
        images = findViewById(R.id.imagebackground);
        sp = new SettingPreference(this);
        llpentunjuk = findViewById(R.id.llpentunjuk);
        petunjuk = findViewById(R.id.petunjuk);
        sp = new SettingPreference(this);

        Intent intent = getIntent();
        type = intent.getStringExtra("type");

        if (Objects.equals(type, "topup")) {
            images.setImageResource(R.drawable.withdrawpament);
            images.setScaleType(ImageView.ScaleType.FIT_XY);
            nominal = intent.getStringExtra("nominal");

            Utility.currencyTXT(amount, Objects.requireNonNull(nominal), WithdrawActivity.this);
            petunjuk.setHasFixedSize(true);
            petunjuk.setNestedScrollingEnabled(false);
            petunjuk.setLayoutManager(new GridLayoutManager(this, 1));
            getpetunjuk();
        }

        amount.addTextChangedListener(Utility.currencyTW(amount, this));

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                User userLogin = BaseApp.getInstance(WithdrawActivity.this).getLoginUser();
                if (type.equals("withdraw")) {
                    if (amount.getText().toString().isEmpty()) {
                        notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                    } else if (Long.parseLong(amount.getText()
                            .toString()
                            .replace(".", "")
                            .replace(",", "")
                            .replace(sp.getSetting()[0], "")) > userLogin.getWalletSaldo()) {
                        notif("notenough_balance",getString(R.string.notenough_balance));
                    } else if (bank.getText().toString().isEmpty()) {
                        notif("empty_bank_toast",getString(R.string.empty_bank_toast));
                    } else if (accnumber.getText().toString().isEmpty()) {
                        notif("empty_accnumber_toast",getString(R.string.empty_accnumber_toast));
                    } else {
                        submit();
                    }
                } else {
                    if (amount.getText().toString().isEmpty()) {
                        notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                    } else if (bank.getText().toString().isEmpty()) {
                        notif("empty_bank_toast",getString(R.string.empty_bank_toast));
                    } else if (accnumber.getText().toString().isEmpty()) {
                        notif("empty_accnumber_toast",getString(R.string.empty_accnumber_toast));
                    } else {
                        submit();
                    }
                }
            }
        });

        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        setLanguage();
    }

    public void setLanguage() {

        Language lang = Language.getInstance(this);

        // EditTexts
        EditText amount = findViewById(R.id.amount);
        amount.setHint(lang.get("amount_hint", getString(R.string.amount_hint)));

        EditText bank = findViewById(R.id.bank);
        bank.setHint(lang.get("bank_hint", getString(R.string.bank_hint)));

        EditText namanumber = findViewById(R.id.namanumber);
        namanumber.setHint(lang.get("holdername_hint", getString(R.string.holdername_hint)));

        EditText accnumber = findViewById(R.id.accnumber);
        accnumber.setHint(lang.get("accnumber_hint", getString(R.string.accnumber_hint)));

        // TextViews
        TextView accountList = findViewById(R.id.account_list);
        if (accountList != null) {
            accountList.setText(lang.get("account_list", getString(R.string.account_list)));
        }

        // Buttons
        Button submit = findViewById(R.id.submit);
        submit.setText(lang.get("submit", getString(R.string.submit)));
    }

    private void submit() {
        progressshow();
        final User user = BaseApp.getInstance(this).getLoginUser();
        WithdrawRequestJson request = new WithdrawRequestJson();
        request.setId(user.getId());
        request.setBank(bank.getText().toString());
        request.setName(nama.getText().toString());
        if (sp.getSetting()[16].equals("2")) {
            request.setAmount(amount.getText().toString().replace(".", "").replace(sp.getSetting()[0], ""));
        } else {
            request.setAmount(amount.getText().toString().replace(".", "").replace(sp.getSetting()[0], "")+"00");
        }
        request.setCard(accnumber.getText().toString());
        request.setNotelepon(user.getNoTelepon());
        request.setEmail(user.getEmail());
        request.setType(type);

        MerchantService service = ServiceGenerator.createService(MerchantService.class, user.getNoTelepon(), user.getPassword());
        service.withdraw(request).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(Call<ResponseJson> call, Response<ResponseJson> response) {
                progresshide();
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        Intent intent = new Intent(WithdrawActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();

                        Notif notif = new Notif();
                        if (type.equals("withdraw")) {
                            notif.title = getString(R.string.withdraw);
                            notif.message = getString(R.string.withdraw_request_success);
                        } else {
                            notif.title = getString(R.string.topup);
                            notif.message = getString(R.string.topup_request_success);
                        }
                        sendNotif(user.getToken_merchant(), notif);

                    } else {
                        notif("error_checkagain",getString(R.string.error_checkagain));
                    }
                } else {
                    notif("error",getString(R.string.error));
                }
            }

            @Override
            public void onFailure(Call<ResponseJson> call, Throwable t) {
                progresshide();
                t.printStackTrace();
                notif("error",getString(R.string.error));
            }
        });
    }

    public void onBackPressed() {
        super.onBackPressed();
        if (!disableback.equals("true")) {
            finish();
        }
    }

    public void notif(String key, String defaultText) {
        Language lang = Language.getInstance(this);
        rlnotif.setVisibility(View.VISIBLE);
        notif.setText(lang.get(key,defaultText));

        if (key.isEmpty())
            notif.setText(lang.translate(defaultText));
        else
            notif.setText(lang.get(key,defaultText));

        new Handler().postDelayed(new Runnable() {
            public void run() {
                rlnotif.setVisibility(View.GONE);
            }
        }, 3000);
    }

    public void progressshow() {
        rlprogress.setVisibility(View.VISIBLE);
        disableback = "true";
    }

    public void progresshide() {
        rlprogress.setVisibility(View.GONE);
        disableback = "false";
    }


    private void sendNotif(final String regIDTujuan, final Notif notif) {

        final FCMMessage message = new FCMMessage();
        message.setTo(regIDTujuan);
        message.setData(notif);

        FCMHelper.sendMessage(this, message).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(@NonNull Call<ResponseJson> call, @NonNull Response<ResponseJson> response) {
                Log.d("FCM", response.body().getMessage());
            }

            @Override
            public void onFailure(@NonNull Call<ResponseJson> call, @NonNull Throwable t) {
                Log.e("FCM", "error");
            }
        });
    }

    private void getpetunjuk() {
        User user = BaseApp.getInstance(this).getLoginUser();
        WithdrawRequestJson request = new WithdrawRequestJson();

        MerchantService service = ServiceGenerator.createService(MerchantService.class, user.getNoTelepon(), user.getPassword());
        service.listbank(request).enqueue(new Callback<BankResponseJson>() {
            @Override
            public void onResponse(Call<BankResponseJson> call, Response<BankResponseJson> response) {
                if (response.isSuccessful()) {
                    llpentunjuk.setVisibility(View.VISIBLE);
                    bankItem = new BankItem(WithdrawActivity.this, Objects.requireNonNull(response.body()).getData(), R.layout.item_dev_bank);
                    petunjuk.setAdapter(bankItem);
                }
            }

            @Override
            public void onFailure(Call<BankResponseJson> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }


}
