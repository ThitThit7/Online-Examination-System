package com.example.examproject;

import java.sql.Date;
import java.text.SimpleDateFormat;

public class DateUtil {
    public static String formatDate(Date date) {
        if (date == null) return "—";
        return new SimpleDateFormat("dd-MM-yyyy").format(date);
    }

    public static String formatYear(String year) {
        if (year == null || year.isBlank()) return "-";

        switch (year.trim()) {
            case "1":
                return "1st Year";
            case "2":
                return "2nd Year";
            case "3":
                return "3rd Year";
            case "4":
                return "4th Year";
            default:
                return year;
        }
    }
}
