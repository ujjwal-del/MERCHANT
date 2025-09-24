package com.hellocaptain.shop.constants;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.installations.FirebaseInstallations;
import com.google.firebase.installations.InstallationTokenResult;
import com.google.firebase.messaging.FirebaseMessaging;
import com.paypal.checkout.PayPalCheckout;
import com.paypal.checkout.config.CheckoutConfig;
import com.paypal.checkout.config.Environment;
import com.paypal.checkout.createorder.CurrencyCode;
import com.paypal.checkout.createorder.UserAction;
import com.hellocaptain.shop.models.FirebaseToken;
import com.hellocaptain.shop.models.User;

import androidx.multidex.MultiDex;
import io.realm.Realm;
import io.realm.RealmConfiguration;



public class BaseApp extends Application {

    private static final String YOUR_CLIENT_ID ="ASbNd5clFPPKdK6lxARw5ORl2-mTYDDHvhRG-sHYZnrPs5ejORmJc-9v07VhXOSh2q3Y7ePz61qK7tzc" ;

    private static final int SCHEMA_VERSION = 0;

    private User loginUser;

    private Realm realmInstance;

    public static BaseApp getInstance(Context context) {
        return (BaseApp) context.getApplicationContext();
    }

    @Override
    public void onCreate() {
        super.onCreate();

        Realm.init(this);

        RealmConfiguration config = new RealmConfiguration.Builder()
                .schemaVersion(SCHEMA_VERSION)
                .deleteRealmIfMigrationNeeded()
                .build();
        FirebaseToken firebaseToken = new FirebaseToken(null);
        FirebaseInstallations firebaseInstallations = FirebaseInstallations.getInstance();
        firebaseInstallations.getToken(true).addOnSuccessListener(new OnSuccessListener<InstallationTokenResult>() {
            @Override
            public void onSuccess(InstallationTokenResult installationTokenResult) {
                String token = installationTokenResult.getToken();
                firebaseToken.setTokenId(token);
                Log.d("CHECKFCMtoken 1", token);
            }
        });
        FirebaseMessaging.getInstance().subscribeToTopic("ouride");
        FirebaseMessaging.getInstance().subscribeToTopic("mitra");
        Realm.setDefaultConfiguration(config);

        realmInstance = Realm.getDefaultInstance();
        realmInstance.beginTransaction();
        realmInstance.delete(FirebaseToken.class);
        realmInstance.copyToRealm(firebaseToken);
        realmInstance.commitTransaction();
        start();

        configurePaypal();
    }

    private void configurePaypal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PayPalCheckout.setConfig(new CheckoutConfig(
                    this,
                    YOUR_CLIENT_ID,
                    Environment.SANDBOX,
                    CurrencyCode.USD ,
                    UserAction.PAY_NOW ,
                    "com.hellocaptain.shop://paypalpay"
            ));
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    public User getLoginUser() {
        return loginUser;
    }

    public void setLoginUser(User loginUser) {
        this.loginUser = loginUser;
    }

    public final Realm getRealmInstance() {
        return realmInstance;
    }

    private void start() {
        Realm realm = getRealmInstance();
        User user = realm.where(User.class).findFirst();
        if (user != null) {
            setLoginUser(user);
        }
    }







}
