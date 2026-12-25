package com.qianjh.ryzen.framework.common.util;

import com.qianjh.ryzen.framework.common.dict.CycleUnit;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 *
 */
public final class DateTimeUtils {

    public static final DateTimeFormatter FORMATTER_DEFAULT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter FORMATTER_SIMPLE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    public static final String RANGE_SPLIT = "~";

    public static String format(LocalDateTime datetime, String format) {
        if (datetime == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return datetime.format(formatter);
    }

    /**
     * 格式化
     *
     * @param datetime  时间
     * @param formatter 格式器
     * @return 格式化后的字符串
     */
    public static String format(LocalDateTime datetime, DateTimeFormatter formatter) {
        return datetime.format(formatter);
    }

    /**
     * 格式化
     *
     * @param datetime 时间
     * @return 格式化后的字符串
     */
    public static String format(LocalDateTime datetime) {
        if (datetime == null) {
            return null;
        }
        return format(datetime, FORMATTER_DEFAULT);
    }

    /**
     * 获取偏移时间
     *
     * @param cycleUnit   周期单位
     * @param cycleOffset 周期偏移量
     * @return 时间
     */
    public static LocalDateTime getOffsetDateTime(CycleUnit cycleUnit, Integer cycleOffset) {
        if (cycleOffset == null) {
            cycleOffset = 0;
        }
        LocalDateTime now = LocalDateTime.now();
        return switch (cycleUnit) {
            case HOUR -> now.plusHours(cycleOffset);
            case DAY -> now.plusDays(cycleOffset);
            case WEEK -> now.plusWeeks(cycleOffset);
            case MONTH -> now.plusMonths(cycleOffset);
            case YEAR -> now.plusYears(cycleOffset);
        };
    }

    public static LocalDateTime parse(String time) {
        return parse(time, FORMATTER_DEFAULT);
    }

    public static LocalDateTime parse(String time, DateTimeFormatter formatter) {
        if (StringUtils.isBlank(time)) {
            return null;
        }
        return LocalDateTime.parse(time, formatter);
    }


    public static LocalDateTime getYesterdayStartTime() {
        return LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIDNIGHT);
    }

    public static LocalDateTime getYesterdayEndTime() {
        return LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX);
    }

    public static LocalDateTime getTodayStartTime() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
    }

    public static LocalDateTime getTodayEndTime() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
    }

    /**
     * 拆分范围日期时间
     *
     * @param range 2026-10-12 12:00:00~2026-10-22 22:00:21
     * @return Begin, End
     */
    public static Pair<LocalDateTime, LocalDateTime> splitRange(String range) {
        if (StringUtils.isBlank(range)) {
            return null;
        }
        String[] pair = range.split(RANGE_SPLIT);
        if (pair.length != 2) {
            return null;
        }
        return Pair.of(parse(pair[0]), parse(pair[1]));
    }

    /**
     * 时间差值在范围内
     *
     * @param a            时间A
     * @param b            时间B
     * @param milliseconds 毫秒范围
     * @return 是否
     */
    public static boolean betweenLte(LocalDateTime a, LocalDateTime b, long milliseconds) {
        Duration duration = Duration.between(a, b);
        return duration.toMillis() <= milliseconds;
    }

    /**
     * 时间差值在范围外
     *
     * @param a            时间A
     * @param b            时间B
     * @param milliseconds 毫秒范围
     * @return 是否
     */
    public static boolean betweenGt(LocalDateTime a, LocalDateTime b, long milliseconds) {
        Duration duration = Duration.between(a, b);
        return duration.toMillis() > milliseconds;
    }


    /**
     * 获取毫秒
     *
     * @param datetime 时间
     * @return 毫秒
     */
    public static Long getTime(LocalDateTime datetime) {
        if (datetime == null) {
            return null;
        }
        return datetime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 获取秒
     *
     * @param datetime 时间
     * @return 秒
     */
    public static Long getSecond(LocalDateTime datetime) {
        Long time = getTime(datetime);
        return time == null ? null : time / 1000;
    }

    /**
     * 毫秒转LocalDateTime
     *
     * @param millis 毫秒
     * @return LocalDateTime
     */
    public static LocalDateTime parseMillis(Long millis) {
        if (millis == null) {
            return null;
        }
        // 将毫秒数转换为 Instant
        Instant instant = Instant.ofEpochMilli(millis);
        // 获取系统默认时区
        ZoneId zoneId = ZoneId.systemDefault();
        // 将 Instant 转换为 LocalDateTime
        return LocalDateTime.ofInstant(instant, zoneId);
    }

    /**
     * 秒转毫秒
     *
     * @param seconds 秒
     * @return 毫秒
     */
    public static long secondToMilli(long seconds) {
        return seconds * 1000;
    }

    /**
     * 秒转LocalDateTime
     *
     * @param seconds 秒
     * @return LocalDateTime
     */
    public static LocalDateTime parseSecond(long seconds) {
        return parseMillis(secondToMilli(seconds));
    }
}
