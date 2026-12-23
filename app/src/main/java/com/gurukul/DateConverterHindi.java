package com.gurukul;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateConverterHindi {
    private static final String[] DAYS_HINDI = {
            "रविवार",
            "सोमवार",
            "मंगलवार",
            "बुधवार",
            "गुरुवार",
            "शुक्रवार",
            "शनिवार"
    };

    private static final String[] MONTHS_HINDI = {
            "जनवरी",
            "फ़रवरी",
            "मार्च",
            "अप्रैल",
            "मई",
            "जून",
            "जुलाई",
            "अगस्त",
            "सितंबर",
            "अक्टूबर",
            "नवंबर",
            "दिसंबर"
    };

    public static String convertToHindi(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return "";
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdf.parse(dateStr);

            if (date == null) {
                return dateStr;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
            int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
            int month = calendar.get(Calendar.MONTH);
            int year = calendar.get(Calendar.YEAR);
            String dayNameHindi = DAYS_HINDI[dayOfWeek];
            String monthNameHindi = MONTHS_HINDI[month];
            return dayNameHindi + " " + dayOfMonth + " " + monthNameHindi + " " + year;
        } catch (ParseException e) {
            e.printStackTrace();
            return dateStr;
        }
    }

    /**
     * Alternative method supporting multiple date formats
     */
    public static String convertToHindiFlexible(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return "";
        }

        // Try different date formats
        String[] formats = {"dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd"};

        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.getDefault());
                Date date = sdf.parse(dateStr);

                if (date != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date);

                    int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
                    int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
                    int month = calendar.get(Calendar.MONTH);
                    int year = calendar.get(Calendar.YEAR);

                    String dayNameHindi = DAYS_HINDI[dayOfWeek];
                    String monthNameHindi = MONTHS_HINDI[month];

                    return dayNameHindi + " " + dayOfMonth + " " + monthNameHindi + " " + year;
                }
            } catch (ParseException e) {
                // Try next format
                continue;
            }
        }

        return dateStr; // Return original if all formats fail
    }
}