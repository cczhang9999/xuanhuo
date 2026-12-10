package com.yabo.util;

import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.TimeZone;

public class DateFormateUtil {
	public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

	public static String YYYY_MM_DD = "yyyy-MM-dd";

	public static String YYYYMMDD = "yyyyMMdd";

	public static final String YYYY_MM_DD_T_HH_MM_SS_SSS_Z = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

	public static final String YYYY_MM_DD_T_HH_MM_SS_XXX = "yyyy-MM-dd'T'HH:mm:ssXXX";

	private static String[] parsePatterns = {YYYY_MM_DD,YYYY_MM_DD_HH_MM_SS,YYYY_MM_DD_T_HH_MM_SS_SSS_Z,YYYY_MM_DD_T_HH_MM_SS_XXX,"yyyy-MM-dd'T'HH:mm:ss","yyyy-MM-dd'T'HH:mm:ss.SSS"};

	/**
	 * 当前时间转换LocalDateTime，同时转换TimeZone
	 *
	 * @return
	 */
	public static LocalDateTime getLocalDateNow() {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
		String gmt08DateTime = dateFormat.format(new Date());
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		LocalDateTime ldt = LocalDateTime.parse(gmt08DateTime, df);
		return ldt;
	}

	/**
	 * 当前时间转换LocalDateTime，同时转换TimeZone
	 *
	 * @return
	 */
	public static LocalDateTime getLocalDateStr(Date date) {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
		String gmt08DateTime = dateFormat.format(date);
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		LocalDateTime ldt = LocalDateTime.parse(gmt08DateTime, df);
		return ldt;
	}

	/**
	 * 转换TimeZone
	 *
	 * @return
	 * @throws ParseException
	 */
	public static String getTimeZoneDateStr(String repeat) throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// 小写的mm表示的是分钟
		java.util.Date date = sdf.parse(repeat);
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
		String time = dateFormat.format(date);
		return time;
	}

	public static final String getTime() {
		return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
	}

	public static final String dateTimeNow(final String format) {
		return parseDateToStr(format, new Date());
	}

	public static final String parseDateToStr(final String format, final Date date) {
		return new SimpleDateFormat(format).format(date);
	}
	public static Date asDate(LocalDateTime localDateTime) {
		return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
	}
	/**
	 * 获取月份时间轴
	 * @param minMonth
	 * @return
	 */
	public static List<String> getTimeAxis(Date minMonth){
		GregorianCalendar gc =new GregorianCalendar();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
		List<String> monthes = new ArrayList<String>();
		monthes.add(sdf.format(minMonth));
		gc.setTime(minMonth);
		Date now = new Date();
		while(Long.valueOf(sdf.format(gc.getTime())) < Long.valueOf(sdf.format(now))) {
			gc.add(2, 1);
			monthes.add(sdf.format(gc.getTime()));
		}

		return monthes;
	}


	/**
	 * 获取天数时间轴
	 * @param minMonth
	 * @return
	 */
	public static List<String> getTimeAxisDay(Date minMonth){
		GregorianCalendar gc =new GregorianCalendar();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		List<String> monthes = new ArrayList<String>();
		monthes.add(sdf.format(minMonth));
		gc.setTime(minMonth);
		Date now = new Date();
		while(Long.valueOf(sdf.format(gc.getTime())) < Long.valueOf(sdf.format(now))) {
			gc.add(Calendar.DATE, 1);
			monthes.add(sdf.format(gc.getTime()));
		}

		return monthes;
	}
	/**
	 * 指定开始和结束时间，获取天数时间轴
	 * @param minMonth
	 * @return
	 */
	public static List<String> getTimeAxisDay(Date minMonth,Date maxMonth){
		GregorianCalendar gc =new GregorianCalendar();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		List<String> monthes = new ArrayList<String>();
		monthes.add(sdf.format(minMonth));
		gc.setTime(minMonth);
		//Date now = new Date();
		while(Long.valueOf(sdf.format(gc.getTime())) < Long.valueOf(sdf.format(maxMonth))) {
			gc.add(Calendar.DATE, 1);
			monthes.add(sdf.format(gc.getTime()));
		}

		return monthes;
	}
	//获取本月第一天零点零分零秒
	public static Date getMonthFirstDay(){
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.set(Calendar.DAY_OF_MONTH,1);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND,0);
		calendar.add(Calendar.MONTH,0);
		return calendar.getTime();
	}

	/**
	 * String 转 localdatetime YYYY_MM_DD_T_HH_MM_SS_XXX, YYYY_MM_DD_HH_MM_SS
	 * @param date
	 * @return
	 */
	public static LocalDateTime parseStringToLocalDateTime(String date){
		try {
			Date parseDate = DateUtils.parseDate(date,parsePatterns);
			return parseDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
		}catch (ParseException e){
			return null;
		}
	}

	/**
	 * String 转 localdatetime YYYY_MM_DD_T_HH_MM_SS_XXX, YYYY_MM_DD_HH_MM_SS
	 * @param date
	 * @return
	 */
	public static Date parseStringToDate(String date){
		try {
			return DateUtils.parseDate(date,parsePatterns);
		}catch (ParseException e){
			return null;
		}
	}

	/**
	 * 将秒数转换为日时分秒，
	 * @param second
	 * @return
	 */
	public static String secondToTime(long second){
		long days = second / 86400;            //转换天数
		second = second % 86400;            //剩余秒数
		long hours = second / 3600;            //转换小时
		second = second % 3600;                //剩余秒数
		long minutes = second /60;            //转换分钟
		second = second % 60;                //剩余秒数
		if(days>0){
			return days + "天" + hours + "小时" + minutes + "分" + second + "秒";
		}else if(hours>0){
			return hours + "小时" + minutes + "分" + second + "秒";
		}else if(minutes>0) {
			return minutes + "分" + second + "秒";
		}else {
			return second + "秒";
		}
	}

}
