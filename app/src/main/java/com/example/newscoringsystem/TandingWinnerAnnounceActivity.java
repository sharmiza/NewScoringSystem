package com.example.newscoringsystem;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.DialogFragment;

public class TandingWinnerAnnounceActivity extends DialogFragment {

    public static TandingWinnerAnnounceActivity newInstance(String corner) {
        TandingWinnerAnnounceActivity dialog = new TandingWinnerAnnounceActivity();
        Bundle args = new Bundle();
        args.putString("CORNER", corner); // "RED" or "BLUE"
        dialog.setArguments(args);
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_tandingwinnerannounce, container, false);

        CardView cardWinnerBackground = view.findViewById(R.id.cardWinnerBackground);
        TextView tvWinnerCornerTitle = view.findViewById(R.id.tvWinnerCornerTitle);

        String corner = (getArguments() != null) ? getArguments().getString("CORNER", "BLUE") : "BLUE";

        if ("RED".equalsIgnoreCase(corner)) {
            cardWinnerBackground.setCardBackgroundColor(Color.parseColor("#991B1B")); // Plain Rich Red
            tvWinnerCornerTitle.setText("RED CORNER");
        } else {
            cardWinnerBackground.setCardBackgroundColor(Color.parseColor("#1E3A8A")); // Plain Rich Blue
            tvWinnerCornerTitle.setText("BLUE CORNER");
        }

        // Smooth scale-in entrance animation
        view.setScaleX(0.85f);
        view.setScaleY(0.85f);
        view.setAlpha(0f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(350)
                .setInterpolator(new OvershootInterpolator())
                .start();

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.72);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }
}