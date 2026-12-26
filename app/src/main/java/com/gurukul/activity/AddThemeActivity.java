package com.gurukul.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;
import com.gurukul.BaseActivity;
import com.gurukul.R;
import com.gurukul.db.ThemeDatabaseHelper;
import com.gurukul.model.ThemeConfig;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

public class AddThemeActivity extends BaseActivity {

    private static final int PICK_BACKGROUND_IMAGE = 301;
    private static final int PERMISSION_REQUEST_BACKGROUND = 302;

    private TextInputEditText etThemeName, etIconText;
    private Spinner spinnerBackground, spinnerBorder;
    private LinearLayout customBackgroundRow;
    private ImageView ivCustomBackground;
    private String customBackgroundPath;

    /** Pass this extra to open the screen in edit mode. */
    public static final String EXTRA_THEME_KEY = "theme_key";
    private ThemeConfig editingTheme; // null while adding a new theme

    // Store selected hex values (rich dark defaults)
    private String hexBg = "#FFF8E7";
    private String hexPrimary = "#6A0F1F";
    private String hexSecondary = "#1F2937";
    private String hexIconBg = "#4A0E2E";
    private String hexIconText = "#FFD700";
    private String hexDateBar = "#6A0F1F";

    // Colour tabs shown in the picker (6 colours per row)
    private final String[] colorGroupNames = {"Dark", "Jewel", "Vivid", "Light", "Basic"};
    private final String[][] colorGroups = {
            { // Dark
                    "#4A0404", "#6A0F1F", "#800020", "#4A0E2E", "#3B0A45", "#2E1065",
                    "#1A1A5E", "#0B1F4B", "#0A2E5C", "#06373A", "#004D40", "#013220",
                    "#1B4D1E", "#33410E", "#5C4400", "#7A3E00", "#6E2C00", "#5A1E0A",
                    "#3E2723", "#2C1B18", "#263238", "#1F2937", "#111827", "#0D0D0D",
            },
            { // Jewel
                    "#9B111E", "#B00045", "#AD1457", "#880E4F", "#6A1B9A", "#4A148C",
                    "#4527A0", "#283593", "#1A237E", "#0D47A1", "#0F52BA", "#01579B",
                    "#006064", "#00695C", "#046A38", "#1B5E20", "#33691E", "#827717",
                    "#B8860B", "#A65E00", "#BF360C", "#A52A2A", "#4E342E", "#37474F",
            },
            { // Vivid
                    "#D50000", "#E53935", "#FF1744", "#F50057", "#D81B60", "#AA00FF",
                    "#8E24AA", "#651FFF", "#3D5AFE", "#2962FF", "#1E88E5", "#0091EA",
                    "#00ACC1", "#00897B", "#00A152", "#43A047", "#64DD17", "#AEEA00",
                    "#FFD600", "#FFAB00", "#FF8F00", "#FF6D00", "#F4511E", "#DD2C00",
            },
            { // Light
                    "#FFEBEE", "#FCE4EC", "#F3E5F5", "#EDE7F6", "#E8EAF6", "#E3F2FD",
                    "#E1F5FE", "#E0F7FA", "#E0F2F1", "#E8F5E9", "#F1F8E9", "#F9FBE7",
                    "#FFFDE7", "#FFF8E1", "#FFF3E0", "#FBE9E7", "#EFEBE9", "#ECEFF1",
                    "#FFE0B2", "#FFECB3", "#C8E6C9", "#BBDEFB", "#D1C4E9", "#F8BBD0",
            },
            { // Basic
                    "#FFFFFF", "#FFF8E7", "#F5F5F5", "#E0E0E0", "#BDBDBD", "#757575",
                    "#424242", "#212121", "#000000", "#FFD700", "#C0C0C0", "#CD7F32",
            },
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_theme);

        etThemeName = findViewById(R.id.etThemeName);
        etIconText = findViewById(R.id.etIconText);

        setupColorRow(findViewById(R.id.colorBg), "Background colour", hexBg, color -> hexBg = color);
        setupColorRow(findViewById(R.id.colorPrimary), "Heading colour", hexPrimary, color -> hexPrimary = color);
        setupColorRow(findViewById(R.id.colorSecondary), "Details colour", hexSecondary, color -> hexSecondary = color);
        setupColorRow(findViewById(R.id.colorDateBar), "Date bar colour", hexDateBar, color -> hexDateBar = color);
        setupColorRow(findViewById(R.id.colorIconBg), "Icon circle colour", hexIconBg, color -> hexIconBg = color);
        setupColorRow(findViewById(R.id.colorIconText), "Icon letter colour", hexIconText, color -> hexIconText = color);

        setupPreset(R.id.presetMaroon, "#FFF8E7", "#6A0F1F", "#3E2723", "#800020");
        setupPreset(R.id.presetGreen, "#F1F8E9", "#013220", "#33410E", "#046A38");
        setupPreset(R.id.presetBlue, "#EEF4FF", "#0B1F4B", "#06373A", "#0F52BA");
        setupPreset(R.id.presetOrange, "#FFF3E0", "#6E2C00", "#3E2723", "#BF360C");

        TextView btnMore = findViewById(R.id.btnMoreOptions);
        View moreOptions = findViewById(R.id.moreOptions);
        btnMore.setOnClickListener(v -> {
            boolean show = moreOptions.getVisibility() != View.VISIBLE;
            moreOptions.setVisibility(show ? View.VISIBLE : View.GONE);
            btnMore.setText(show ? "Fewer options ▲" : "More options ▼");
        });

        spinnerBackground = findViewById(R.id.spinnerBackground);
        spinnerBorder = findViewById(R.id.spinnerBorder);
        customBackgroundRow = findViewById(R.id.customBackgroundRow);
        ivCustomBackground = findViewById(R.id.ivCustomBackground);

        setupSpinner(spinnerBackground, new String[]{"Solid Color", "Blue Image", "Green Image", "Orange Image", "Yellow Image", "Grey Image","Red Background","Lite Green Background","Custom Image"});
        setupSpinner(spinnerBorder, new String[]{"Rounded", "Green Border", "Orange Border",
                "Yellow Border", "Blue Border", "Brown Border","Pink Border"});
        android.widget.AdapterView.OnItemSelectedListener styleListener =
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                        customBackgroundRow.setVisibility(
                                spinnerBackground.getSelectedItemPosition() == 8 ? View.VISIBLE : View.GONE);
                        updatePreview();
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                };
        for (Spinner s : new Spinner[]{spinnerBackground, spinnerBorder}) {
            s.setOnItemSelectedListener(styleListener);
        }

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        };
        etIconText.addTextChangedListener(textWatcher);

        findViewById(R.id.btnChooseBackground).setOnClickListener(v -> chooseBackgroundImage());

        findViewById(R.id.btnSaveTheme).setOnClickListener(v -> saveTheme());
        loadThemeForEdit();
        updatePreview();
    }

    /** Fills the form with the saved values when editing a theme. */
    private void loadThemeForEdit() {
        String key = getIntent().getStringExtra(EXTRA_THEME_KEY);
        if (key == null) return;
        for (ThemeConfig theme : ThemeDatabaseHelper.getInstance(this).getAllThemes()) {
            if (key.equals(theme.getThemeKey()) && !theme.isBuiltIn()) {
                editingTheme = theme;
                break;
            }
        }
        if (editingTheme == null) {
            finish();
            return;
        }

        etThemeName.setText(editingTheme.getDisplayName());
        etIconText.setText(editingTheme.getIconText());

        hexBg = colourOr(editingTheme.getBgColor(), hexBg);
        hexPrimary = colourOr(editingTheme.getPrimaryColor(), hexPrimary);
        hexSecondary = colourOr(editingTheme.getSecondaryColor(), hexSecondary);
        hexDateBar = colourOr(editingTheme.getDateBarColor(), hexDateBar);
        hexIconBg = colourOr(editingTheme.getIconBg(), hexIconBg);
        hexIconText = colourOr(editingTheme.getIconTextColor(), hexIconText);
        showRowColor(R.id.colorBg, hexBg);
        showRowColor(R.id.colorPrimary, hexPrimary);
        showRowColor(R.id.colorSecondary, hexSecondary);
        showRowColor(R.id.colorDateBar, hexDateBar);
        showRowColor(R.id.colorIconBg, hexIconBg);
        showRowColor(R.id.colorIconText, hexIconText);

        String background = editingTheme.getBgDrawable();
        if (background != null && background.startsWith("/")) { // custom image file
            customBackgroundPath = background;
            ivCustomBackground.setImageURI(Uri.fromFile(new File(background)));
            spinnerBackground.setSelection(8);
        } else {
            spinnerBackground.setSelection(positionOf(background,
                    null, "back", "green_bg_new", "orange_bg", "yellow_bg", "bg_new_2", "red", "green_lite"));
        }
        spinnerBorder.setSelection(positionOf(editingTheme.getBorderDrawable(),
                "rounded_border", "rounded_green_border", "rounded_orange_border", "rounded_yellow_border","rounded_border_blue","rounded_border_brown","rounded_border_pink"));

        ((TextView) findViewById(R.id.btnSaveTheme)).setText("Update Theme");
    }

    private String colourOr(String hex, String fallback) {
        return hex == null || hex.isEmpty() ? fallback : hex;
    }

    private int positionOf(String value, String... options) {
        for (int i = 0; i < options.length; i++) {
            if (java.util.Objects.equals(value, options[i])) return i;
        }
        return 0;
    }

    private void setupSpinner(Spinner spinner, String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, items);
        spinner.setAdapter(adapter);
    }

    private void setupColorRow(View row, String title, String defaultColor, ColorSelectionListener listener) {
        TextView tvLabel = row.findViewById(R.id.tvColorLabel);
        View preview = row.findViewById(R.id.viewColorPreview);

        tvLabel.setText(title);
        showSwatch(preview, defaultColor);

        row.setOnClickListener(v -> showColorPickerDialog(title, (String) preview.getTag(), selectedHex -> {
            showSwatch(preview, selectedHex);
            listener.onColorSelected(selectedHex);
            updatePreview();
        }));
    }

    /** All "which colour goes where" rules for the preview are here. */
    private void updatePreview() {
        View card = findViewById(R.id.previewCard);
        int background = spinnerBackground.getSelectedItemPosition();
        // Background colour is only used with "Solid Color"
        findViewById(R.id.colorBg).setVisibility(background == 0 ? View.VISIBLE : View.GONE);
        if (background == 0) {
            card.setBackgroundColor(Color.parseColor(hexBg));
        } else if (background == 8) {
            card.setBackground(customBackgroundPath == null
                    ? null : Drawable.createFromPath(customBackgroundPath));
        } else {
            applyDrawable(card, backgroundDrawable());
        }

        for (int id : new int[]{R.id.previewBox, R.id.previewBox2, R.id.previewBox3}) {
            applyDrawable(findViewById(id), borderDrawable());
        }

        colourTexts(findViewById(R.id.previewCard));
        findViewById(R.id.previewDateBar).setBackgroundColor(Color.parseColor(hexDateBar));

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.parseColor(hexIconBg));
        TextView icon = findViewById(R.id.previewIcon);
        icon.setBackground(circle);
        icon.setTextColor(Color.parseColor(hexIconText));
        String letters = etIconText.getText().toString().trim();
        icon.setText(letters.isEmpty() ? "My" : letters);
    }

    /** Round colour dot with a grey edge, so white is also visible. */
    private void showSwatch(View view, String hex) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(Color.parseColor(hex));
        dot.setStroke(dpToPx(1), Color.parseColor("#BBBBBB"));
        view.setBackground(dot);
        view.setTag(hex); // the picker uses this to tick the current colour
    }

    private void setupPreset(int buttonId, String bg, String heading, String details, String dateBar) {
        findViewById(buttonId).setOnClickListener(v -> {
            hexBg = bg;
            hexPrimary = heading;
            hexSecondary = details;
            hexDateBar = dateBar;

            showRowColor(R.id.colorBg, bg);
            showRowColor(R.id.colorPrimary, heading);
            showRowColor(R.id.colorSecondary, details);
            showRowColor(R.id.colorDateBar, dateBar);

            spinnerBackground.setSelection(0); // ready colours use a solid background
            updatePreview();
        });
    }

    private void showRowColor(int rowId, String hex) {
        View row = findViewById(rowId);
        showSwatch(row.findViewById(R.id.viewColorPreview), hex);
    }

    /** Colours each preview text by its android:tag ("primary" or "secondary"). */
    private void colourTexts(View view) {
        if (view instanceof TextView) {
            if ("primary".equals(view.getTag())) {
                ((TextView) view).setTextColor(Color.parseColor(hexPrimary));
            } else if ("secondary".equals(view.getTag())) {
                ((TextView) view).setTextColor(Color.parseColor(hexSecondary));
            }
        } else if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                colourTexts(group.getChildAt(i));
            }
        }
    }

    private void applyDrawable(View view, String drawableName) {
        int id = drawableName == null
                ? 0 : getResources().getIdentifier(drawableName, "drawable", getPackageName());
        view.setBackgroundResource(id); // 0 removes the background
    }

    /** Colour dialog: live preview, category tabs, colour grid, HEX box, Cancel / Apply. */
    private void showColorPickerDialog(String title, String currentHex, ColorSelectionListener listener) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        final String[] selected = {currentHex};
        final int[] tab = {findGroup(currentHex)};

        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(20));
        float corner = dpToPx(28);
        GradientDrawable sheetBackground = roundRect(Color.parseColor("#15161C"), 0);
        sheetBackground.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        sheet.setBackground(sheetBackground);

        // Preview banner: title and HEX code on the selected colour
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(dpToPx(20), dpToPx(18), dpToPx(20), dpToPx(18));
        TextView heading = label(title, 20, Color.WHITE);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        TextView hexLabel = label("", 14, Color.WHITE);
        banner.addView(heading);
        banner.addView(hexLabel);
        sheet.addView(banner);

        // Category tabs
        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(0, dpToPx(14), 0, dpToPx(8));
        sheet.addView(tabs);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setMinimumHeight(dpToPx(208)); // 4 rows, so the dialog does not jump
        sheet.addView(grid);

        // Custom HEX input
        EditText hexInput = new EditText(this);
        hexInput.setHint("Custom HEX, e.g. 6A0F1F");
        hexInput.setTextSize(15);
        hexInput.setTextColor(Color.WHITE);
        hexInput.setHintTextColor(Color.parseColor("#8A8D99"));
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        hexInput.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        hexInput.setBackground(roundRect(Color.parseColor("#23252E"), dpToPx(14)));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        inputParams.topMargin = dpToPx(8);
        sheet.addView(hexInput, inputParams);

        // Cancel / Apply buttons
        LinearLayout buttons = new LinearLayout(this);
        buttons.setPadding(0, dpToPx(14), 0, 0);
        TextView cancel = pill("Cancel");
        cancel.setBackground(roundRect(Color.parseColor("#2C2F3A"), dpToPx(24)));
        cancel.setTextColor(Color.WHITE);
        TextView apply = pill("Apply colour");
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(0, dpToPx(48), 1f);
        cancelParams.rightMargin = dpToPx(10);
        buttons.addView(cancel, cancelParams);
        buttons.addView(apply, new LinearLayout.LayoutParams(0, dpToPx(48), 1.4f));
        sheet.addView(buttons);

        // Redraws banner, tabs, grid and Apply button after every change
        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            int color = Color.parseColor(selected[0]);
            int onColor = readableOn(color);

            GradientDrawable bannerShape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{color, ColorUtils.blendARGB(color, Color.BLACK, 0.35f)});
            bannerShape.setCornerRadius(dpToPx(20));
            bannerShape.setStroke(dpToPx(1), Color.parseColor("#40FFFFFF"));
            banner.setBackground(bannerShape);
            heading.setTextColor(onColor);
            hexLabel.setTextColor(onColor);
            hexLabel.setText(selected[0].toUpperCase(Locale.US));

            apply.setBackground(roundRect(color, dpToPx(24)));
            apply.setTextColor(onColor);

            tabs.removeAllViews();
            for (int g = 0; g < colorGroupNames.length; g++) {
                int index = g;
                TextView chip = pill(colorGroupNames[g]);
                chip.setTextSize(13);
                boolean active = g == tab[0];
                chip.setBackground(roundRect(Color.parseColor(active ? "#FFFFFF" : "#23252E"), dpToPx(18)));
                chip.setTextColor(Color.parseColor(active ? "#15161C" : "#C7C9D1"));
                chip.setOnClickListener(v -> {
                    tab[0] = index;
                    refresh[0].run();
                });
                LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(0, dpToPx(36), 1f);
                chipParams.setMargins(dpToPx(3), 0, dpToPx(3), 0);
                tabs.addView(chip, chipParams);
            }

            grid.removeAllViews();
            LinearLayout row = null;
            String[] colors = colorGroups[tab[0]];
            for (int i = 0; i < colors.length; i++) {
                if (i % 6 == 0) {
                    row = new LinearLayout(this);
                    grid.addView(row);
                }
                String hex = colors[i];
                TextView swatch = createSwatch(hex, hex.equalsIgnoreCase(selected[0]));
                swatch.setOnClickListener(v -> {
                    selected[0] = hex;
                    hexInput.setText("");
                    refresh[0].run();
                });
                FrameLayout cell = new FrameLayout(this);
                cell.addView(swatch, new FrameLayout.LayoutParams(
                        dpToPx(44), dpToPx(44), android.view.Gravity.CENTER));
                // Weight 1/6 keeps the columns aligned
                row.addView(cell, new LinearLayout.LayoutParams(0, dpToPx(52), 1f));
            }
        };

        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString().trim().replace("#", "");
                if (text.matches("[0-9a-fA-F]{6}")) {
                    selected[0] = "#" + text.toUpperCase(Locale.US);
                    refresh[0].run();
                }
            }
        });

        cancel.setOnClickListener(v -> dialog.dismiss());
        apply.setOnClickListener(v -> {
            listener.onColorSelected(selected[0]);
            dialog.dismiss();
        });

        refresh[0].run();

        NestedScrollView scrollView = new NestedScrollView(this);
        scrollView.addView(sheet);
        dialog.setContentView(scrollView);
        // Hide the default square background behind the rounded corners
        ((View) scrollView.getParent()).setBackgroundColor(Color.TRANSPARENT);
        dialog.getBehavior().setSkipCollapsed(true);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }

    /** Tab that contains the colour, or the first tab for a custom colour. */
    private int findGroup(String hex) {
        for (int g = 0; g < colorGroups.length; g++) {
            for (String color : colorGroups[g]) {
                if (color.equalsIgnoreCase(hex)) return g;
            }
        }
        return 0;
    }

    /** Black or white text, whichever is easier to read on this colour. */
    private int readableOn(int color) {
        return ColorUtils.calculateLuminance(color) > 0.4 ? Color.parseColor("#1F1F1F") : Color.WHITE;
    }

    private GradientDrawable roundRect(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private TextView label(String text, int size, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    /** Centred bold text used for tabs and buttons. */
    private TextView pill(String text) {
        TextView view = label(text, 15, Color.WHITE);
        view.setGravity(android.view.Gravity.CENTER);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    /** Round colour dot with touch ripple; shows a tick and white ring if selected. */
    private TextView createSwatch(String hex, boolean selected) {
        int color = Color.parseColor(hex);

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        // The light edge keeps very dark colours visible on the dark dialog
        dot.setStroke(dpToPx(selected ? 3 : 1), Color.parseColor(selected ? "#FFFFFF" : "#55FFFFFF"));

        TextView swatch = new TextView(this);
        swatch.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Color.parseColor("#40FFFFFF")), dot, null));
        swatch.setGravity(android.view.Gravity.CENTER);
        swatch.setText(selected ? "✓" : "");
        swatch.setTextSize(18);
        swatch.setTextColor(readableOn(color));
        swatch.setContentDescription("Colour " + hex);
        swatch.setSelected(selected);
        return swatch;
    }

    private void saveTheme() {
        String name = etThemeName.getText().toString().trim();
        String icon = etIconText.getText().toString().trim();

        if (name.isEmpty() || icon.isEmpty()) {
            Toast.makeText(this, "Please enter Theme Name and Icon Letters", Toast.LENGTH_SHORT).show();
            return;
        }

        String key = editingTheme != null ? editingTheme.getThemeKey()
                : "custom_" + UUID.randomUUID().toString().substring(0, 8);
        ThemeConfig.Builder builder = ThemeConfig.builder(key, name)
                .primaryColor(hexPrimary)
                .secondaryColor(hexSecondary)
                .dateBarColor(hexDateBar)
                .iconBg(hexIconBg)
                .iconText(icon)
                .iconTextColor(hexIconText)
                .builtIn(false)
                .sortOrder(editingTheme != null ? editingTheme.getSortOrder() : 100);

        int backgroundPosition = spinnerBackground.getSelectedItemPosition();
        if (backgroundPosition == 0) {
            builder.bgColor(hexBg);
        } else if (backgroundPosition == 8) {
            if (customBackgroundPath == null || customBackgroundPath.isEmpty()) {
                Toast.makeText(this, "Please choose a custom background image.", Toast.LENGTH_SHORT).show();
                return;
            }
            builder.bgColor(null).bgDrawable(customBackgroundPath);
        } else {
            builder.bgColor(null).bgDrawable(backgroundDrawable());
        }

        builder.borderDrawable(borderDrawable());
        builder.watermarkAlpha(0f); // no watermark

        ThemeConfig newTheme = builder.build();

        ThemeDatabaseHelper database = ThemeDatabaseHelper.getInstance(this);
        long result;
        if (editingTheme != null) {
            // updateTheme returns the number of rows changed; 0 means it failed
            result = database.updateTheme(newTheme) > 0 ? 1 : -1;
        } else {
            result = database.insertTheme(newTheme);
        }

        if (result != -1) {
            Toast.makeText(this, "Theme saved successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Returns to ImageTeamLayout which will reload the list
        } else {
            Toast.makeText(this, "Error saving theme.", Toast.LENGTH_SHORT).show();
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void chooseBackgroundImage() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_BACKGROUND);
            return;
        }

        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_BACKGROUND_IMAGE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_BACKGROUND
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            chooseBackgroundImage();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_BACKGROUND_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri == null) return;

            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                customBackgroundPath = saveBackgroundImage(bitmap);
                ivCustomBackground.setImageBitmap(bitmap);
                updatePreview();
            } catch (IOException e) {
                Toast.makeText(this, "Unable to load selected image.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String saveBackgroundImage(Bitmap bitmap) {
        File directory = getDir("theme_backgrounds", MODE_PRIVATE);
        File file = new File(directory, "theme_" + System.currentTimeMillis() + ".jpg");

        try (FileOutputStream output = new FileOutputStream(file)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                return null;
            }
        } catch (IOException e) {
            Toast.makeText(this, "Unable to save background image.", Toast.LENGTH_SHORT).show();
            return null;
        }
        return file.getAbsolutePath();
    }

    private String backgroundDrawable() {
        switch (spinnerBackground.getSelectedItemPosition()) {
            case 1: return "back";
            case 2: return "green_bg_new";
            case 3: return "orange_bg";
            case 4: return "yellow_bg";
            case 5: return "bg_new_2";
            case 6: return "red";
            case 7: return "green_lite";
            default: return null;
        }
    }

    private String borderDrawable() {
        switch (spinnerBorder.getSelectedItemPosition()) {
            case 1: return "rounded_green_border";
            case 2: return "rounded_orange_border";
            case 3: return "rounded_yellow_border";
            case 4: return "rounded_border_new";
            case 5: return "rounded_border_new2";
            case 6: return "rounded_border_pink";
            default: return "rounded_border";
        }
    }


    interface ColorSelectionListener {
        void onColorSelected(String hexColor);
    }
}