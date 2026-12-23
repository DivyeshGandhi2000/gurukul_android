package com.gurukul.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.card.MaterialCardView;
import com.gurukul.BaseActivity;
import com.gurukul.R;
import com.gurukul.Utils.Utils;

import java.util.Arrays;
import java.util.List;

public class FontGroupLayout extends BaseActivity {

    private SharedPreferences prefs;
    private ViewPager2 viewPager;
    private LinearLayout indicatorLayout;
    private TextView btnApplyFont;
    private FontSliderAdapter adapter;
    private List<FontOption> fontList;
    private String activeFontKey;
    private int currentPosition = 0;

    private static class FontOption {
        final String key;
        final int nameRes;
        final int descRes;
        final String iconBg;
        final String iconTextColor;
        final Typeface typeface;

        FontOption(String key, int nameRes, int descRes, String iconBg, String iconTextColor, Typeface typeface) {
            this.key = key;
            this.nameRes = nameRes;
            this.descRes = descRes;
            this.iconBg = iconBg;
            this.iconTextColor = iconTextColor;
            this.typeface = typeface;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_font_theam);

        View fakeStatusBar = findViewById(R.id.fakeStatusBar);
        Utils.setupFakeStatusBar(this, fakeStatusBar, R.color.primary);

        prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        activeFontKey = prefs.getString("font_family", "default");

        viewPager = findViewById(R.id.fontViewPager);
        indicatorLayout = findViewById(R.id.indicatorLayout);
        btnApplyFont = findViewById(R.id.btnApplyFont);

        fontList = Arrays.asList(
                new FontOption("default", R.string.font_default_name, R.string.font_default_desc,
                        "#E8F5E9", "#2E7D32", Typeface.DEFAULT),
                new FontOption("serif", R.string.font_serif_name, R.string.font_serif_desc,
                        "#FFF3E0", "#EF6C00", Typeface.SERIF),
                new FontOption("monospace", R.string.font_mono_name, R.string.font_mono_desc,
                        "#E3F2FD", "#1565C0", Typeface.MONOSPACE),
                new FontOption("sans-serif", R.string.font_sans_name, R.string.font_sans_desc,
                        "#FCE4EC", "#AD1457", Typeface.create("sans-serif-medium", Typeface.NORMAL))
        );

        setupViewPager();
        btnApplyFont.setOnClickListener(v -> applyFont(currentPosition));
    }

    private void setupViewPager() {
        adapter = new FontSliderAdapter();
        viewPager.setAdapter(adapter);
        viewPager.setOffscreenPageLimit(3);

        View child = viewPager.getChildAt(0);
        if (child instanceof RecyclerView) {
            child.setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);
        }
        CompositePageTransformer transformer = new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer(dpToPx(12)));
        transformer.addTransformer((page, position) -> {
            float absPos = Math.abs(position);
            float scale = 0.86f + (1 - absPos) * 0.14f;
            page.setScaleY(scale);
            page.setScaleX(0.94f + (1 - absPos) * 0.06f);
            page.setAlpha(0.65f + (1 - absPos) * 0.35f);
            page.setRotationY(position * -8f); // Subtle 3D coverflow tilt
            page.setTranslationY(absPos * dpToPx(10)); // Side cards sit slightly lower
        });
        viewPager.setPageTransformer(transformer);

        setupIndicators(fontList.size());

        // Auto-scroll to saved font
        int savedIndex = 0;
        for (int i = 0; i < fontList.size(); i++) {
            if (activeFontKey.equals(fontList.get(i).key)) {
                savedIndex = i;
                break;
            }
        }
        currentPosition = savedIndex;
        viewPager.setCurrentItem(savedIndex, false);
        updateIndicators(savedIndex);
        updateApplyButton(savedIndex);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPosition = position;
                updateIndicators(position);
                updateApplyButton(position);
            }
        });
    }

    private void applyFont(int position) {
        if (position < 0 || position >= fontList.size()) return;
        FontOption selected = fontList.get(position);
        activeFontKey = selected.key;
        prefs.edit().putString("font_family", activeFontKey).apply();

        adapter.notifyDataSetChanged();
        updateApplyButton(position);
        Toast.makeText(this, "Font Updated", Toast.LENGTH_SHORT).show();
    }

    private void updateApplyButton(int position) {
        FontOption option = fontList.get(position);
        boolean isActive = activeFontKey.equals(option.key);
        if (isActive) {
            btnApplyFont.setText("Currently Active");
            btnApplyFont.setAlpha(0.6f);
            btnApplyFont.setEnabled(false);
        } else {
            btnApplyFont.setText("Apply " + getString(option.nameRes));
            btnApplyFont.setAlpha(1.0f);
            btnApplyFont.setEnabled(true);
        }
    }

    private void setupIndicators(int count) {
        indicatorLayout.removeAllViews();
        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dpToPx(8), dpToPx(8));
            params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
            dot.setLayoutParams(params);
            indicatorLayout.addView(dot);
        }
    }

    private void updateIndicators(int selectedPos) {
        int primaryColor = ContextCompat.getColor(this, R.color.primary);
        for (int i = 0; i < indicatorLayout.getChildCount(); i++) {
            View dot = indicatorLayout.getChildAt(i);
            boolean isSelected = (i == selectedPos);

            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) dot.getLayoutParams();
            params.width = isSelected ? dpToPx(24) : dpToPx(8);
            params.height = dpToPx(8);
            dot.setLayoutParams(params);

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dpToPx(4));
            bg.setColor(isSelected ? primaryColor : Color.parseColor("#D1D5DB"));
            dot.setBackground(bg);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // ── ViewPager2 Adapter ───────────────────────────────────────────────────
    private class FontSliderAdapter extends RecyclerView.Adapter<FontSliderAdapter.FontViewHolder> {

        @NonNull
        @Override
        public FontViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_font_slider, parent, false);
            return new FontViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FontViewHolder holder, int position) {
            FontOption option = fontList.get(position);
            boolean isActive = activeFontKey.equals(option.key);

            // Orange border when active, gray when inactive
            int orangeBorder = Color.parseColor("#FF9800");
            int defaultBorder = Color.parseColor("#E5E7EB");
            holder.slideCard.setStrokeColor(isActive ? orangeBorder : defaultBorder);
            holder.slideCard.setStrokeWidth(isActive ? dpToPx(3) : dpToPx(1));
            holder.tvActiveBadge.setVisibility(isActive ? View.VISIBLE : View.GONE);

            // Colors & labels
            holder.iconCard.setCardBackgroundColor(Color.parseColor(option.iconBg));
            holder.tvIconText.setTextColor(Color.parseColor(option.iconTextColor));
            holder.tvFontName.setText(option.nameRes);
            holder.tvFontDesc.setText(option.descRes);

            // Apply actual font typeface to preview & header
            holder.tvIconText.setTypeface(option.typeface, Typeface.BOLD);
            holder.tvFontName.setTypeface(option.typeface, Typeface.BOLD);
            holder.tvFontDesc.setTypeface(option.typeface, Typeface.NORMAL);
            holder.tvPreviewBig.setTypeface(option.typeface, Typeface.BOLD);
            holder.tvPreviewHeading.setTypeface(option.typeface, Typeface.BOLD);
            holder.tvPreviewBody.setTypeface(option.typeface, Typeface.NORMAL);

            // Double-click to select & highlight with orange border
            GestureDetector gestureDetector = new GestureDetector(FontGroupLayout.this,
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDown(@NonNull MotionEvent e) {
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(@NonNull MotionEvent e) {
                            int pos = holder.getBindingAdapterPosition();
                            if (pos != RecyclerView.NO_POSITION) {
                                holder.slideCard.setStrokeColor(orangeBorder);
                                holder.slideCard.setStrokeWidth(dpToPx(3));
                                applyFont(pos);
                            }
                            return true;
                        }
                    });

            holder.slideCard.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
        }

        @Override
        public int getItemCount() {
            return fontList.size();
        }

        class FontViewHolder extends RecyclerView.ViewHolder {
            MaterialCardView slideCard, iconCard;
            TextView tvIconText, tvFontName, tvFontDesc, tvActiveBadge;
            TextView tvPreviewBig, tvPreviewHeading, tvPreviewBody;

            FontViewHolder(@NonNull View itemView) {
                super(itemView);
                slideCard = itemView.findViewById(R.id.slideCard);
                iconCard = itemView.findViewById(R.id.iconCard);
                tvIconText = itemView.findViewById(R.id.tvIconText);
                tvFontName = itemView.findViewById(R.id.tvFontName);
                tvFontDesc = itemView.findViewById(R.id.tvFontDesc);
                tvActiveBadge = itemView.findViewById(R.id.tvActiveBadge);
                tvPreviewBig = itemView.findViewById(R.id.tvPreviewBig);
                tvPreviewHeading = itemView.findViewById(R.id.tvPreviewHeading);
                tvPreviewBody = itemView.findViewById(R.id.tvPreviewBody);
            }
        }
    }
}