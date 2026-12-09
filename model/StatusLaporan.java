package model;

import java.util.Locale;

public enum StatusLaporan {
    MENUNGGU, PROSES_VERIFIKASI, SEDANG_DITANGANI, SELESAI, DITOLAK;
    public static StatusLaporan parse(String value) {
        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
