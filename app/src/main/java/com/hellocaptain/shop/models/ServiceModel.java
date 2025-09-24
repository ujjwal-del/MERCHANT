package com.hellocaptain.shop.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;



public class ServiceModel extends RealmObject implements Serializable {

    @PrimaryKey
    @Expose
    @SerializedName("service_id")
    private int idFitur;

    @Expose
    @SerializedName("service")
    private String service;

    public int getIdFitur() {
        return idFitur;
    }

    public void setIdFitur(int idFitur) {
        this.idFitur = idFitur;
    }

    public String getFitur() {
        return service;
    }

    public void setFitur(String service) {
        this.service = service;
    }


}
