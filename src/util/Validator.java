package util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Cac ham kiem tra du lieu dau vao; nem AppException khi sai. */
public final class Validator {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Pattern CODE = Pattern.compile("[A-Za-z0-9_\\-]+");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\s().\\-]{6,20}$");

    private Validator() {
    }

    public static String required(String value, String label, int maxLen) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) {
            throw new AppException(label + " không được để trống.");
        }
        return maxLength(v, label, maxLen);
    }

    /** Tra ve null neu rong. */
    public static String optional(String value, String label, int maxLen) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) {
            return null;
        }
        return maxLength(v, label, maxLen);
    }

    private static String maxLength(String v, String label, int maxLen) {
        if (v.length() > maxLen) {
            throw new AppException(label + " tối đa " + maxLen + " ký tự.");
        }
        return v;
    }

    public static String code(String value, String label, int maxLen) {
        String v = required(value, label, maxLen);
        if (!CODE.matcher(v).matches()) {
            throw new AppException(label + " chỉ gồm chữ, số, dấu gạch ngang hoặc gạch dưới (không dấu, không khoảng trắng).");
        }
        return v;
    }

    public static String email(String value, String label) {
        String v = optional(value, label, 100);
        if (v != null && !EMAIL.matcher(v).matches()) {
            throw new AppException(label + " không hợp lệ.");
        }
        return v;
    }

    public static String phone(String value, String label) {
        String v = optional(value, label, 20);
        if (v != null && !PHONE.matcher(v).matches()) {
            throw new AppException(label + " không hợp lệ.");
        }
        return v;
    }

    public static int integer(String text, String label) {
        try {
            return Integer.parseInt(text == null ? "" : text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new AppException(label + " phải là số nguyên hợp lệ.");
        }
    }

    public static int nonNegativeInt(String text, String label) {
        int v = integer(text, label);
        if (v < 0) {
            throw new AppException(label + " không được âm.");
        }
        return v;
    }

    public static BigDecimal money(String text, String label) {
        BigDecimal v;
        try {
            v = new BigDecimal((text == null ? "" : text.trim()).replace(",", ""));
        } catch (NumberFormatException e) {
            throw new AppException(label + " phải là số hợp lệ.");
        }
        if (v.signum() < 0) {
            throw new AppException(label + " không được âm.");
        }
        if (v.scale() > 2 || v.precision() - v.scale() > 13) {
            throw new AppException(label + " vượt quá giới hạn (tối đa 13 chữ số nguyên, 2 số lẻ).");
        }
        return v;
    }

    public static LocalDate date(String text, String label) {
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new AppException(label + " phải có dạng dd/MM/yyyy.");
        }
    }

    /** Rong -> null. */
    public static LocalDate optionalDate(String text, String label) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return date(text, label);
    }

    public static LocalDateTime dateTime(String text, String label) {
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new AppException(label + " phải có dạng dd/MM/yyyy HH:mm.");
        }
    }
}
