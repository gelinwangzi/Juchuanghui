package com.juchuanghui.common;

/**
 * @program: 公共的静态变量
 * @description:
 * @author zdj
 * @create: 2022-02-21
 **/
public class Constant {
    /******************************  数字常量  ******************************/
    public final static int NEGATIVE = -1;
    public final static int ZERO = 0;
    public final static int ONE = 1;
    public final static int TWO = 2;
    public final static int THREE = 3;
    public final static int FOUR = 4;
    public final static int FIVE = 5;
    public final static int SIX = 6;
    public final static int SEVEN = 7;
    public final static int EIGHT = 8;
    public final static int NINE = 9;
    public final static int TEN = 10;
    public final static int ELEVEN = 11;
    public final static int TWELVE = 12;
    public final static int THIRTEEN = 13;
    public final static int FOURTEEN = 14;
    public final static int FIFTEEN = 15;
    public final static int SIXTEEN = 16;
    public final static int SEVENTEEN = 17;
    public final static int EIGHTEEN = 18;
    public final static int NINETEEN = 19;
    public final static int TWENTY = 20;
    public final static int ONETHOUSAND = 1000;

    /****************** 缓存时间(返回单位：秒) ****************/
    // 15秒
    public final static int  FIFTEEN_SECOND = 15;
    // 30秒
    public final static int  THIRTY_SECOND = 30;
    // 一分钟
    public final static int  ONE_MINUTE = 60;
    // 半小时
    public final static int HALF_HOUR = 60 * 30;
    // 一小时
    public final static int ONE_HOUR = 60 * 60;
    // 一天
    public final static int ONE_DAY = 60 * 60 * 24;
    // 一周
    public final static int ONE_WEEK_FIVE = 60 * 60 * 24 * 5;
    // 一星期
    public final static int ONE_WEEK_SEVEN = 60 * 60 * 24 * 7;
    // 30天
    public final static int ONE_MONTH = 60 * 60 * 24 * 30;
    // 半年
    public final static int HALF_YEAR = 60 * 60 * 24 * 30 * 6;
    // 一年
    public final static int ONE_YEAR = 60 * 60 * 24 * 30 * 12;
    // 3年
    public final static int THREE_YEAR = 60 * 60 * 24 * 30 * 12 * 3;
    // 5年
    public final static int FIVE_YEAR = 60 * 60 * 24 * 30 * 12 * 5;
    // 10年
    public final static int TEN_YEAR = 60 * 60 * 24 * 30 * 12 * 10;

    /****************** 时间转化(返回单位：分钟) ****************/
    // 1毫秒 = 多少分钟
    public final static double ONE_MILLISECOND_MINUTE = 0.0000166666666667;

    /****************** redis key ****************/
    // 发送短信的key
    public final static String USER_PHONE_SMS_CODE = "jch:user-phone:sms-code:";
}
