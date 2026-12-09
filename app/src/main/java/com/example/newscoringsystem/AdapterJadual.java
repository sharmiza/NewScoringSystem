package com.example.newscoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdapterJadual extends RecyclerView.Adapter<AdapterJadual.JadualViewHolder> {

    public interface OnJadualActionListener {
        void onMoveUp(int position);
        void onMoveDown(int position);
        void onEdit(ModelJadual item);
        void onDelete(ModelJadual item);
    }

    private final List<ModelJadual> list;
    private final OnJadualActionListener listener;

    public AdapterJadual(List<ModelJadual> list, OnJadualActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public JadualViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jadual_tanding, parent, false);
        return new JadualViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JadualViewHolder holder, int position) {
        ModelJadual item = list.get(position);

        holder.tvNoPerlawanan.setText(String.valueOf(item.noPerlawanan));
        holder.tvKategori.setText(item.kategori != null ? item.kategori : "-");
        holder.tvPusingan.setText(item.pusingan != null ? item.pusingan : "PENYISIHAN");
        holder.tvKelas.setText((item.kelas != null ? item.kelas : "") + "\n" + (item.jantina != null ? item.jantina : ""));
        holder.tvArenaBadge.setText(item.arena != null ? item.arena : "ARENA A");

        holder.tvNamaMerah.setText(item.namaMerah != null ? item.namaMerah : "BYE");
        holder.tvKontingenMerah.setText(item.kontingenMerah != null ? item.kontingenMerah : "-");

        holder.tvNamaBiru.setText(item.namaBiru != null ? item.namaBiru : "BYE");
        holder.tvKontingenBiru.setText(item.kontingenBiru != null ? item.kontingenBiru : "-");

        // Disable atas/bawah jika di hujung senarai
        holder.btnMoveUp.setEnabled(position > 0);
        holder.btnMoveUp.setAlpha(position > 0 ? 1.0f : 0.3f);

        holder.btnMoveDown.setEnabled(position < list.size() - 1);
        holder.btnMoveDown.setAlpha(position < list.size() - 1 ? 1.0f : 0.3f);

        holder.btnMoveUp.setOnClickListener(v -> listener.onMoveUp(holder.getAdapterPosition()));
        holder.btnMoveDown.setOnClickListener(v -> listener.onMoveDown(holder.getAdapterPosition()));
        holder.btnEditMatch.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDeleteMatch.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class JadualViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoPerlawanan, tvKategori, tvPusingan, tvKelas, tvArenaBadge;
        TextView tvNamaMerah, tvKontingenMerah, tvNamaBiru, tvKontingenBiru;
        ImageButton btnMoveUp, btnMoveDown, btnEditMatch, btnDeleteMatch;

        public JadualViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoPerlawanan = itemView.findViewById(R.id.tvNoPerlawanan);
            tvKategori = itemView.findViewById(R.id.tvKategori);
            tvPusingan = itemView.findViewById(R.id.tvPusingan);
            tvKelas = itemView.findViewById(R.id.tvKelas);
            tvArenaBadge = itemView.findViewById(R.id.tvArenaBadge);
            tvNamaMerah = itemView.findViewById(R.id.tvNamaMerah);
            tvKontingenMerah = itemView.findViewById(R.id.tvKontingenMerah);
            tvNamaBiru = itemView.findViewById(R.id.tvNamaBiru);
            tvKontingenBiru = itemView.findViewById(R.id.tvKontingenBiru);
            btnMoveUp = itemView.findViewById(R.id.btnMoveUp);
            btnMoveDown = itemView.findViewById(R.id.btnMoveDown);
            btnEditMatch = itemView.findViewById(R.id.btnEditMatch);
            btnDeleteMatch = itemView.findViewById(R.id.btnDeleteMatch);
        }
    }
}