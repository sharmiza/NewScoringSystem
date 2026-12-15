package com.example.newscoringsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.newscoringsystem.R;
import com.example.newscoringsystem.ModelMatch;
import java.util.List;

public class AdapterArenaMatch extends RecyclerView.Adapter<AdapterArenaMatch.ViewHolder> {

    public interface OnSendToArenaListener {
        void onSendClick(ModelMatch match);
    }

    private List<ModelMatch> matchList;
    private OnSendToArenaListener listener;

    public AdapterArenaMatch(List<ModelMatch> matchList, OnSendToArenaListener listener) {
        this.matchList = matchList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_match_arena, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ModelMatch match = matchList.get(position);

        holder.tvMatchNo.setText("NO PERLAWANAN " + match.getMatchNumber());
        holder.tvCategory.setText(match.getCategory());
        holder.tvRedName.setText(match.getRedName());
        holder.tvRedContingent.setText(match.getRedContingent());
        holder.tvBlueName.setText(match.getBlueName());
        holder.tvBlueContingent.setText(match.getBlueContingent());

        // Kawal paparan butang mengikut status
        if ("QUEUED".equals(match.getStatus())) {
            holder.btnSendToArena.setVisibility(View.VISIBLE);
            holder.tvWinnerBadge.setVisibility(View.GONE);
            holder.btnSendToArena.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSendClick(match);
                }
            });
        } else if ("ACTIVE".equals(match.getStatus())) {
            holder.btnSendToArena.setVisibility(View.GONE);
            holder.tvWinnerBadge.setVisibility(View.VISIBLE);
            holder.tvWinnerBadge.setText("SEDANG BERLANGSUNG DI ARENA");
        } else if ("COMPLETED".equals(match.getStatus())) {
            holder.btnSendToArena.setVisibility(View.GONE);
            holder.tvWinnerBadge.setVisibility(View.VISIBLE);
            String winnerText = (match.getWinner() != null && !match.getWinner().isEmpty())
                    ? "PEMENANG: " + match.getWinner()
                    : "PERLAWANAN TAMAT";
            holder.tvWinnerBadge.setText(winnerText);
        }
    }

    @Override
    public int getItemCount() {
        return matchList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMatchNo, tvCategory, tvRedName, tvRedContingent, tvBlueName, tvBlueContingent, tvWinnerBadge;
        Button btnSendToArena;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMatchNo = itemView.findViewById(R.id.tvMatchNo);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvRedName = itemView.findViewById(R.id.tvRedName);
            tvRedContingent = itemView.findViewById(R.id.tvRedContingent);
            tvBlueName = itemView.findViewById(R.id.tvBlueName);
            tvBlueContingent = itemView.findViewById(R.id.tvBlueContingent);
            btnSendToArena = itemView.findViewById(R.id.btnSendToArena);
            tvWinnerBadge = itemView.findViewById(R.id.tvWinnerBadge);
        }
    }
}