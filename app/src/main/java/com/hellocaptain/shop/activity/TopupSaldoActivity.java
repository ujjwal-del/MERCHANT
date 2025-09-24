package com.hellocaptain.shop.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.flutterwave.raveandroid.RavePayActivity;
import com.flutterwave.raveandroid.RaveUiManager;
import com.flutterwave.raveandroid.rave_java_commons.RaveConstants;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.paypal.checkout.PayPalCheckout;
import com.paypal.checkout.approve.Approval;
import com.paypal.checkout.approve.OnApprove;
import com.paypal.checkout.cancel.OnCancel;
import com.paypal.checkout.createorder.CreateOrder;
import com.paypal.checkout.createorder.CreateOrderActions;
import com.paypal.checkout.createorder.CurrencyCode;
import com.paypal.checkout.createorder.OrderIntent;
import com.paypal.checkout.createorder.UserAction;
import com.paypal.checkout.error.ErrorInfo;
import com.paypal.checkout.error.OnError;
import com.paypal.checkout.order.Amount;
import com.paypal.checkout.order.AppContext;
import com.paypal.checkout.order.CaptureOrderResult;
import com.paypal.checkout.order.OnCaptureComplete;
import com.paypal.checkout.order.OrderRequest;
import com.paypal.checkout.order.PurchaseUnit;
import com.paypal.checkout.paymentbutton.PaymentButtonContainer;
import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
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

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class TopupSaldoActivity extends AppCompatActivity implements PaymentResultWithDataListener {
    PaymentButtonContainer paymentButtonContainer;
    EditText nominal;
    ImageView text1, text2, text3, text4;
    RelativeLayout rlnotif, rlprogress;
    TextView textnotif;
    String disableback;
    LinearLayout banktransfer, creditcard, paypal, payumoney,
            flutterwave, razorPay;
    SettingPreference sp;
    ImageView backBtn;
    boolean debug;
    double Amount = 0;
    private String paymentAmount;

    public static String hashCal(String str) {
        byte[] hashseq = str.getBytes();
        StringBuilder hexString = new StringBuilder();
        try {
            MessageDigest algorithm = MessageDigest.getInstance("SHA-512");
            algorithm.reset();
            algorithm.update(hashseq);
            byte[] messageDigest = algorithm.digest();
            for (byte aMessageDigest : messageDigest) {
                String hex = Integer.toHexString(0xFF & aMessageDigest);
                if (hex.length() == 1) {
                    hexString.append("0");
                }
                hexString.append(hex);
            }
        } catch (NoSuchAlgorithmException ignored) {
        }
        return hexString.toString();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_topup);
        sp = new SettingPreference(this);


        nominal = findViewById(R.id.balance);
        text1 = findViewById(R.id.text1);
        text2 = findViewById(R.id.text2);
        text3 = findViewById(R.id.text3);
        text4 = findViewById(R.id.text4);
        rlnotif = findViewById(R.id.rlnotif);
        textnotif = findViewById(R.id.textnotif);
        rlprogress = findViewById(R.id.rlprogress);
        backBtn = findViewById(R.id.back_btn);
        banktransfer = findViewById(R.id.banktransfer);
        creditcard = findViewById(R.id.creditcard);
        paypal = findViewById(R.id.paypal);
        payumoney = findViewById(R.id.payumoney);
        flutterwave = findViewById(R.id.flutterWave);
        razorPay = findViewById(R.id.razorPay);

        paymentButtonContainer = findViewById(R.id.payment_button_container);


        nominal.addTextChangedListener(Utility.currencyTW(nominal, this));

        banktransfer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!nominal.getText().toString().isEmpty()) {
                    Intent i = new Intent(TopupSaldoActivity.this, WithdrawActivity.class);
                    i.putExtra("type", "topup");
                    if (sp.getSetting()[16].equals("2")) {
                        i.putExtra("nominal", convertAngka(nominal.getText().toString()));
                    } else {
                        i.putExtra("nominal", convertAngka(nominal.getText().toString() + ".00"));
                    }
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                } else {
                    notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                }
            }
        });

        if (sp.getSetting()[6].equals("1")) {
            paypal.setVisibility(View.VISIBLE);
        } else {
            paypal.setVisibility(View.GONE);
        }

        if (sp.getSetting()[7].equals("1")) {
            creditcard.setVisibility(View.VISIBLE);
        } else {
            creditcard.setVisibility(View.GONE);
        }

        paypal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!nominal.getText().toString().isEmpty()) {
                    startPaypalCheckout();
                } else {
                    notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                }
            }
        });

        flutterwave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!nominal.getText().toString().isEmpty()) {
                    launchFlutterWaveFlow();
                } else {
                    notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                }
            }
        });
        razorPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!nominal.getText().toString().isEmpty()) {
                    launchRazorPayFlow();
                } else {
                    notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                }
            }
        });

        creditcard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!nominal.getText().toString().isEmpty()) {
                    if (sp.getSetting()[16].equals("2")) {
                        paymentAmount = nominal.getText().toString();
                    } else {
                        paymentAmount = nominal.getText().toString() + ".00";
                    }
                    Intent i = new Intent(TopupSaldoActivity.this, StripePaymentActivity.class);
                    i.putExtra("price", convertAngka(paymentAmount.replace(sp.getSetting()[0], "")));
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                } else {
                    notif("empty_amount_toast",getString(R.string.empty_amount_toast));
                }
            }
        });

        text1.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if (sp.getSetting()[16].equals("2")) {
                    nominal.setText("1000");
                } else {
                    nominal.setText("10");
                }
            }
        });

        text2.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if (sp.getSetting()[16].equals("2")) {
                    nominal.setText("2000");
                } else {
                    nominal.setText("20");
                }
            }
        });

        text3.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if (sp.getSetting()[16].equals("2")) {
                    nominal.setText("5000");
                } else {
                    nominal.setText("50");
                }
            }
        });

        text4.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                if (sp.getSetting()[16].equals("2")) {
                    nominal.setText("10000");
                } else {
                    nominal.setText("100");
                }
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        disableback = "false";

        setUpPayPalButton();

        setLanguage();
    }

    public void setLanguage() {

        Language lang = Language.getInstance(this);

        TextView topup = findViewById(R.id.topup);
        topup.setText(lang.get("topup", getString(R.string.topup)));

        TextView amountField = findViewById(R.id.amount_field);
        amountField.setText(lang.get("amount_field", getString(R.string.amount_field)));

        TextView paymentMethod = findViewById(R.id.payment_method);
        paymentMethod.setText(lang.get("payment_method", getString(R.string.payment_method)));

        TextView textStripe = findViewById(R.id.textstripe);
        textStripe.setText(lang.get("credit_card", getString(R.string.credit_card)));

        TextView ketStripe = findViewById(R.id.ketstripe);
        ketStripe.setText(lang.get("cc_desc", getString(R.string.cc_desc)));

        EditText balance = findViewById(R.id.balance);
        balance.setHint(lang.get("balance", getString(R.string.balance)));

        TextView textBankTransfer = findViewById(R.id.text);
        textBankTransfer.setText(lang.get("bank_transfer", getString(R.string.bank_transfer)));

        TextView ketBankTransfer = findViewById(R.id.ket);
        ketBankTransfer.setText(lang.get("transferbank_desc", getString(R.string.transferbank_desc)));

        TextView textPaypal = findViewById(R.id.textpaypal);
        textPaypal.setText(lang.get("paypal", getString(R.string.paypal)));

        TextView ketPaypal = findViewById(R.id.ketpaypal);
        ketPaypal.setText(lang.get("paypal_desc", getString(R.string.paypal_desc)));

        TextView textFwave = findViewById(R.id.textFwave);
//        textFwave.setText(lang.get("flutterwave", getString(R.string.flutterwave)));

        TextView ketFwave = findViewById(R.id.ketFwave);
//        ketFwave.setText(lang.get("top_up_with_flutterwave", getString(R.string.top_up_with_flutterwave)));

        TextView textRazor = findViewById(R.id.textRazor);
        textRazor.setText(lang.get("razor_pay", getString(R.string.razor_pay)));

        TextView ketRazor = findViewById(R.id.ketRazor);
        ketRazor.setText(lang.get("top_up_with_razor_pay", getString(R.string.top_up_with_razor_pay)));

        TextView textpayumoney = findViewById(R.id.textpayumoney);
        textpayumoney.setText(lang.get("payumoney", getString(R.string.payumoney)));

        TextView ketpayu = findViewById(R.id.ketpayu);
        ketpayu.setText(lang.get("recharge_with_payumoney", getString(R.string.recharge_with_payumoney)));
    }


    private void setUpPayPalButton() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            paymentButtonContainer.setup(
                    new CreateOrder() {
                        @Override
                        public void create(@NotNull CreateOrderActions createOrderActions) {
                            ArrayList<PurchaseUnit> purchaseUnits = new ArrayList<>();
                            purchaseUnits.add(
                                    new PurchaseUnit.Builder()
                                            .amount(
                                                    new Amount.Builder()
                                                            .currencyCode(CurrencyCode.USD)
                                                            .value("0.00")
                                                            .build()
                                            )
                                            .build()
                            );
                            OrderRequest order = new OrderRequest(
                                    OrderIntent.CAPTURE,
                                    new AppContext.Builder()
                                            .userAction(UserAction.PAY_NOW)
                                            .build(),
                                    purchaseUnits
                            );
                            createOrderActions.create(order, (CreateOrderActions.OnOrderCreated) null);
                        }
                    },
                    new OnApprove() {
                        @Override
                        public void onApprove(@NotNull Approval approval) {
                            approval.getOrderActions().capture(new OnCaptureComplete() {
                                @Override
                                public void onCaptureComplete(@NotNull CaptureOrderResult result) {
                                    Log.i("CaptureOrder", String.format("CaptureOrderResult: %s", result));
                                    Toast.makeText(TopupSaldoActivity.this, "Transaction Completed Successfully ✔", Toast.LENGTH_SHORT).show();
                                    submit("paypal");


                                }
                            });
                        }
                    }, null, new OnCancel() {
                        @Override
                        public void onCancel() {
                            Log.d("OnCancel", "Buyer cancelled the PayPal experience.");
                            Toast.makeText(TopupSaldoActivity.this, "Top Up has been cancelled", Toast.LENGTH_SHORT).show();
                        }
                    },
                    new OnError() {
                        @Override
                        public void onError(@NotNull ErrorInfo errorInfo) {
                            Log.d("OnError", String.format("Error: %s", errorInfo));
                            Toast.makeText(TopupSaldoActivity.this, "Check your Internet connection \uD83D\uDE14", Toast.LENGTH_SHORT).show();

                        }
                    }

            );
        }


    }

    public void notif(String key, String defaultText) {
        Language lang = Language.getInstance(this);
        rlnotif.setVisibility(View.VISIBLE);
        textnotif.setText(lang.get(key,defaultText));

        if (key.isEmpty())
            textnotif.setText(lang.translate(defaultText));
        else
            textnotif.setText(lang.get(key,defaultText));

        new Handler().postDelayed(new Runnable() {
            public void run() {
                rlnotif.setVisibility(View.GONE);
            }
        }, 3000);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (!disableback.equals("true")) {
            finish();
        }
    }

    public String convertAngka(String value) {
        return (((((value + "")
                .replaceAll(sp.getSetting()[0], ""))
                .replaceAll(" ", ""))
                .replaceAll(",", ""))
                .replaceAll("[$.]", ""));
    }

    public String convertAngkaFlutterWave(String value) {
        return (((((value + "")
                .replaceAll(sp.getSetting()[0], ""))
                .replaceAll(" ", ""))));
    }

    private void startPaypalCheckout() {

        if (sp.getSetting()[16].equals("2")) {
            Amount = Double.parseDouble(convertAngka(nominal.getText().toString().replace(sp.getSetting()[0], "")));
        } else {
            Amount = Double.parseDouble(convertAngka(nominal.getText().toString().replace(sp.getSetting()[0], "")) + "00");
        }
        DecimalFormat formatter = new DecimalFormat("#,############,##");
        paymentAmount = formatter.format(Amount).replaceAll(",", ".");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PayPalCheckout.startCheckout(
                    createOrderActions -> {
                        ArrayList purchaseUnits = new ArrayList<>();
                        purchaseUnits.add(
                                new PurchaseUnit.Builder()
                                        .amount(
                                                new Amount.Builder()
                                                        .currencyCode(CurrencyCode.USD)
                                                        .value(paymentAmount)
                                                        .build()
                                        )
                                        .build()
                        );
                        OrderRequest order = new OrderRequest(
                                OrderIntent.CAPTURE,
                                new AppContext.Builder()
                                        .userAction(UserAction.PAY_NOW)
                                        .build(),
                                purchaseUnits
                        );
                        createOrderActions.create(order, orderId -> {
                        });
                    }
            );
        }
    }


    public static String createKhaltiOrder(String id, int amount) throws IOException {
        String url = "https://app.hellocaptain.in/api/partnerapi/createkhaltiorder";
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();

        try {
            // Set request method to POST
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setDoOutput(true);

            // Create the JSON payload
            JsonObject jsonInputString = new JsonObject();
            jsonInputString.addProperty("id", id);
            jsonInputString.addProperty("amount", amount);

            // Send the JSON data
            try (OutputStream os = con.getOutputStream()) {
                byte[] input = jsonInputString.toString().getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // Read the response
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                String responseLine = null;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
            }

            // Parse the JSON response to extract the payment_url
            JsonParser parser = new JsonParser();
            JsonObject jsonResponse = parser.parse(response.toString()).getAsJsonObject();
            if (jsonResponse.get("code").getAsInt() == 200 && jsonResponse.has("payment_url")) {
                return jsonResponse.get("payment_url").getAsString();
            } else {
                System.out.println("Error: " + jsonResponse.get("message").getAsString());
                return null;
            }

        } finally {
            con.disconnect();
        }
    }


    private void launchFlutterWaveFlow() {

        final User user = BaseApp.getInstance(this).getLoginUser();

        final String lk=user.getId();

        Thread th= new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String urlp=   createKhaltiOrder(lk, Integer.parseInt( nominal.getText().toString().replaceAll("[^\\d]", "")));


                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {


                            Log.e("xxxx",urlp);
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(urlp));
                            startActivity(browserIntent);


//
//                            CustomTabsIntent.Builder builder = new CustomTabsIntent.Builder();
//
//                            // Create a dummy PendingIntent with FLAG_IMMUTABLE
//                            Intent dummyIntent = new Intent(TopupSaldoActivity.this, TopupSaldoActivity.class);
//                            PendingIntent pendingIntent = null;
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                                pendingIntent = PendingIntent.getActivity(TopupSaldoActivity.this, 0, dummyIntent, PendingIntent.FLAG_IMMUTABLE);
//                            } else {
//                                pendingIntent = PendingIntent.getActivity(TopupSaldoActivity.this, 0, dummyIntent, PendingIntent.FLAG_IMMUTABLE);
//                            }
//
//                            // Add an action button with the dummy PendingIntent (you can set null for the icon and label)
//                            builder.
//                            CustomTabsIntent customTabsIntent = builder.build();
//                            customTabsIntent.launchUrl(TopupSaldoActivity.this, Uri.parse(urlp));


                        }
                    });
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }


            }
        });

        th.start();




//        final User user = BaseApp.getInstance(this).getLoginUser();
//        String txnRef = "REF-" + System.currentTimeMillis();
//        double amount;
//        if (sp.getSetting()[16].equals("2")) {
//            amount = Double.parseDouble(convertAngkaFlutterWave(nominal.getText().toString().replace(sp.getSetting()[0], "")));
//        } else {
//            amount = Double.parseDouble(convertAngkaFlutterWave(nominal.getText().toString().replace(sp.getSetting()[0], "")) + "00");
//        }
//        new RaveUiManager(this)
//                .setAmount(amount)
//                //.setCurrency(sp.getSetting()[0])
//                .setCurrency("USD")
//                .acceptBankTransferPayments(true)
//                .setEmail(user.getEmail())
//                .setfName(user.getNamamerchant())
//                //.setPublicKey(sp.getSetting()[17])
//                .setPublicKey("FLWPUBK_TEST-d7894930bc41e602861661fda7056b8b-X")
//                .setEncryptionKey("FLWSECK_TEST753863896f86")
//                .setTxRef(txnRef)
//                .setNarration("Topup for multi-service")
//                .setPhoneNumber(user.getPhone())
//                .acceptAccountPayments(true)
//                .acceptCardPayments(true)
//                .initialize();
    }

    private void launchRazorPayFlow() {
        final User user = BaseApp.getInstance(this).getLoginUser();
        Checkout.preload(getApplicationContext());
        final Checkout checkout = new Checkout();
        checkout.setKeyID(sp.getSetting()[21]);
        double amount;
        if (sp.getSetting()[16].equals("2")) {
            amount = Double.parseDouble(convertAngka(nominal.getText().toString().replace(sp.getSetting()[0], "")));
        } else {
            amount = Double.parseDouble(convertAngka(nominal.getText().toString().replace(sp.getSetting()[0], "")) + "00");
        }
        try {
            JSONObject options = new JSONObject();
            options.put("name", getString(R.string.app_name));
            options.put("description", "Multi service top up");
            options.put("send_sms_hash", true);
            options.put("amount", amount);
            JSONObject prefill = new JSONObject();
            prefill.put("email", user.getEmail());
            prefill.put("contact", user.getPhone());
            options.put("prefill", prefill);
            checkout.open(this, options);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error in payment " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPaymentSuccess(String s, PaymentData paymentData) {
        try {
            submit("razorpay");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPaymentError(int i, String s, PaymentData paymentData) {
        try {
            Toast.makeText(this, "payment failed: " + paymentData.getData(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RaveConstants.RAVE_REQUEST_CODE && data != null) {
            String message = data.getStringExtra("response");
            Timber.tag("TAG").d("onActivityResult: success %s", message);
            if (resultCode == RavePayActivity.RESULT_SUCCESS) {
                submit("flutterwave");
                Toast.makeText(TopupSaldoActivity.this, "Transaction Completed Successfully ✔", Toast.LENGTH_SHORT).show();

            } else if (resultCode == RavePayActivity.RESULT_ERROR) {
                Timber.tag("TAG").d("onActivityResult: error %s", message);
            } else if (resultCode == RavePayActivity.RESULT_CANCELLED) {
                Toast.makeText(this, "top up cancelled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void submit(String type) {
        progressshow();
        paymentAmount = nominal.getText().toString();
        final User user = BaseApp.getInstance(this).getLoginUser();
        WithdrawRequestJson request = new WithdrawRequestJson();
        request.setId(user.getId());
        request.setBank(type);
        request.setName(user.getNamamitra());
        request.setAmount(convertAngka(paymentAmount.replace(sp.getSetting()[0], "")));
        request.setCard("1234");
        request.setNotelepon(user.getNoTelepon());
        request.setEmail(user.getEmail());

        MerchantService service = ServiceGenerator.createService(MerchantService.class, user.getNoTelepon(), user.getPassword());
        service.topuppaypal(request).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(Call<ResponseJson> call, Response<ResponseJson> response) {
                progresshide();
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        Intent i = new Intent(TopupSaldoActivity.this, MainActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(i);

                        Notif notif = new Notif();
                        notif.title = getString(R.string.topup);
                        notif.message = getString(R.string.topup_success);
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

            }

            @Override
            public void onFailure(@NonNull Call<ResponseJson> call, @NonNull Throwable t) {
                Log.e("FCM", "error");
            }
        });
    }
}
