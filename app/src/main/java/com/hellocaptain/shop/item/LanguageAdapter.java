package com.hellocaptain.shop.item;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.hellocaptain.shop.R;
import com.hellocaptain.shop.activity.SplashActivity;
import com.hellocaptain.shop.constants.Constant;
import com.hellocaptain.shop.models.LanguageModel;
import com.hellocaptain.shop.utils.Language;
import com.hellocaptain.shop.utils.SharedPrefrence;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.ViewHolder>{
    private final List<LanguageModel> dataList;
    private final Context context;

    public LanguageAdapter(Context context, List<LanguageModel> dataList) {
        this.dataList = dataList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View listItem= layoutInflater.inflate(R.layout.item_language, parent, false);
        return new ViewHolder(listItem);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        LanguageModel data = dataList.get(position);
        holder.tvLanguage.setText(data.getLanguageName());
        holder.itemView.setOnClickListener(view -> {
            SharedPrefrence preference = SharedPrefrence.getInstance(context);

            String langJson = data.getJsonString().replace("&quot;", "\"");

            preference.putString(Constant.language_json, langJson);
            ((Activity)context).finishAffinity();

            Language.getInstance(context).reset();
            preference.putBoolean("IS_FIRST_OPEN", false);
            context.startActivity(new Intent(context, SplashActivity.class));

        });
    }


    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView tvLanguage;

        public ViewHolder(View itemView) {
            super(itemView);
            this.tvLanguage = itemView.findViewById(R.id.tvLanguage);
        }
    }
}