package com.hellocaptain.shop.json;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.hellocaptain.shop.models.LanguageModel;

import java.util.ArrayList;
import java.util.List;

public class AllUserLanguageResponseJson {

    @Expose
    @SerializedName("data")
    private List<LanguageModel> data = new ArrayList<>();

    public List<LanguageModel> getData() {
        return data;
    }

    public void setData(List<LanguageModel> data) {
        this.data = data;
    }
}
