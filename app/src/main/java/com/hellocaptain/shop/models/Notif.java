package com.hellocaptain.shop.models;

import java.io.Serializable;

import static com.hellocaptain.shop.json.fcm.FCMType.OTHER;


public class Notif implements Serializable{
    public String type = OTHER;
    public String title;
    public String message;
}
