package com.hellocaptain.shop.activity;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.LinearLayout;

import com.hellocaptain.shop.bubblenavigation.BubbleNavigationLinearView;
import com.hellocaptain.shop.bubblenavigation.listener.BubbleNavigationChangeListener;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.constants.BaseApp;
import com.hellocaptain.shop.constants.Constant;
import com.hellocaptain.shop.constants.VersionChecker;
import com.hellocaptain.shop.fragment.HistoryFragment;
import com.hellocaptain.shop.fragment.HomeFragment;
import com.hellocaptain.shop.fragment.MenuFragment;
import com.hellocaptain.shop.fragment.MessageFragment;
import com.hellocaptain.shop.fragment.SettingsFragment;
import com.hellocaptain.shop.models.User;
import com.hellocaptain.shop.utils.BottomMenu;
import com.hellocaptain.shop.utils.Language;


import java.util.Objects;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;


public class MainActivity extends AppCompatActivity {
    long mBackPressed;


    public static String apikey;

    LinearLayout mAdViewLayout;

    @SuppressLint("StaticFieldLeak")
    public static MainActivity mainActivity;
    private FragmentManager fragmentManager;
    BubbleNavigationLinearView bubbleNavigationLinearView;
    int previousSelect = 0;


    public static MainActivity getInstance() {
        return mainActivity;
    }

    private BubbleNavigationChangeListener mOnNavigationItemSelectedListener
            = new BubbleNavigationChangeListener() {

        @Override
        public void onNavigationChanged(View view, int position) {
            switch (position) {
                case BottomMenu.HOME:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        int flags = getWindow().getDecorView().getSystemUiVisibility();
                        flags = flags ^ View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                        getWindow().getDecorView().setSystemUiVisibility(flags);
                        getWindow().setStatusBarColor(getResources().getColor(R.color.colorgradient));
                    }
                    HomeFragment homeFragment = new HomeFragment();
                    navigationItemSelected(0);
                    loadFrag(homeFragment, getString(R.string.menu_store), fragmentManager);
                    break;

                case BottomMenu.HISTORY:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        int flags = MainActivity.this.getWindow().getDecorView().getSystemUiVisibility(); // get current flag
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
                        MainActivity.this.getWindow().getDecorView().setSystemUiVisibility(flags);
                        MainActivity.this.getWindow().setStatusBarColor(Color.WHITE); // optional
                    }
                    HistoryFragment historyFragment = new HistoryFragment();
                    navigationItemSelected(1);
                    loadFrag(historyFragment, getString(R.string.menu_history), fragmentManager);
                    break;

                case BottomMenu.CHAT:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        int flags = MainActivity.this.getWindow().getDecorView().getSystemUiVisibility(); // get current flag
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
                        MainActivity.this.getWindow().getDecorView().setSystemUiVisibility(flags);
                        MainActivity.this.getWindow().setStatusBarColor(Color.WHITE); // optional
                    }
                    MessageFragment messageFragment = new MessageFragment();
                    navigationItemSelected(2);
                    loadFrag(messageFragment, getString(R.string.menu_chat), fragmentManager);
                    break;

                case BottomMenu.MENU:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        int flags = MainActivity.this.getWindow().getDecorView().getSystemUiVisibility(); // get current flag
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
                        MainActivity.this.getWindow().getDecorView().setSystemUiVisibility(flags);
                        MainActivity.this.getWindow().setStatusBarColor(Color.WHITE); // optional
                    }
                    MenuFragment menuFragment = new MenuFragment();
                    navigationItemSelected(3);
                    loadFrag(menuFragment, getString(R.string.menu_menu), fragmentManager);
                    break;

                case BottomMenu.SETTINGS:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        int flags = MainActivity.this.getWindow().getDecorView().getSystemUiVisibility(); // get current flag
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;   // add LIGHT_STATUS_BAR to flag
                        MainActivity.this.getWindow().getDecorView().setSystemUiVisibility(flags);
                        MainActivity.this.getWindow().setStatusBarColor(Color.WHITE); // optional
                    }
                    SettingsFragment settingsFragment = new SettingsFragment();
                    navigationItemSelected(4);
                    loadFrag(settingsFragment, getString(R.string.menu_settings), fragmentManager);
                    break;

            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_main);
        mAdViewLayout = findViewById(R.id.adView);
        fragmentManager = getSupportFragmentManager();
        bubbleNavigationLinearView = findViewById(R.id.navigation);
        bubbleNavigationLinearView.setNavigationChangeListener(mOnNavigationItemSelectedListener);

        HomeFragment homeFragment = new HomeFragment();
        loadFrag(homeFragment, getString(R.string.menu_store), fragmentManager);
        User loginUser = BaseApp.getInstance(this).getLoginUser();
        Constant.USERID = loginUser.getId();

        PackageInfo packageInfo = null;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        Constant.versionname = Objects.requireNonNull(packageInfo).versionName;


    }


    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Check_version();
    }

    public void Check_version(){
        VersionChecker versionChecker = new VersionChecker(this);
        versionChecker.execute();
    }

    @Override
    public void onBackPressed() {
        int count = this.getSupportFragmentManager().getBackStackEntryCount();
        if (count == 0) {
            if (mBackPressed + 2000 > System.currentTimeMillis()) {
                super.onBackPressed();
            } else {
                clickDone();

            }
        } else {
            super.onBackPressed();
        }
    }

    public void clickDone() {
        new AlertDialog.Builder(this, R.style.DialogStyle)
                .setIcon(R.mipmap.ic_launcher)
                .setTitle(Language.getInstance(this).get("app_name",getString(R.string.app_name)))
                .setMessage(Language.getInstance(this).get("exit",getString(R.string.exit)))
                .setPositiveButton(Language.getInstance(this).get("yes",getString(R.string.yes)), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        finish();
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


    public void loadFrag(Fragment f1, String name, FragmentManager fm) {
        for (int i = 0; i < fm.getBackStackEntryCount(); ++i) {
            fm.popBackStack();
        }
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.Container, f1, name);
        ft.commit();
    }

    public void navigationItemSelected(int position) {
        previousSelect = position;
    }




}
