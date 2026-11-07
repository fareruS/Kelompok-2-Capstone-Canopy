package config;

import java.util.Locale;

/**
 * Konfigurasi konstanta global aplikasi CanopyONE.
 */
public final class Constants {
    private Constants() {}

    // Ambang batas persentase hasil tidak layak (%)
    public static final double AMBANG_BAIK = 5.0;
    public static final double AMBANG_CUKUP = 10.0;

    // Batasan validasi tahun tanam
    public static final int TAHUN_TANAM_MIN = 1900;

    // Keamanan dan limitasi login
    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final long LOCKOUT_DURATION_MS = 15 * 60 * 1000L; // 15 menit

    /**
     * Enum pemetaan status evaluasi panen antara tampilan UI dan nilai penyimpanan DB.
     */
    public enum StatusEvaluasi {
        PROSES("Proses", "diproses"),
        SELESAI("Selesai", "selesai"),
        PENDING("Pending", "pending");

        private final String uiDisplay;
        private final String dbValue;

        StatusEvaluasi(String uiDisplay, String dbValue) {
            this.uiDisplay = uiDisplay;
            this.dbValue = dbValue;
        }

        public String getUiDisplay() { return uiDisplay; }
        public String getDbValue() { return dbValue; }

        public static StatusEvaluasi fromString(String text) {
            if (text == null) return PROSES;
            String clean = text.trim().toLowerCase(Locale.ROOT);
            switch (clean) {
                case "selesai":
                    return SELESAI;
                case "pending":
                    return PENDING;
                case "proses":
                case "diproses":
                default:
                    return PROSES;
            }
        }
    }

    public static String toUiStatus(String status) {
        return StatusEvaluasi.fromString(status).getUiDisplay();
    }

    public static String toDbStatus(String status) {
        return StatusEvaluasi.fromString(status).getDbValue();
    }
}

