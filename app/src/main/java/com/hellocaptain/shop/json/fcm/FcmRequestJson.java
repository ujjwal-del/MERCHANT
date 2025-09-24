package com.hellocaptain.shop.json.fcm;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FcmRequestJson {

    @SerializedName("fcm_json")
    @Expose
    private String fcmJson;

    public String getFcmJson() {
        return fcmJson;
    }

    public void setFcmJson(String fcmJson) {
        this.fcmJson = fcmJson;
    }
}
