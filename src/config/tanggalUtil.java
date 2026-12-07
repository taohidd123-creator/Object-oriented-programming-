package config;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Konversi tanggal Java <-> teks SQLite (yyyy-MM-dd).
 * SQLite menyimpan tanggal sebagai teks, jadi jangan pakai ResultSet.getDate().
 */
public class tanggalUtil {

    public static String toSql(Date tanggal) {
        if (tanggal == null) {
            return null;
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(tanggal);
    }

    public static Date fromSql(String teks) {
        if (teks == null || teks.length() < 10) {
            return null;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(teks.substring(0, 10));
        } catch (java.text.ParseException e) {
            return null;
        }
    }
}
