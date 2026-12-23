package com.gurukul.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.gurukul.model.ThemeConfig;
import java.util.ArrayList;
import java.util.List;

public class ThemeDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "themes.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "themes";

    // Columns
    private static final String COL_ID = "id";
    private static final String COL_KEY = "theme_key";
    private static final String COL_NAME = "display_name";
    private static final String COL_BG_COLOR = "bg_color";
    private static final String COL_BG_DRAWABLE = "bg_drawable";
    private static final String COL_PRIMARY = "primary_color";
    private static final String COL_SECONDARY = "secondary_color";
    private static final String COL_DATEBAR_COLOR = "datebar_color";
    private static final String COL_DATEBAR_DRAWABLE = "datebar_drawable";
    private static final String COL_BORDER = "border_drawable";
    private static final String COL_HEADER = "header_drawable";
    private static final String COL_FOOTER = "footer_drawable";
    private static final String COL_WATERMARK = "watermark_alpha";
    private static final String COL_ICON_BG = "icon_bg";
    private static final String COL_ICON_TEXT = "icon_text";
    private static final String COL_ICON_TEXT_COLOR = "icon_text_color";
    private static final String COL_SORT = "sort_order";
    private static final String COL_BUILTIN = "is_built_in";

    private static ThemeDatabaseHelper instance;

    public static synchronized ThemeDatabaseHelper getInstance(Context ctx) {
        if (instance == null) instance = new ThemeDatabaseHelper(ctx.getApplicationContext());
        return instance;
    }

    private ThemeDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_KEY + " TEXT UNIQUE NOT NULL, " +
                COL_NAME + " TEXT, " +
                COL_BG_COLOR + " TEXT, " +
                COL_BG_DRAWABLE + " TEXT, " +
                COL_PRIMARY + " TEXT, " +
                COL_SECONDARY + " TEXT, " +
                COL_DATEBAR_COLOR + " TEXT, " +
                COL_DATEBAR_DRAWABLE + " TEXT, " +
                COL_BORDER + " TEXT, " +
                COL_HEADER + " TEXT, " +
                COL_FOOTER + " TEXT, " +
                COL_WATERMARK + " REAL DEFAULT 0.2, " +
                COL_ICON_BG + " TEXT, " +
                COL_ICON_TEXT + " TEXT, " +
                COL_ICON_TEXT_COLOR + " TEXT, " +
                COL_SORT + " INTEGER DEFAULT 99, " +
                COL_BUILTIN + " INTEGER DEFAULT 0)");

        seedBuiltInThemes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // ─── Seed all your existing themes once ──────────────────────────────────
    private void seedBuiltInThemes(SQLiteDatabase db) {
        insert(db, ThemeConfig.builder("classic", "Classic Theme")
                .bgColor("#8B0000").primaryColor("#8B0000").secondaryColor("#000000")
                .dateBarColor("#8B0000").borderDrawable("rounded_border")
                .headerDrawable("card_classic").footerDrawable("card_classic")
                .iconBg("#EEEEEE").iconText("Cl").iconTextColor("#424242")
                .sortOrder(1).builtIn(true).build());

        insert(db, ThemeConfig.builder("modern", "Modern Theme")
                .bgColor("#0D47A1").primaryColor("#0D47A1").secondaryColor("#2E7D32")
                .dateBarColor("#1565C0").borderDrawable("rounded_border")
                .headerDrawable("card_modern").footerDrawable("card_modern")
                .iconBg("#F3E5F5").iconText("Mo").iconTextColor("#7B1FA2")
                .sortOrder(2).builtIn(true).build());

        insert(db, ThemeConfig.builder("blue", "Cyan Blue Theme")
                .bgDrawable("back").primaryColor("#0891b2").secondaryColor("#000000")
                .dateBarColor("#0891b2").borderDrawable("rounded_border")
                .watermarkAlpha(0f).iconBg("#E0F7FA").iconText("Cy")
                .iconTextColor("#00838F").sortOrder(4).builtIn(true).build());

        insert(db, ThemeConfig.builder("green", "Green Theme")
                .bgDrawable("green_bg_new").primaryColor("#2E7D32").secondaryColor("#5D4037")
                .dateBarDrawable("btn_primary_bg").borderDrawable("rounded_green_border")
                .watermarkAlpha(0f).iconBg("#E8F5E9").iconText("Gr")
                .iconTextColor("#2E7D32").sortOrder(5).builtIn(true).build());

        insert(db, ThemeConfig.builder("orange", "Orange Theme")
                .bgDrawable("orange_bg").primaryColor("#E65100").secondaryColor("#BF360C")
                .dateBarDrawable("card_orange_bg").borderDrawable("rounded_orange_border")
                .watermarkAlpha(0f).iconBg("#FFF3E0").iconText("Or")
                .iconTextColor("#E65100").sortOrder(6).builtIn(true).build());

        insert(db, ThemeConfig.builder("yellow", "Yellow Theme")
                .bgDrawable("yellow_bg").primaryColor("#FBC02D").secondaryColor("#E65100")
                .dateBarDrawable("card_yellow_bg").borderDrawable("rounded_yellow_border")
                .watermarkAlpha(0f).iconBg("#FFFDE7").iconText("Ye")
                .iconTextColor("#FBC02D").sortOrder(7).builtIn(true).build());

        insert(db, ThemeConfig.builder("green_lite", "Lite Green Theme")
                .bgDrawable("green_bg_new").primaryColor("#2E7D32").secondaryColor("#5D4037")
                .dateBarDrawable("btn_primary_bg").borderDrawable("rounded_green_border")
                .watermarkAlpha(0f).iconBg("#E8F5E9").iconText("Gr")
                .iconTextColor("#2E7D32").sortOrder(8).builtIn(true).build());

        insert(db, ThemeConfig.builder("red_new", "Red Theme")
                .bgDrawable("red").primaryColor("#2E7D32").secondaryColor("#5D4037")
                .dateBarDrawable("btn_primary_bg").borderDrawable("rounded_green_border")
                .watermarkAlpha(0f).iconBg("#E8F5E9").iconText("Gr")
                .iconTextColor("#2E7D32").sortOrder(8).builtIn(true).build());
    }

    private void insert(SQLiteDatabase db, ThemeConfig t) {
        db.insert(TABLE, null, toValues(t));
    }

    // ─── Public CRUD ─────────────────────────────────────────────────────────
    public List<ThemeConfig> getAllThemes() {
        List<ThemeConfig> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, null, null, null, null, COL_SORT + " ASC");
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public ThemeConfig getTheme(String themeKey) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, COL_KEY + "=?", new String[]{themeKey}, null, null, null);
        ThemeConfig t = null;
        if (c.moveToFirst()) t = fromCursor(c);
        c.close();
        return t;
    }

    public long insertTheme(ThemeConfig theme) {
        return getWritableDatabase().insert(TABLE, null, toValues(theme));
    }

    public long insertTheme(String themeKey, String displayName, String primaryColor) {
        ThemeConfig theme = ThemeConfig.builder(themeKey, displayName)
                .primaryColor(primaryColor)
                .secondaryColor(primaryColor)
                .sortOrder(100)
                .builtIn(false)
                .build();
        return insertTheme(theme);
    }

    public long addTheme(ThemeConfig t) {
        return insertTheme(t);
    }

    public int updateTheme(ThemeConfig t) {
        return getWritableDatabase().update(TABLE, toValues(t), COL_KEY + "=?",
                new String[]{t.getThemeKey()});
    }

    public int deleteTheme(String themeKey) {
        return getWritableDatabase().delete(TABLE, COL_KEY + "=? AND " + COL_BUILTIN + "=0",
                new String[]{themeKey});
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────
    private ContentValues toValues(ThemeConfig t) {
        ContentValues v = new ContentValues();
        v.put(COL_KEY, t.getThemeKey());
        v.put(COL_NAME, t.getDisplayName());
        v.put(COL_BG_COLOR, t.getBgColor());
        v.put(COL_BG_DRAWABLE, t.getBgDrawable());
        v.put(COL_PRIMARY, t.getPrimaryColor());
        v.put(COL_SECONDARY, t.getSecondaryColor());
        v.put(COL_DATEBAR_COLOR, t.getDateBarColor());
        v.put(COL_DATEBAR_DRAWABLE, t.getDateBarDrawable());
        v.put(COL_BORDER, t.getBorderDrawable());
        v.put(COL_HEADER, t.getHeaderDrawable());
        v.put(COL_FOOTER, t.getFooterDrawable());
        v.put(COL_WATERMARK, t.getWatermarkAlpha());
        v.put(COL_ICON_BG, t.getIconBg());
        v.put(COL_ICON_TEXT, t.getIconText());
        v.put(COL_ICON_TEXT_COLOR, t.getIconTextColor());
        v.put(COL_SORT, t.getSortOrder());
        v.put(COL_BUILTIN, t.isBuiltIn() ? 1 : 0);
        return v;
    }

    private ThemeConfig fromCursor(Cursor c) {
        ThemeConfig t = new ThemeConfig();
        t.setId(c.getInt(c.getColumnIndexOrThrow(COL_ID)));
        t.setThemeKey(c.getString(c.getColumnIndexOrThrow(COL_KEY)));
        t.setDisplayName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
        t.setBgColor(c.getString(c.getColumnIndexOrThrow(COL_BG_COLOR)));
        t.setBgDrawable(c.getString(c.getColumnIndexOrThrow(COL_BG_DRAWABLE)));
        t.setPrimaryColor(c.getString(c.getColumnIndexOrThrow(COL_PRIMARY)));
        t.setSecondaryColor(c.getString(c.getColumnIndexOrThrow(COL_SECONDARY)));
        t.setDateBarColor(c.getString(c.getColumnIndexOrThrow(COL_DATEBAR_COLOR)));
        t.setDateBarDrawable(c.getString(c.getColumnIndexOrThrow(COL_DATEBAR_DRAWABLE)));
        t.setBorderDrawable(c.getString(c.getColumnIndexOrThrow(COL_BORDER)));
        t.setHeaderDrawable(c.getString(c.getColumnIndexOrThrow(COL_HEADER)));
        t.setFooterDrawable(c.getString(c.getColumnIndexOrThrow(COL_FOOTER)));
        t.setWatermarkAlpha(c.getFloat(c.getColumnIndexOrThrow(COL_WATERMARK)));
        t.setIconBg(c.getString(c.getColumnIndexOrThrow(COL_ICON_BG)));
        t.setIconText(c.getString(c.getColumnIndexOrThrow(COL_ICON_TEXT)));
        t.setIconTextColor(c.getString(c.getColumnIndexOrThrow(COL_ICON_TEXT_COLOR)));
        t.setSortOrder(c.getInt(c.getColumnIndexOrThrow(COL_SORT)));
        t.setBuiltIn(c.getInt(c.getColumnIndexOrThrow(COL_BUILTIN)) == 1);
        return t;
    }
}