package com.example.newscoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdapterUndian extends RecyclerView.Adapter<AdapterUndian.ViewHolder> {

    private List<ModelPesilat> senaraiUndian;

    public AdapterUndian(List<ModelPesilat> senaraiUndian) {
        this.senaraiUndian = senaraiUndian;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_undian, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ModelPesilat pesilat = senaraiUndian.get(position);

        holder.tvNama.setText(pesilat.name);
        holder.tvKontijen.setText(pesilat.kontingen + " (" + pesilat.weight + "kg)");

        if (pesilat.noUndian > 0) {
            holder.tvNoGiliran.setText(String.valueOf(pesilat.noUndian));

            // Kira nombor perlawanan: Giliran 1 & 2 = Perlawanan 1, Giliran 3 & 4 = Perlawanan 2
            int noPerlawanan = (pesilat.noUndian + 1) / 2;
            String sudut = (pesilat.noUndian % 2 != 0) ? "MERAH" : "BIRU";
            holder.tvInfoPerlawanan.setText("PERLAWANAN " + noPerlawanan + " (" + sudut + ")");
        } else {
            holder.tvNoGiliran.setText("-");
            holder.tvInfoPerlawanan.setText("MENUNGGU UNDIAN");
        }
    }

    @Override
    public int getItemCount() {
        return senaraiUndian.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoGiliran, tvNama, tvKontijen, tvInfoPerlawanan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoGiliran = itemView.findViewById(R.id.tvNoGiliran);
            tvNama = itemView.findViewById(R.id.tvNamaUndian);
            tvKontijen = itemView.findViewById(R.id.tvKontijenUndian);
            tvInfoPerlawanan = itemView.findViewById(R.id.tvInfoPerlawanan);
        }
    }
}