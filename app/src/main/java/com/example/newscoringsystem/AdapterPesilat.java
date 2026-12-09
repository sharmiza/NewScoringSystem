//berkait dengan SekretariatTandingActivity
//item_pesilat.xml
package com.example.newscoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdapterPesilat extends RecyclerView.Adapter<AdapterPesilat.ViewHolder> {

    private List<ModelPesilat> senaraiPesilat;

    public AdapterPesilat(List<ModelPesilat> senaraiPesilat) {
        this.senaraiPesilat = senaraiPesilat;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pesilat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ModelPesilat pesilat = senaraiPesilat.get(position);
        holder.tvNama.setText((position + 1) + ". " + pesilat.name);
        holder.tvDetail.setText(pesilat.kontingen + "  •  " + pesilat.gender + "  •  " + pesilat.kategori + "  •  " + pesilat.kelas + " (" + pesilat.weight + "kg)");
    }

    @Override
    public int getItemCount() {
        return senaraiPesilat.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvDetail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvItemNama);
            tvDetail = itemView.findViewById(R.id.tvItemDetail);
        }
    }
}