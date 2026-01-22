package com.amc.common.iotdb.constant;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class DateConstant {

    /**
     * 时间表达式，精确到毫秒
     */
    public static final SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.sss");

    /**
     * 时间表达式，精确到秒
     */
    public static final SimpleDateFormat DF_S = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 时间表达式，精确到毫秒
     */
    public static final SimpleDateFormat DF_N = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

    /**
     * 时间表达式，精确到纳秒
     */
    public static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.nnnnnnnnn");

    /**
     * 时间表达式，精确到秒
     */
    public static final DateTimeFormatter FT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 时间表达式，精确到毫秒
     */
    public static final DateTimeFormatter FT_S = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    /**
     * 初始化的表
     */
    public static volatile List<String> TABLE_NAMES = new ArrayList<>();
}
