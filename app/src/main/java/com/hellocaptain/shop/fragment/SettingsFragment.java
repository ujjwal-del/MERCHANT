package com.hellocaptain.shop.fragment;

import android.Manifest;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import io.realm.Realm;

import com.hellocaptain.shop.BuildConfig;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.activity.ChangepassActivity;
import com.hellocaptain.shop.activity.EditmitraActivity;
import com.hellocaptain.shop.activity.EditstoreActivity;
import com.hellocaptain.shop.activity.IntroActivity;
import com.hellocaptain.shop.activity.LanguageActivity;
import com.hellocaptain.shop.activity.PrivacyActivity;
import com.hellocaptain.shop.activity.TopupSaldoActivity;
import com.hellocaptain.shop.activity.WalletActivity;
import com.hellocaptain.shop.activity.WithdrawActivity;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.constants.Constant;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.SettingPreference;
import com.hellocaptain.shop.utils.PicassoTrustAll;
import com.hellocaptain.shop.utils.Utility;

import java.util.Calendar;
import java.util.Objects;

import static android.content.Context.NOTIFICATION_SERVICE;

public class SettingsFragment extends Fragment {

    private Context context;
    private ImageView bannermerchant;
    private TextView merchantname, namamitra;
    private SettingPreference sp;
    private TextView balance, ownername;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View getView = inflater.inflate(R.layout.fragment_settings, container, false);
        context = getContext();

        bannermerchant = getView.findViewById(R.id.bannermerchant);
        merchantname = getView.findViewById(R.id.merchant_name);
        namamitra = getView.findViewById(R.id.namamitra);
        LinearLayout editmitra = getView.findViewById(R.id.editmitra);
        LinearLayout editmerchant = getView.findViewById(R.id.editmerchant);
        LinearLayout lytLanguage = getView.findViewById(R.id.lytLanguage);
        LinearLayout aboutus = getView.findViewById(R.id.llaboutus);
        LinearLayout privacy = getView.findViewById(R.id.llprivacypolicy);
        LinearLayout shareapp = getView.findViewById(R.id.llshareapp);
        LinearLayout rateapp = getView.findViewById(R.id.llrateapp);
        LinearLayout logout = getView.findViewById(R.id.lllogout);
        LinearLayout llpassword = getView.findViewById(R.id.llpassword);
        LinearLayout topup = getView.findViewById(R.id.topup);
        LinearLayout withdraw = getView.findViewById(R.id.withdraw);
        LinearLayout detail = getView.findViewById(R.id.detail);
        balance = getView.findViewById(R.id.balance);
        ownername = getView.findViewById(R.id.namapengguna);
        TextView nighttext = getView.findViewById(R.id.nighttext);

        sp = new SettingPreference(context);

        User user = BaseApp.getInstance(context).getLoginUser();
        ownername.setText(user.getNamamitra());
        String[] parsedpagi = "04:00".split(":");
        String[] parsedsiang = "11:00".split(":");
        String[] parsedsore = "13:00".split(":");
        String[] parsedmalam = "18:00".split(":");

        int pagi = Integer.parseInt(parsedpagi[0]), menitPagi = Integer.parseInt(parsedpagi[1]);
        int siang = Integer.parseInt(parsedsiang[0]), menitSiang = Integer.parseInt(parsedsiang[1]);
        int sore = Integer.parseInt(parsedsore[0]), menitSore = Integer.parseInt(parsedsore[1]);
        int malam = Integer.parseInt(parsedmalam[0]), menitMalam = Integer.parseInt(parsedmalam[1]);
        int totalpagi = (pagi * 60) + menitPagi;
        int totalsiang = (siang * 60) + menitSiang;
        int totalsore = (sore * 60) + menitSore;
        int totalmalam = (malam * 60) + menitMalam;

        Calendar now = Calendar.getInstance();
        int totalMenitNow = (now.get(Calendar.HOUR_OF_DAY) * 60) + now.get(Calendar.MINUTE);

        if (totalMenitNow >= totalpagi && totalMenitNow <= totalsiang && totalMenitNow <= totalsore && totalMenitNow <= totalmalam ) {
            nighttext.setText(Language.getInstance(getContext()).get("good_morning", context.getString(R.string.good_morning)));
        } else if (totalMenitNow >= totalpagi && totalMenitNow >= totalsiang && totalMenitNow <= totalsore && totalMenitNow <= totalmalam ) {
            nighttext.setText(Language.getInstance(getContext()).get("good_afternoon", context.getString(R.string.good_afternoon)));
        } else if (totalMenitNow >= totalpagi && totalMenitNow >= totalsiang && totalMenitNow >= totalsore && totalMenitNow <= totalmalam ) {
            nighttext.setText(Language.getInstance(getContext()).get("good_afternoon", context.getString(R.string.good_afternoon)));
        } else {
            nighttext.setText(Language.getInstance(getContext()).get("good_evening", context.getString(R.string.good_evening)));
        }

        lytLanguage.setOnClickListener(view -> startActivity(new Intent(context, LanguageActivity.class)));

        topup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, TopupSaldoActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });



        withdraw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, WithdrawActivity.class);
                i.putExtra("type","withdraw");
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });

        detail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, WalletActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });

        editmitra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, EditmitraActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });

        editmerchant.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, EditstoreActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });

        privacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, PrivacyActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);

            }
        });

        aboutus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aboutus();
            }
        });

        shareapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name));
                String shareMessage = "Let me recommend you this application ";
                shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n\n";
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                startActivity(Intent.createChooser(shareIntent, "choose one"));

            }
        });

        rateapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri uri = Uri.parse("market://details?id=" + requireActivity().getPackageName());
                Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                            Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                            Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                }
                try {
                    startActivity(goToMarket);
                } catch (ActivityNotFoundException e) {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("http://play.google.com/store/apps/details?id=" + requireActivity().getPackageName())));
                }
            }
        });

        llpassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(context, ChangepassActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
        });

        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickDone();
            }
        });

        setLanguage(getView);
        return getView;
    }

    public void setLanguage(View v) {

        if (getContext() == null)
            return;

        Language lang = Language.getInstance(getContext());

        TextView toolbarTitle = v.findViewById(R.id.app_name);
        toolbarTitle.setText(lang.get("app_name", getString(R.string.app_name)));

        // TextView
        TextView nighttext = v.findViewById(R.id.nighttext);
        nighttext.setText(lang.get("good_evening", getString(R.string.good_evening)));

        // TextView
        TextView balance = v.findViewById(R.id.balance);
        balance.setText(lang.get("balance", getString(R.string.balance)));

        // TextView
        TextView namapengguna = v.findViewById(R.id.namapengguna);
        namapengguna.setText(lang.get("app_name", getString(R.string.app_name)));

        TextView tvLanguage = v.findViewById(R.id.tvLanguage);
        tvLanguage.setText(lang.get("language", getString(R.string.language)));

        // TextView
        TextView merchantName = v.findViewById(R.id.merchant_name);
        merchantName.setText(lang.get("merchant_name", getString(R.string.merchant_name)));

        // TextView
        TextView namamitra = v.findViewById(R.id.namamitra);
        namamitra.setText(lang.get("partner_name", getString(R.string.partner_name)));

        // TextView
        TextView topupText = v.findViewById(R.id.tvtopup);
        topupText.setText(lang.get("topup", getString(R.string.topup)));

        // TextView
        TextView withdrawText = v.findViewById(R.id.tvwithdraw);
        withdrawText.setText(lang.get("withdraw", getString(R.string.withdraw)));

        // TextView
        TextView detailText = v.findViewById(R.id.tvdetail);
        detailText.setText(lang.get("detail", getString(R.string.detail)));

        TextView editOwnerText = v.findViewById(R.id.edit_owner);
        editOwnerText.setText(lang.get("edit_owner", getString(R.string.edit_owner)));

        // TextView
        TextView editStoreText = v.findViewById(R.id.edit_store);
        editStoreText.setText(lang.get("edit_store", getString(R.string.edit_store)));

        // TextView
        TextView changePasswordText = v.findViewById(R.id.change_password);
        changePasswordText.setText(lang.get("change_password", getString(R.string.change_password)));

        // TextView
        TextView aboutUsText = v.findViewById(R.id.aboutus);
        aboutUsText.setText(lang.get("aboutus", getString(R.string.aboutus)));

        // TextView
        TextView privacyText = v.findViewById(R.id.privacy_text);
        privacyText.setText(lang.get("privacy_text", getString(R.string.privacy_text)));

        // TextView
        TextView shareAppText = v.findViewById(R.id.share_app);
        shareAppText.setText(lang.get("share_app", getString(R.string.share_app)));

        // TextView
        TextView rateAppText = v.findViewById(R.id.rate_app);
        rateAppText.setText(lang.get("rate_app", getString(R.string.rate_app)));

        // TextView
        TextView logoutText = v.findViewById(R.id.logout);
        logoutText.setText(lang.get("logout", getString(R.string.logout)));
    }

    private void clickDone() {
        new AlertDialog.Builder(requireActivity(), R.style.DialogStyle)
                .setIcon(R.mipmap.ic_launcher)
                .setTitle(Language.getInstance(getContext()).get("app_name",context.getString(R.string.app_name)))
                .setMessage(Language.getInstance(getContext()).get("exit",context.getString(R.string.exit)))
                .setPositiveButton(Language.getInstance(getContext()).get("yes",context.getString(R.string.yes)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        Realm realm = BaseApp.getInstance(context).getRealmInstance();
                        realm.beginTransaction();
                        realm.delete(User.class);
                        realm.commitTransaction();
                        removeNotif();
                        BaseApp.getInstance(context).setLoginUser(null);
                        startActivity(new Intent(getContext(), IntroActivity.class)
                                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                        requireActivity().finish();
                    }
                })
                .setNegativeButton(Language.getInstance(getContext()).get("no",context.getString(R.string.no)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void aboutus() {
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.dialog_aboutus);
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(Objects.requireNonNull(dialog.getWindow()).getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        final ImageView close = dialog.findViewById(R.id.bt_close);
        final LinearLayout email = dialog.findViewById(R.id.email);
        final LinearLayout phone = dialog.findViewById(R.id.phone);
        final LinearLayout website = dialog.findViewById(R.id.website);
        final WebView about = dialog.findViewById(R.id.aboutus);

        if (getContext() != null) {
            Language lang = Language.getInstance(getContext());

            TextView tvAboutUs = dialog.findViewById(R.id.tvaboutus);
            TextView tvEmail = dialog.findViewById(R.id.tvemail);
            TextView tvPhone = dialog.findViewById(R.id.tvphone);
            TextView tvWebsite = dialog.findViewById(R.id.tvwebsite);

            tvAboutUs.setText(lang.get("aboutus", getContext().getString(R.string.aboutus)));
            tvEmail.setText(lang.get("email", getContext().getString(R.string.email)));
            tvPhone.setText(lang.get("hint_phone", getContext().getString(R.string.hint_phone)));
            tvWebsite.setText(lang.get("website", getContext().getString(R.string.website)));

        }

        String mimeType = "text/html";
        String encoding = "utf-8";
        String htmlText = sp.getSetting()[1];
        String text = "<html dir=" + "><head>"
                + "<style type=\"text/css\">@font-face {font-family: MyFont;src: url(\"file:///android_asset/fonts/montserrat_regular.ttf\")}body{font-family: MyFont;color: #000000;text-align:justify;line-height:1.2}"
                + "</style></head>"
                + "<body>"
                + htmlText
                + "</body></html>";

        about.loadDataWithBaseURL(null, text, mimeType, encoding, null);

        phone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final int REQUEST_PHONE_CALL = 1;
                Intent callIntent = new Intent(Intent.ACTION_CALL);
                callIntent.setData(Uri.parse("tel:" + (sp.getSetting()[3])));
                if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CALL_PHONE}, REQUEST_PHONE_CALL);
                    } else {
                        startActivity(callIntent);
                    }
                }
            }
        });

        email.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String[] TO = {(sp.getSetting()[2])};
                Intent emailIntent = new Intent(Intent.ACTION_SEND);
                emailIntent.setType("text/plain");

                emailIntent.putExtra(Intent.EXTRA_EMAIL, TO);
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "halo");
                emailIntent.putExtra(Intent.EXTRA_TEXT, "email" + "\n");
                try {
                    startActivity(Intent.createChooser(emailIntent, "Send mail..."));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(getActivity(),
                            "There is no email client installed.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        website.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = (sp.getSetting()[4]);
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(url));
                startActivity(i);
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

    @Override
    public void onResume() {
        super.onResume();
        User loginUser = BaseApp.getInstance(context).getLoginUser();
        merchantname.setText(loginUser.getNamamerchant());
        namamitra.setText(loginUser.getNamamitra());

        PicassoTrustAll.getInstance(context)
                .load(Constant.IMAGESMERCHANT + loginUser.getFoto_merchant())
                .placeholder(R.drawable.image_placeholder)
                .resize(250, 250)
                .into(bannermerchant);

        Utility.currencyTXT(balance,String.valueOf(loginUser.getWalletSaldo()),context);
    }

    private void removeNotif() {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
        Objects.requireNonNull(notificationManager).cancel(0);
    }

}
