package com.hellocaptain.shop.utils.api;


import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.json.ResponseJson;
import com.hellocaptain.shop.json.fcm.FCMMessage;
import com.hellocaptain.shop.json.fcm.FcmRequestJson;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.BooleanSerializerDeserializer;
import com.hellocaptain.shop.utils.Log;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import okhttp3.MediaType;
import retrofit2.Call;


public class FCMHelper {

    public static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");
    private static final String TAG = "FCMHelper";
    private static final BooleanSerializerDeserializer booleanSerializerDeserializer = new BooleanSerializerDeserializer();
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .serializeNulls()
            .registerTypeAdapter(Boolean.class, booleanSerializerDeserializer)
            .registerTypeAdapter(boolean.class, booleanSerializerDeserializer)
            .create();

    public static Call<ResponseJson> sendMessage(Context context, FCMMessage message) {

        User loginUser = BaseApp.getInstance(context).getLoginUser();

        String json = gson.toJson(message);
        Log.d("FCM", json);

        FcmRequestJson param = new FcmRequestJson();
        param.setFcmJson(json);

        MerchantService merchantService = ServiceGenerator.createService(
                MerchantService.class, loginUser.getNoTelepon(), loginUser.getPassword());
        return merchantService.sendFcm(param);
    }
}
