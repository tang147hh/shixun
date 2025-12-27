package util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateTimeUtil {
    private DateTimeUtil() {}

    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm";
    public static final String DATETIME_PATTERN_SECONDS = "yyyy-MM-dd HH:mm:ss";

    public static Date now() {
        return new Date();
    }

    public static Date parseDateTime(String date, String time) throws ParseException {
        if (date == null || time == null) {
            throw new ParseException("日期或时间为空", 0);
        }
        String val = date.trim() + " " + time.trim();
        return new SimpleDateFormat(DATETIME_PATTERN).parse(val);
    }

    public static String formatDateTime(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DATETIME_PATTERN_SECONDS).format(date);
    }
}
