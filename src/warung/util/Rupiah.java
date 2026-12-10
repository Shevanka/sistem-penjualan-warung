package warung.util;

import java.util.Locale;

/**
 * Format angka ke Rupiah dan gram ke kilogram untuk tampilan.
 */
public final class Rupiah {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private Rupiah() {
    }

    public static String format(long nominal) {
        return "Rp" + String.format(ID, "%,d", nominal);
    }

    /** 2500 gram -> "2,5 kg" */
    public static String kg(int gram) {
        return String.format(ID, "%.1f kg", gram / 1000.0);
    }
}
