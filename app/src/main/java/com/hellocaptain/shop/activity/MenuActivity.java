package com.hellocaptain.shop.activity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.item.MenusItem;
import com.hellocaptain.shop.json.AddEditItemRequestJson;
import com.hellocaptain.shop.json.AddEditKategoriRequestJson;
import com.hellocaptain.shop.json.ItemRequestJson;
import com.hellocaptain.shop.json.ItemResponseJson;
import com.hellocaptain.shop.json.ResponseJson;
import com.hellocaptain.shop.models.ItemModel;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.api.ServiceGenerator;
import com.hellocaptain.shop.utils.api.service.MerchantService;

import java.util.List;
import java.util.Objects;

public class MenuActivity extends AppCompatActivity {

    ImageView editcategory, backbtn, hapuscategory;
    Button addmenu;
    RecyclerView menu;
    ShimmerFrameLayout shimmermenu;
    String idkategori,active,namakat;
    TextView namakategori;

    MenusItem menuItem;
    List<ItemModel> itemmenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_menu);
        editcategory = findViewById(R.id.editcategory);
        addmenu = findViewById(R.id.buttonaddmenu);
        backbtn = findViewById(R.id.back_btn);
        hapuscategory = findViewById(R.id.hapuscategory);
        menu = findViewById(R.id.menu);
        shimmermenu = findViewById(R.id.shimmermenu);
        namakategori = findViewById(R.id.namacategory);

        Intent intent = getIntent();
        idkategori = intent.getStringExtra("idkategori");
        active = intent.getStringExtra("active");
        namakat = intent.getStringExtra("nama");

        namakategori.setText(namakat);
        editcategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editcategory();
            }
        });

        backbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        addmenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MenuActivity.this, AddmenuActivity.class);
                i.putExtra("idkategori",idkategori);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });

        hapuscategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickDonekat();
            }
        });

        menu.setHasFixedSize(true);
        menu.setNestedScrollingEnabled(false);
        menu.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        setLanguage();
    }

    public void setLanguage() {
        Language lang = Language.getInstance(this);

        // TextView
        TextView namacategory = findViewById(R.id.namacategory);
        namacategory.setText(lang.get("main_dish", getString(R.string.main_dish)));

        // Button
        Button buttonaddmenu = findViewById(R.id.buttonaddmenu);
//        buttonaddmenu.setText(lang.get("add_item", getString(R.string.add_item)));

    }

    @Override
    protected void onResume() {
        super.onResume();
        getdata();
    }

    private void shimmershow() {
        menu.setVisibility(View.GONE);
        shimmermenu.startShimmerAnimation();
        shimmermenu.setVisibility(View.VISIBLE);

    }

    private void shimmertutup() {
        shimmermenu.stopShimmerAnimation();
        shimmermenu.setVisibility(View.GONE);
        menu.setVisibility(View.VISIBLE);
    }

    private void getdata() {
        //shimmershow();
        User loginUser = BaseApp.getInstance(this).getLoginUser();
        MerchantService merchantService = ServiceGenerator.createService(
                MerchantService.class, loginUser.getNoTelepon(), loginUser.getPassword());
        ItemRequestJson parameter = new ItemRequestJson();
        parameter.setNotelepon(loginUser.getNoTelepon());
        parameter.setIdmerchant(loginUser.getId_merchant());
        parameter.setIdkategori(idkategori);

        merchantService.itemlist(parameter).enqueue(new Callback<ItemResponseJson>() {
            @Override
            public void onResponse(Call<ItemResponseJson> call, Response<ItemResponseJson> response) {
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        shimmertutup();
                        itemmenu = response.body().getData();
                        menuItem = new MenusItem(MenuActivity.this, itemmenu, R.layout.item_dev_menus, new MenusItem.OnItemClickListener() {
                            @Override
                            public void onItemClick(ItemModel item, View v) {
                                clickDone(String.valueOf(item.getId_item()), item.getFoto_item());
                            }
                        });
                        menu.setAdapter(menuItem);
                    }
                }
            }

            @Override
            public void onFailure(Call<ItemResponseJson> call, Throwable t) {

            }
        });
    }

    public void clickDone(final String iditem, final String fotolama) {
        new AlertDialog.Builder(this, R.style.DialogStyle)
                .setIcon(R.mipmap.ic_launcher)
                .setTitle(Language.getInstance(this).get("delete",getString(R.string.delete)))
                .setMessage(Language.getInstance(this).get("delete_item_confirmation",getString(R.string.delete_item_confirmation)))
                .setPositiveButton(Language.getInstance(this).get("yes",getString(R.string.yes)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteitem(iditem,fotolama);
                    }
                })
                .setNegativeButton(Language.getInstance(this).get("no",getString(R.string.no)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    public void clickDonekat() {
        new AlertDialog.Builder(this, R.style.DialogStyle)
                .setIcon(R.mipmap.ic_launcher)
                .setTitle(Language.getInstance(this).get("delete",getString(R.string.delete)))
                .setMessage(Language.getInstance(this).get("delete_item_confirmation",getString(R.string.delete_item_confirmation)))
                .setPositiveButton(Language.getInstance(this).get("yes",getString(R.string.yes)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deletekat();
                    }
                })
                .setNegativeButton(Language.getInstance(this).get("no",getString(R.string.no)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void deleteitem(String iditem,String fotolama) {
        //shimmershow();
        User loginUser = BaseApp.getInstance(this).getLoginUser();
        MerchantService merchantService = ServiceGenerator.createService(
                MerchantService.class, loginUser.getNoTelepon(), loginUser.getPassword());
        AddEditItemRequestJson param = new AddEditItemRequestJson();
        param.setNotelepon(loginUser.getNoTelepon());
        param.setId(iditem);
        param.setFotolama(fotolama);
        merchantService.deleteitem(param).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(Call<ResponseJson> call, Response<ResponseJson> response) {
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        getdata();
                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseJson> call, Throwable t) {

            }
        });
    }

    private void deletekat() {
        //shimmershow();
        User loginUser = BaseApp.getInstance(this).getLoginUser();
        MerchantService merchantService = ServiceGenerator.createService(
                MerchantService.class, loginUser.getNoTelepon(), loginUser.getPassword());
        AddEditKategoriRequestJson param = new AddEditKategoriRequestJson();
        param.setNotelepon(loginUser.getNoTelepon());
        param.setId(idkategori);
        merchantService.deletekategori(param).enqueue(new Callback<ResponseJson>() {
            @Override
            public void onResponse(Call<ResponseJson> call, Response<ResponseJson> response) {
                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                        finish();
                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseJson> call, Throwable t) {

            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void editcategory() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_addcategory);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(Objects.requireNonNull(dialog.getWindow()).getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        ImageView close = dialog.findViewById(R.id.close);
        final EditText text = dialog.findViewById(R.id.textadd);
        SwitchCompat switchadd = dialog.findViewById(R.id.switchactive);
        final Button submit = dialog.findViewById(R.id.submit);

        text.setText(namakat);
        submit.setText(Language.getInstance(this).get("edit_category",getString(R.string.edit_category)));
        if (active.equals("1")) {
            switchadd.setChecked(true);
        } else {
            switchadd.setChecked(false);
        }

        switchadd.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    active = "1";
                } else {
                    active = "0";
                }
            }
        });

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (text.getText().toString().isEmpty()) {
                    Toast.makeText(MenuActivity.this, getString(R.string.catname_input), Toast.LENGTH_SHORT).show();
                } else {
                    submit.setEnabled(false);
                    submit.setText(Language.getInstance(MenuActivity.this).get("please_wait",getString(R.string.please_wait)));
                    submit.setBackground(getResources().getDrawable(R.drawable.button_round_3));
                    User loginUser = BaseApp.getInstance(MenuActivity.this).getLoginUser();
                    MerchantService merchantService = ServiceGenerator.createService(
                            MerchantService.class, loginUser.getNoTelepon(), loginUser.getPassword());
                    AddEditKategoriRequestJson param = new AddEditKategoriRequestJson();
                    param.setNotelepon(loginUser.getNoTelepon());
                    param.setId(idkategori);
                    param.setIdmerchant(loginUser.getId_merchant());
                    param.setNamakategori(text.getText().toString());
                    param.setStatus(active);
                    merchantService.editkategori(param).enqueue(new Callback<ResponseJson>() {
                        @Override
                        public void onResponse(Call<ResponseJson> call, Response<ResponseJson> response) {
                            if (response.isSuccessful()) {
                                if (Objects.requireNonNull(response.body()).getMessage().equalsIgnoreCase("success")) {
                                    getdata();
                                    namakat = text.getText().toString();
                                    namakategori.setText(text.getText().toString());
                                    Toast.makeText(MenuActivity.this, getString(R.string.success), Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();

                                } else {
                                    submit.setEnabled(true);
                                    Toast.makeText(MenuActivity.this, getString(R.string.error), Toast.LENGTH_SHORT).show();
                                    submit.setText(Language.getInstance(MenuActivity.this).get("edit_category",getString(R.string.edit_category)));
                                    submit.setBackground(MenuActivity.this.getResources().getDrawable(R.drawable.button_round_1));
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseJson> call, Throwable t) {
                            submit.setEnabled(true);
                            Toast.makeText(MenuActivity.this, getString(R.string.error_connection), Toast.LENGTH_SHORT).show();
                            submit.setText(Language.getInstance(MenuActivity.this).get("edit_category",getString(R.string.edit_category)));
                            submit.setBackground(MenuActivity.this.getResources().getDrawable(R.drawable.button_round_1));

                        }
                    });

                }

            }
        });

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });


        dialog.show();
        dialog.getWindow().setAttributes(lp);
    }
}