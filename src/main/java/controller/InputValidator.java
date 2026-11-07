package controller;

import config.Constants;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.LocalDate;

public class InputValidator {

    public static boolean isValidString(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Menyeragamkan pemisah desimal: mengganti koma (,) menjadi titik (.).
     */
    public static String normalizeNumberInput(String str) {
        if (str == null) return "";
        return str.trim().replace(',', '.');
    }

    public static boolean isPositiveNumber(String str) {
        if (!isValidString(str)) return false;
        String normalized = normalizeNumberInput(str);
        if (!normalized.matches("^\\d+(\\.\\d+)?$")) return false;
        try {
            double val = Double.parseDouble(normalized);
            return Double.isFinite(val) && val > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isNonNegativeNumber(String str) {
        if (!isValidString(str)) return false;
        String normalized = normalizeNumberInput(str);
        if (!normalized.matches("^\\d+(\\.\\d+)?$")) return false;
        try {
            double val = Double.parseDouble(normalized);
            return Double.isFinite(val) && val >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidInteger(String str) {
        if (!isValidString(str)) return false;
        String val = str.trim();
        if (!val.matches("^\\d+$")) return false;
        try {
            Integer.parseInt(val);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidDate(String dateStr) {
        if (!isValidString(dateStr)) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        String value = dateStr.trim();
        ParsePosition position = new ParsePosition(0);
        return sdf.parse(value, position) != null && position.getIndex() == value.length();
    }

    /**
     * Memvalidasi format tanggal YYYY-MM-DD dan memastikan tanggal tidak di masa depan (<= hari ini).
     */
    public static boolean isValidPastOrTodayDate(String dateStr) {
        if (!isValidDate(dateStr)) return false;
        try {
            LocalDate date = LocalDate.parse(dateStr.trim());
            return !date.isAfter(LocalDate.now());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Memvalidasi tahun tanam 4 digit dengan rentang 1900 s.d. tahun berjalan.
     */
    public static boolean isValidTahunTanam(String yearStr) {
        if (!isValidString(yearStr)) return false;
        String val = yearStr.trim();
        if (!val.matches("^\\d{4}$")) return false;
        try {
            int year = Integer.parseInt(val);
            int currentYear = LocalDate.now().getYear();
            return year >= Constants.TAHUN_TANAM_MIN && year <= currentYear;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidDateRange(String startDate, String endDate) {
        return isValidDate(startDate) && isValidDate(endDate)
                && startDate.trim().compareTo(endDate.trim()) <= 0;
    }

    public static boolean isValidOptionalDateRange(String startDate, String endDate) {
        String start = startDate == null ? "" : startDate.trim();
        String end = endDate == null ? "" : endDate.trim();
        if (!start.isEmpty() && !isValidDate(start)) return false;
        if (!end.isEmpty() && !isValidDate(end)) return false;
        return start.isEmpty() || end.isEmpty() || start.compareTo(end) <= 0;
    }

    public static double parseDoubleSafe(String str, double defaultVal) {
        try {
            return Double.parseDouble(normalizeNumberInput(str));
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static int parseIntSafe(String str, int defaultVal) {
        try {
            return Integer.parseInt(str.trim());
        } catch (Exception e) {
            return defaultVal;
        }
    }

    public static boolean isValidKodeBlok(String kode) {
        if (!isValidString(kode)) return false;
        return kode.trim().matches("^[A-Za-z0-9_-]{3,10}$");
    }

    public static void validateKodeBlok(String kode) throws IllegalArgumentException {
        if (!isValidString(kode)) {
            throw new IllegalArgumentException("Kode blok lahan wajib diisi!");
        }
        String clean = kode.trim();
        if (!clean.matches("^[A-Za-z0-9_-]{3,10}$")) {
            throw new IllegalArgumentException("Format kode blok tidak valid! Gunakan 3-10 karakter (huruf, angka, '-', '_', tanpa spasi). Contoh: SW001 atau KR001.");
        }
    }
}
