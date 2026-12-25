package com.manas.flipkart.utils;

import java.util.regex.Pattern;

public final class TextUtils {

    private TextUtils() {
    }

    /** "₹1,23,456" -> 123456 */
    public static int parsePrice(String text) {
        return Integer.parseInt(text.substring(text.indexOf('₹') + 1).replaceAll("\\D", ""));
    }

    /** Straightens curly quotes and collapses whitespace so message checks are stable. */
    public static String normalize(String text) {
        return text.replaceAll("[‘’]", "'")
                .replaceAll("[“”]", "\"")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /** Case-insensitive match of a whole label, ignoring surrounding spaces. */
    public static Pattern exactIgnoreCase(String label) {
        return Pattern.compile("^\\s*" + Pattern.quote(label) + "\\s*$", Pattern.CASE_INSENSITIVE);
    }
}
