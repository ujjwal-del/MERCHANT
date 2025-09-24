package com.hellocaptain.shop.activity;

import androidx.appcompat.app.AppCompatActivity;
import io.realm.Realm;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.json.EditProfileRequestJson;
import com.hellocaptain.shop.json.LoginResponseJson;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;
import com.ybs.countrypicker.CountryPicker;
import com.ybs.countrypicker.CountryPickerListener;

import java.util.Objects;

public class EditmitraActivity extends AppCompatActivity {

    ImageView backbtn;
    EditText phonenumber, namamitra, email, address;
    TextView countrycode;
    String country_iso_code = "en";
    Button submit;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_editmitra);

        backbtn = findViewById(R.id.back_btn);
        countrycode = findViewById(R.id.countrycode);
        phonenumber = findViewById(R.id.phonenumber);
        namamitra = findViewById(R.id.namamitra);
        email = findViewById(R.id.email);
        address =findViewById(R.id.address);
        submit = findViewById(R.id.submit);

        User user = BaseApp.getInstance(this).getLoginUser();
        countrycode.setText(user.getCountrycode());
        phonenumber.setText(user.getPhone());
        namamitra.setText(user.getNamamitra());
        email.setText(user.getEmail());
        address.setText(user.getAlamat_mitra());

        submit.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("WrongConstant")
            @Override
            public void onClick(View v) {
                editprofile();
            }
        });

        backbtn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("WrongConstant")
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        countrycode.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("WrongConstant")
            @Override
            public void onClick(View v) {
                final CountryPicker picker = CountryPicker.newInstance("Select Country");
                picker.setListener(new CountryPickerListener() {
                    @Override
                    public void onSelectCountry(String name, String code, String dialCode, int flagDrawableResID) {
                        countrycode.setText(dialCode);
                        picker.dismiss();
                        country_iso_code = code;
                    }
                });
                picker.setStyle(R.style.countrypicker_style, R.style.countrypicker_style);
                picker.show(getSupportFragmentManager(), "Select Country");
            }
        });

        setLanguage();
    }

    public void setLanguage() {

        Language lang = Language.getInstance(this);

        // TextView
        TextView editOwner = findViewById(R.id.edit_owner);
        editOwner.setText(lang.get("edit_owner", getString(R.string.edit_owner)));

        TextView personalDetail = findViewById(R.id.personal_detail);
        personalDetail.setText(lang.get("personal_detail", getString(R.string.personal_detail)));

        TextView countrycode = findViewById(R.id.countrycode);
        countrycode.setText(lang.get("country_code", getString(R.string.country_code)));

        // EditText
        EditText phonenumber = findViewById(R.id.phonenumber);
        phonenumber.setHint(lang.get("hint_phone", getString(R.string.hint_phone)));

        EditText namamitra = findViewById(R.id.namamitra);
        namamitra.setHint(lang.get("hint_name", getString(R.string.hint_name)));

        EditText email = findViewById(R.id.email);
        email.setHint(lang.get("hint_email", getString(R.string.hint_email)));

        EditText address = findViewById(R.id.address);
        address.setHint(lang.get("address", getString(R.string.address)));

        // Button
        Button submit = findViewById(R.id.submit);
        submit.setText(lang.get("save", getString(R.string.save)));
    }

    @SuppressLint("SetTextI18n")
    private void editprofile() {
        submit.setText(Language.getInstance(this).get("please_wait",getString(R.string.please_wait)));
        submit.setBackground(getResources().getDrawable(R.drawable.button_round_3));

        User loginUser = BaseApp.getInstance(this).getLoginUser();
        EditProfileRequestJson request = new EditProfileRequestJson();
        request.setIdmitra(loginUser.getId());
        request.setNoteleponlama(loginUser.getNoTelepon());
        request.setNotelepon(countrycode.getText().toString().replace("+", "") + phonenumber.getText().toString());
        request.setNama(namamitra.getText().toString());
        request.setPhone(phonenumber.getText().toString());
        request.setEmail(email.getText().toString());
        request.setCountrycode(countrycode.getText().toString());

        request.setAlamat(address.getText().toString());


        MerchantService service = ServiceGenerator.createService(MerchantService.class, loginUser.getEmail(), loginUser.getPassword());
        service.editprofile(request).enqueue(new Callback<LoginResponseJson>() {
            @Override
            public void onResponse(Call<LoginResponseJson> call, Response<LoginResponseJson> response) {
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        User user = response.body().getData().get(0);
                        saveUser(user);
                        finish();

                    } else {
                        submit.setText(Language.getInstance(EditmitraActivity.this).get("submit",getString(R.string.submit)));
                        submit.setBackground(getResources().getDrawable(R.drawable.button_round_1));
                        Toast.makeText(EditmitraActivity.this, "response.body().getMessage()", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    submit.setText(Language.getInstance(EditmitraActivity.this).get("submit",getString(R.string.submit)));
                    submit.setBackground(getResources().getDrawable(R.drawable.button_round_1));
                    Toast.makeText(EditmitraActivity.this, getString(R.string.error), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponseJson> call, Throwable t) {
                t.printStackTrace();
                Toast.makeText(EditmitraActivity.this, getString(R.string.error_connection), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUser(User user) {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        realm.delete(User.class);
        realm.copyToRealm(user);
        realm.commitTransaction();
        BaseApp.getInstance(EditmitraActivity.this).setLoginUser(user);
    }
}
