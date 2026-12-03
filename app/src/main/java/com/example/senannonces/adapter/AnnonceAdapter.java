package com.example.senannonces.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.senannonces.R;
import com.example.senannonces.model.Annonce;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AnnonceAdapter extends RecyclerView.Adapter<AnnonceAdapter.AnnonceViewHolder> {

    public interface OnAnnonceClickListener {
        void onAnnonceClick(Annonce annonce);
    }

    private final List<Annonce> annonces;
    private final OnAnnonceClickListener listener;

    public AnnonceAdapter(List<Annonce> annonces, OnAnnonceClickListener listener) {
        this.annonces = annonces;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AnnonceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_annonce, parent, false);
        return new AnnonceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnnonceViewHolder holder, int position) {
        Annonce annonce = annonces.get(position);

        holder.tvTitre.setText(annonce.getTitre());

        NumberFormat format = NumberFormat.getInstance(Locale.FRANCE);
        holder.tvPrix.setText(format.format(annonce.getPrix()) + " FCFA");

        holder.tvQuartier.setText(annonce.getQuartier());
        holder.tvDate.setText(annonce.getDate());

        Glide.with(holder.itemView.getContext())
                .load(annonce.getImageUrl())
                .centerCrop()
                .into(holder.ivPhoto);

        holder.itemView.setOnClickListener(v -> listener.onAnnonceClick(annonce));
    }

    @Override
    public int getItemCount() {
        return annonces.size();
    }

    public void updateList(List<Annonce> nouvellesAnnonces) {
        annonces.clear();
        annonces.addAll(nouvellesAnnonces);
        notifyDataSetChanged();
    }

    static class AnnonceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvTitre, tvPrix, tvQuartier, tvDate;

        AnnonceViewHolder(View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPhoto);
            tvTitre = itemView.findViewById(R.id.tvTitre);
            tvPrix = itemView.findViewById(R.id.tvPrix);
            tvQuartier = itemView.findViewById(R.id.tvQuartier);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}