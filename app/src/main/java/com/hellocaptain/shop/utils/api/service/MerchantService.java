package com.hellocaptain.shop.utils.api.service;

import com.hellocaptain.shop.json.ActiveCatRequestJson;
import com.hellocaptain.shop.json.AddEditItemRequestJson;
import com.hellocaptain.shop.json.AddEditKategoriRequestJson;
import com.hellocaptain.shop.json.AllUserLanguageResponseJson;
import com.hellocaptain.shop.json.BankResponseJson;
import com.hellocaptain.shop.json.ChangePassRequestJson;
import com.hellocaptain.shop.json.DetailRequestJson;
import com.hellocaptain.shop.json.DetailTransResponseJson;
import com.hellocaptain.shop.json.EditMerchantRequestJson;
import com.hellocaptain.shop.json.EditProfileRequestJson;
import com.hellocaptain.shop.json.GetServiceResponseJson;
import com.hellocaptain.shop.json.GetOnRequestJson;
import com.hellocaptain.shop.json.HistoryRequestJson;
import com.hellocaptain.shop.json.HistoryResponseJson;
import com.hellocaptain.shop.json.HomeRequestJson;
import com.hellocaptain.shop.json.HomeResponseJson;
import com.hellocaptain.shop.json.ItemRequestJson;
import com.hellocaptain.shop.json.ItemResponseJson;
import com.hellocaptain.shop.json.CategoryRequestJson;
import com.hellocaptain.shop.json.CategoryResponseJson;
import com.hellocaptain.shop.json.LoginRequestJson;
import com.hellocaptain.shop.json.LoginResponseJson;
import com.hellocaptain.shop.json.PrivacyRequestJson;
import com.hellocaptain.shop.json.PrivacyResponseJson;
import com.hellocaptain.shop.json.RegisterRequestJson;
import com.hellocaptain.shop.json.RegisterResponseJson;
import com.hellocaptain.shop.json.ResponseJson;
import com.hellocaptain.shop.json.StripeRequestJson;
import com.hellocaptain.shop.json.TopupRequestJson;
import com.hellocaptain.shop.json.TopupResponseJson;
import com.hellocaptain.shop.json.WalletRequestJson;
import com.hellocaptain.shop.json.WalletResponseJson;
import com.hellocaptain.shop.json.WithdrawRequestJson;
import com.hellocaptain.shop.json.fcm.FcmRequestJson;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;



public interface MerchantService {

    @GET("partnerapi/kategorimerchant")
    Call<GetServiceResponseJson> getFitur();

    @POST("customerapi/list_bank")
    Call<BankResponseJson> listbank(@Body WithdrawRequestJson param);

    @POST("partnerapi/kategorimerchantbyfitur")
    Call<GetServiceResponseJson> getKategori(@Body HistoryRequestJson param);

    @POST("partnerapi/onoff")
    Call<ResponseJson> turnon(@Body GetOnRequestJson param);

    @POST("partnerapi/login")
    Call<LoginResponseJson> login(@Body LoginRequestJson param);

    @POST("partnerapi/register_merchant")
    Call<RegisterResponseJson> register(@Body RegisterRequestJson param);

    @POST("partnerapi/forgot")
    Call<LoginResponseJson> forgot(@Body LoginRequestJson param);

    @POST("customerapi/privacy")
    Call<PrivacyResponseJson> privacy(@Body PrivacyRequestJson param);

    @POST("partnerapi/edit_profile")
    Call<LoginResponseJson> editprofile(@Body EditProfileRequestJson param);

    @POST("partnerapi/edit_merchant")
    Call<LoginResponseJson> editmerchant(@Body EditMerchantRequestJson param);

    @POST("partnerapi/home")
    Call<HomeResponseJson> home(@Body HomeRequestJson param);

    @POST("partnerapi/history")
    Call<HistoryResponseJson> history(@Body HistoryRequestJson param);

    @POST("partnerapi/detail_transaksi")
    Call<DetailTransResponseJson> detailtrans(@Body DetailRequestJson param);

    @POST("partnerapi/category")
    Call<CategoryResponseJson> category(@Body CategoryRequestJson param);

    @POST("partnerapi/item")
    Call<ItemResponseJson> itemlist(@Body ItemRequestJson param);

    @POST("partnerapi/active_kategori")
    Call<ResponseJson> activekategori(@Body ActiveCatRequestJson param);

    @POST("partnerapi/active_item")
    Call<ResponseJson> activeitem(@Body ActiveCatRequestJson param);

    @POST("partnerapi/add_kategori")
    Call<ResponseJson> addkategori(@Body AddEditKategoriRequestJson param);

    @POST("partnerapi/edit_kategori")
    Call<ResponseJson> editkategori(@Body AddEditKategoriRequestJson param);

    @POST("partnerapi/delete_kategori")
    Call<ResponseJson> deletekategori(@Body AddEditKategoriRequestJson param);

    @POST("partnerapi/add_item")
    Call<ResponseJson> additem(@Body AddEditItemRequestJson param);

    @POST("partnerapi/edit_item")
    Call<ResponseJson> edititem(@Body AddEditItemRequestJson param);

    @POST("partnerapi/delete_item")
    Call<ResponseJson> deleteitem(@Body AddEditItemRequestJson param);

    @POST("customerapi/topupstripe")
    Call<TopupResponseJson> topup(@Body TopupRequestJson param);

    @POST("partnerapi/withdraw")
    Call<ResponseJson> withdraw(@Body WithdrawRequestJson param);

    @POST("customerapi/wallet")
    Call<WalletResponseJson> wallet(@Body WalletRequestJson param);

    @POST("partnerapi/topuppaypal")
    Call<ResponseJson> topuppaypal(@Body WithdrawRequestJson param);

    @POST("partnerapi/changepass")
    Call<LoginResponseJson> changepass(@Body ChangePassRequestJson param);

    @POST("partnerapi/stripeaction")
    Call<ResponseJson> actionstripe(@Body StripeRequestJson param);

    @POST("partnerapi/intentstripe")
    Call<ResponseJson> intentstripe(@Body StripeRequestJson param);

    @POST("customerapi/merchant_language")
    Call<AllUserLanguageResponseJson> getMerchantLanguage();

    @POST("customerapi/send_fcm")
    Call<ResponseJson> sendFcm(@Body FcmRequestJson param);
}
