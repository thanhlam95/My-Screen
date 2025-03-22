package com.module.language;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.app.language.R;

import java.util.List;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.ViewHolder> {
    private Context context;
    private List<Language> languages;
    private LanguageListener listening;

    public LanguageAdapter(Context context, List<Language> languages, LanguageListener listening) {
        this.context = context;
        this.languages = languages;
        this.listening = listening;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_language_first_open_app, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Language language = languages.get(position);

        holder.txtNameLanguage.setText(language.getName());
        holder.imgIconLanguage.setImageDrawable(AppCompatResources.getDrawable(context, language.getIdIcon()));
        holder.rootView.setBackgroundResource(LanguageSetup.Companion.getBackgroundItem());
        if (language.isChoose()) {
            holder.imgChooseLanguage.setImageResource(LanguageSetup.Companion.getIcCheckedLanguage());
        } else {
            holder.imgChooseLanguage.setImageResource(LanguageSetup.Companion.getIcCheckLanguage());
        }

        holder.itemView.setOnClickListener(v -> {
            listening.onLanguageSelected(language.getCode(),true);
            for (int i = 0; i < languages.size(); i++) {
                languages.get(i).setChoose(i == position);
            }
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return languages.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView txtNameLanguage;
        private ImageView imgIconLanguage;
        private ImageView imgChooseLanguage;
        private ConstraintLayout rootView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNameLanguage = itemView.findViewById(R.id.txtNameLanguage);
            imgIconLanguage = itemView.findViewById(R.id.imgIconLanguage);
            imgChooseLanguage = itemView.findViewById(R.id.imgChooseLanguage);
            rootView = itemView.findViewById(R.id.rootView);
        }
    }
}
