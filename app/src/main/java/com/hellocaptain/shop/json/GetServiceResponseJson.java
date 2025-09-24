package com.hellocaptain.shop.json;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.hellocaptain.shop.models.CategoryModel;
import com.hellocaptain.shop.models.ServiceModel;

import java.util.ArrayList;
import java.util.List;



public class GetServiceResponseJson {

    @Expose
    @SerializedName("service")
    private List<ServiceModel> service = new ArrayList<>();

    @Expose
    @SerializedName("category")
    private List<CategoryModel> category = new ArrayList<>();

    public List<ServiceModel> getData() {
        return service;
    }

    public void setData(List<ServiceModel> service) {
        this.service = service;
    }

    public List<CategoryModel> getKategori() {
        return category;
    }

    public void setKategori(List<CategoryModel> category) {
        this.category = category;
    }



}
