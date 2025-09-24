package com.hellocaptain.shop.activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.json.ResponseJson;
import com.hellocaptain.shop.json.StripeRequestJson;
import com.hellocaptain.shop.json.fcm.FCMMessage;
import com.hellocaptain.shop.models.Notif;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.SettingPreference;
import com.hellocaptain.shop.utils.api.FCMHelper;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;
import com.stripe.android.ApiResultCallback;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.PaymentIntentResult;
import com.stripe.android.Stripe;
import com.stripe.android.model.ConfirmPaymentIntentParams;
import com.stripe.android.model.PaymentIntent;
import com.stripe.android.model.PaymentMethodCreateParams;
import com.stripe.android.view.CardInputWidget;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StripePaymentActivity extends AppCompatActivity {
    private Button mSubmitBt;
    private CardInputWidget cardInputWidget;
    private Stripe stripe;
    private String price;
    RelativeLayout rlnotif, rlprogress;
    TextView notif;
    ImageView back_btn;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_stripe_payment);
        Intent i = getIntent();
        price = i.getStringExtra("price");
        initView();
        rlprogress.setVisibility(View.VISIBLE);
        startCheckout();
        getinitAction();
        setLanguage();
    }

    public void setLanguage() {

        Language lang = Language.getInstance(this);

        // Find Button with id submit_bt
        Button submitButton = findViewById(R.id.submit_bt);
        if (submitButton != null) {
            submitButton.setText(lang.get("process_payment", getString(R.string.process_payment)));
        }
    }

    private void getinitAction() {
        final User user = BaseApp.getInstance(this).getLoginUser();
        StripeRequestJson request = new StripeRequestJson();
        request.setUserid(user.getId());
        request.setPhone_number(user.getNoTelepon());
        request.setPrice(price);

        MerchantService service = ServiceGenerator.createService(MerchantService.class, user.getNoTelepon(), user.getPassword());
        service.intentstripe(request).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(@NonNull Call<ResponseJson> call, @NonNull Response<ResponseJson> response) {
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        rlprogress.setVisibility(View.GONE);
                        initAction(response.body().getData());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseJson> call, @NonNull Throwable t) {
                t.printStackTrace();
            }
        });
    }

    public void notif(String key, String defaultText) {
        Language lang = Language.getInstance(this);
        rlnotif.setVisibility(View.VISIBLE);
        notif.setText(lang.get(key, defaultText));

        if (key.isEmpty())
            notif.setText(lang.translate(defaultText));
        else
            notif.setText(lang.get(key,defaultText));

        new Handler().postDelayed(() -> rlnotif.setVisibility(View.GONE), 3000);
    }

    private void initAction(String client) {
        mSubmitBt.setOnClickListener((View view) -> {
            PaymentMethodCreateParams.Card card = cardInputWidget.getPaymentMethodCard();
            if (card == null) {
                notif("check_carddata",getString(R.string.check_carddata));
                return;
            }
            rlprogress.setVisibility(View.VISIBLE);
            PaymentMethodCreateParams params = cardInputWidget.getPaymentMethodCreateParams();
            if (params != null) {
                ConfirmPaymentIntentParams confirmParams = ConfirmPaymentIntentParams.createWithPaymentMethodCreateParams(params, client);
                final Context context = getApplicationContext();
                stripe = new Stripe(
                        context,
                        PaymentConfiguration.getInstance(context).getPublishableKey()
                );
                stripe.confirmPayment(this, confirmParams);
            }
        });
    }

    private void initView() {
        mSubmitBt = findViewById(R.id.submit_bt);
        cardInputWidget = findViewById(R.id.card_iw);
        notif = findViewById(R.id.textnotif);
        rlnotif = findViewById(R.id.rlnotif);
        rlprogress = findViewById(R.id.rlprogress);
        back_btn = findViewById(R.id.back_btn);

        back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void startCheckout() {
        SettingPreference sp = new SettingPreference(this);
        PaymentConfiguration.init(
                getApplicationContext(),
                sp.getSetting()[15]
        );
        stripe = new Stripe(
                getApplicationContext(),
                Objects.requireNonNull(sp.getSetting()[15]
                ));
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        stripe.onPaymentResult(requestCode, data, new PaymentResultCallback(this));
    }

    private class PaymentResultCallback implements ApiResultCallback<PaymentIntentResult> {
        @NonNull
        private final WeakReference<StripePaymentActivity> activityRef;

        PaymentResultCallback(@NonNull StripePaymentActivity activity) {
            activityRef = new WeakReference<>(activity);
        }

        @Override
        public void onSuccess(@NonNull PaymentIntentResult result) {
            final StripePaymentActivity activity = activityRef.get();
            if (activity == null) {
                return;
            }

            PaymentIntent paymentIntent = result.getIntent();
            PaymentIntent.Status status = paymentIntent.getStatus();
            if (status == PaymentIntent.Status.Succeeded) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String data = gson.toJson(paymentIntent);
                try {
                    JSONObject respone = new JSONObject(data);
                    success(respone.get("id").toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }


            } else if (status == PaymentIntent.Status.RequiresPaymentMethod) {
                rlprogress.setVisibility(View.GONE);
                notif("payment_failed",getString(R.string.payment_failed));
            }
        }

        @Override
        public void onError(@NonNull Exception e) {
            final StripePaymentActivity activity = activityRef.get();
            if (activity == null) {
                return;
            }
            rlprogress.setVisibility(View.GONE);
            notif("", getString(R.string.error) + e.getMessage());
        }
    }

    private void success(String id) {
        final User user = BaseApp.getInstance(this).getLoginUser();
        StripeRequestJson request = new StripeRequestJson();
        request.setUserid(user.getId());
        request.setPhone_number(user.getNoTelepon());
        request.setId(id);
        request.setName(user.getNamamitra());

        MerchantService service = ServiceGenerator.createService(MerchantService.class, user.getNoTelepon(), user.getPassword());
        service.actionstripe(request).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(@NonNull Call<ResponseJson> call, @NonNull Response<ResponseJson> response) {
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        Intent intent = new Intent(StripePaymentActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                        Notif notif = new Notif();
                        notif.title = getString(R.string.topup);
                        notif.message = getString(R.string.topup_success);
                        sendNotif(user.getToken_merchant(), notif);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseJson> call, @NonNull Throwable t) {
                t.printStackTrace();
            }
        });
    }

    private void sendNotif(final String regIDTujuan, final Notif notif) {

        final FCMMessage message = new FCMMessage();
        message.setTo(regIDTujuan);
        message.setData(notif);

        FCMHelper.sendMessage(this, message).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(@NonNull Call<ResponseJson> call, @NonNull Response<ResponseJson> response) {

            }

            @Override
            public void onFailure(@NonNull Call<ResponseJson> call, @NonNull Throwable t) {
                Log.e("FCM", "error");
            }
        });
    }


}
