package com.gurukul.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.gurukul.BaseActivity;
import com.gurukul.R;
import com.gurukul.Utils.ThemeApplier;
import com.gurukul.Utils.Utils;
import com.gurukul.db.ThemeDatabaseHelper;
import com.gurukul.model.ThemeConfig;

import java.io.File;
import java.util.List;
import android.view.GestureDetector;
import android.view.MotionEvent;
public class ImageTeamLayout extends BaseActivity {
    private SharedPreferences prefs;
    private List<ThemeConfig> themeList;
    private ViewPager2 viewPager;
    private LinearLayout indicatorLayout;
    private TextView btnApplyTheme;
    private ThemeSliderAdapter adapter;
    private String activeThemeKey;
    private int currentPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_theam);
        View fakeStatusBar = findViewById(R.id.fakeStatusBar);
        Utils.setupFakeStatusBar(this, fakeStatusBar, R.color.primary);
        prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        viewPager = findViewById(R.id.themeViewPager);
        indicatorLayout = findViewById(R.id.indicatorLayout);
        btnApplyTheme = findViewById(R.id.btnApplyTheme);
        FloatingActionButton btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> startActivity(new Intent(ImageTeamLayout.this, AddThemeActivity.class)));
        setupViewPagerEffects();
        btnApplyTheme.setOnClickListener(v -> applyTheme(currentPosition));

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadThemes();
    }

    private void setupViewPagerEffects() {
        viewPager.setOffscreenPageLimit(3);
        View child = viewPager.getChildAt(0);
        if (child instanceof RecyclerView) {
            child.setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);
        }
        CompositePageTransformer transformer = new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer(dpToPx(14)));
        transformer.addTransformer((page, position) -> {
            float r = 1 - Math.abs(position);
            page.setScaleY(0.88f + r * 0.12f);
            page.setAlpha(0.75f + r * 0.25f);
        });
        viewPager.setPageTransformer(transformer);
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

    private void loadThemes() {
        themeList = ThemeDatabaseHelper.getInstance(this).getAllThemes();
        activeThemeKey = prefs.getString("template", "classic");
        adapter = new ThemeSliderAdapter();
        viewPager.setAdapter(adapter);
        setupIndicators(themeList.size());
        int activeIndex = 0;
        for (int i = 0; i < themeList.size(); i++) {
            if (activeThemeKey.equals(themeList.get(i).getThemeKey())) {
                activeIndex = i;
                break;
            }
        }
        currentPosition = activeIndex;
        viewPager.setCurrentItem(activeIndex, false);
        updateIndicators(activeIndex);
        updateApplyButton(activeIndex);
    }

    private void updateApplyButton(int position) {
        if (themeList == null || themeList.isEmpty()) return;
        boolean isActive = activeThemeKey.equals(themeList.get(position).getThemeKey());
        if (isActive) {
            btnApplyTheme.setText("Currently Active");
            btnApplyTheme.setAlpha(0.6f);
            btnApplyTheme.setEnabled(false);
        } else {
            btnApplyTheme.setText("Apply " + themeList.get(position).getDisplayName());
            btnApplyTheme.setAlpha(1.0f);
            btnApplyTheme.setEnabled(true);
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

    private void populatePreviewData(View view, ThemeConfig theme) {
        ThemeApplier.applyToStatusView(this, view, theme);

        TextView tvName = view.findViewById(R.id.name);
        TextView tvDesc = view.findViewById(R.id.discription);
        TextView tvDate = view.findViewById(R.id.date);
        TextView tvType = view.findViewById(R.id.type);
        ImageView ivImage = view.findViewById(R.id.image);

        if (tvName != null) tvName.setText("Name");
        if (tvDesc != null) tvDesc.setText("Description");
        if (tvDate != null) tvDate.setText("Date");
        if (tvType != null) {
            tvType.setText("Type");
            tvType.setVisibility(View.VISIBLE);
        }
        if (ivImage != null) {
            ivImage.setImageResource(R.drawable.img);
            ivImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private class ThemeSliderAdapter extends RecyclerView.Adapter<ThemeSliderAdapter.SlideViewHolder> {

        @NonNull
        @Override
        public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_theme_slider, parent, false);
            return new SlideViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
            ThemeConfig theme = themeList.get(position);
            boolean isActive = activeThemeKey.equals(theme.getThemeKey());

            // Orange border when active, light gray when inactive
            int orangeBorder = Color.parseColor("#FF9800");
            int defaultBorder = Color.parseColor("#E5E7EB");
            holder.slideCard.setStrokeColor(isActive ? orangeBorder : defaultBorder);
            holder.slideCard.setStrokeWidth(isActive ? dpToPx(3) : dpToPx(1));
            holder.tvActiveBadge.setVisibility(isActive ? View.VISIBLE : View.GONE);

            // Edit and delete only for themes added by the user
            int actions = theme.isBuiltIn() ? View.GONE : View.VISIBLE;
            holder.btnEdit.setVisibility(actions);
            holder.btnDelete.setVisibility(actions);
            holder.btnEdit.setOnClickListener(v -> startActivity(
                    new Intent(ImageTeamLayout.this, AddThemeActivity.class)
                            .putExtra(AddThemeActivity.EXTRA_THEME_KEY, theme.getThemeKey())));
            holder.btnDelete.setOnClickListener(v -> confirmDelete(theme));

            // Header details
            holder.tvThemeName.setText(theme.getDisplayName());
            holder.tvThemeType.setText(theme.isBuiltIn() ? "Built-in Theme" : "Custom Theme");
            holder.tvIconText.setText(theme.getIconText());

            try {
                holder.iconCard.setCardBackgroundColor(Color.parseColor(theme.getIconBg()));
            } catch (Exception e) {
                holder.iconCard.setCardBackgroundColor(Color.LTGRAY);
            }
            try {
                holder.tvIconText.setTextColor(Color.parseColor(theme.getIconTextColor()));
            } catch (Exception e) {
                holder.tvIconText.setTextColor(Color.DKGRAY);
            }

            holder.previewContainer.removeAllViews();
            int layoutRes = ThemeApplier.getLayoutResId(ImageTeamLayout.this, theme.getThemeKey());
            View xmlView = LayoutInflater.from(ImageTeamLayout.this)
                    .inflate(layoutRes, holder.previewContainer, false);
            populatePreviewData(xmlView, theme);
            holder.previewContainer.addView(xmlView);
            GestureDetector gestureDetector = new GestureDetector(ImageTeamLayout.this,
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
                                applyTheme(pos);
                            }
                            return true;
                        }
                    });

            holder.slideCard.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));
        }

        @Override
        public int getItemCount() {
            return themeList == null ? 0 : themeList.size();
        }

        class SlideViewHolder extends RecyclerView.ViewHolder {
            MaterialCardView slideCard, iconCard;
            TextView tvIconText, tvThemeName, tvThemeType, tvActiveBadge;
            FrameLayout previewContainer;
            ImageView btnEdit, btnDelete;

            SlideViewHolder(@NonNull View itemView) {
                super(itemView);
                slideCard = itemView.findViewById(R.id.slideCard);
                iconCard = itemView.findViewById(R.id.iconCard);
                tvIconText = itemView.findViewById(R.id.tvIconText);
                tvThemeName = itemView.findViewById(R.id.tvThemeName);
                tvThemeType = itemView.findViewById(R.id.tvThemeType);
                tvActiveBadge = itemView.findViewById(R.id.tvActiveBadge);
                previewContainer = itemView.findViewById(R.id.previewContainer);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
    private void confirmDelete(ThemeConfig theme) {
        new AlertDialog.Builder(this)
                .setTitle("Delete theme?")
                .setMessage("\"" + theme.getDisplayName() + "\" will be removed permanently.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteTheme(theme))
                .show();
    }

    private void deleteTheme(ThemeConfig theme) {
        if (ThemeDatabaseHelper.getInstance(this).deleteTheme(theme.getThemeKey()) == 0) {
            Toast.makeText(this, "Unable to delete theme.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Remove the custom background image saved by this app
        String background = theme.getBgDrawable();
        if (background != null && background.startsWith("/")) {
            new File(background).delete();
        }
        // If the active theme was deleted, go back to the default one
        if (theme.getThemeKey().equals(activeThemeKey)) {
            prefs.edit().putString("template", "classic").apply();
        }
        loadThemes();
        Toast.makeText(this, "Theme deleted", Toast.LENGTH_SHORT).show();
    }

    private void applyTheme(int position) {
        if (themeList == null || position < 0 || position >= themeList.size()) return;
        ThemeConfig selected = themeList.get(position);
        activeThemeKey = selected.getThemeKey();
        prefs.edit().putString("template", activeThemeKey).apply();
        adapter.notifyDataSetChanged();
        updateApplyButton(position);
        Toast.makeText(this, selected.getDisplayName() + " applied", Toast.LENGTH_SHORT).show();
    }
}