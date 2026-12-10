package com.yabo.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.util.Calendar;
import java.util.Date;


public class DateUtils {
	// 判断选择的日期是否是今天
	public static boolean isToday(long time) {
		return isThisTime(time, "yyyy-MM-dd");
	}

	// 判断选择的日期是否是本周
	public static boolean isThisWeek(long time) {
		Calendar calendar = Calendar.getInstance();
		int currentWeek = calendar.get(Calendar.WEEK_OF_YEAR);
		calendar.setTime(new Date(time));
		int paramWeek = calendar.get(Calendar.WEEK_OF_YEAR);
		if (paramWeek == currentWeek) {
			return true;
		}
		return false;
	}

	// 判断选择的日期是否是本月
	public static boolean isThisMonth(long time) {
		return isThisTime(time, "yyyy-MM");
	}

	public static boolean isThisTime(long time, String pattern) {
		Date date = new Date(time);
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		String param = sdf.format(date);// 参数时间
		String now = sdf.format(new Date());// 当前时间
		if (param.equals(now)) {
			return true;
		}
		return false;
	}

	public static int countDays(Date date1, Date date2) {
		long start = date1.getTime();
		long end = date2.getTime();
		int day = (int) ((start - end) / (24 * 60 * 60 * 1000));
		return day;
	}

	/**
	 * 获取指定某一天的开始时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getDailyStartTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(timeStamp);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return sdf.format(calendar.getTimeInMillis());
	}

	/**
	 * 获取指定某一天的结束时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getDailyEndTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(timeStamp);
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		return sdf.format(calendar.getTimeInMillis());
	}

	/**
	 * 获取当月开始时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getMonthStartTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTimeInMillis(timeStamp);
		calendar.add(Calendar.YEAR, 0);
		calendar.add(Calendar.MONTH, 0);
		calendar.set(Calendar.DAY_OF_MONTH, 1);// 设置为1号,当前日期既为本月第一天
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return sdf.format(calendar.getTimeInMillis());
	}

	/**
	 * 获取当月的结束时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getMonthEndTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTimeInMillis(timeStamp);
		calendar.add(Calendar.YEAR, 0);
		calendar.add(Calendar.MONTH, 0);
		calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));// 获取当前月最后一天
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		return sdf.format(calendar.getTimeInMillis());
	}

	/**
	 * 获取当周的开始时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getWeekStartTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();
		calendar.setFirstDayOfWeek(Calendar.MONDAY);
		calendar.setTimeInMillis(timeStamp);

		calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return sdf.format(calendar.getTimeInMillis());

	}

	/**
	 * 获取当周的结束时间戳
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getWeekEndTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();
		calendar.setFirstDayOfWeek(Calendar.MONDAY);
		calendar.setTimeInMillis(timeStamp);

		calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		return sdf.format(calendar.getTimeInMillis());

	}

	/**
	 * 获取季度的第一天或最后一天
	 * 
	 * @param quarters 0本季度 1下季度 -1 上季度 以此类推
	 * @param isFirst  true 开始时间 false 结束时间
	 * @return
	 */
	public static String getStartOrEndDayOfQuarter(long quarters, Boolean isFirst) {

		LocalDate resDate = LocalDate.now().plusMonths(quarters * 3);
		Month month = resDate.getMonth();
		Month firstMonthOfQuarter = month.firstMonthOfQuarter();
		Month endMonthOfQuarter = Month.of(firstMonthOfQuarter.getValue() + 2);
		if (isFirst) {
			resDate = LocalDate.of(resDate.getYear(), firstMonthOfQuarter, 1);
			return resDate.toString() + " 00:00:00";
		} else {
			resDate = LocalDate.of(resDate.getYear(), endMonthOfQuarter,
					endMonthOfQuarter.length(resDate.isLeapYear()));
			return resDate.toString() + " 23:59:59";
		}

	}

	/**
	 * 获取上月开始时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getBackMonthStartTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTimeInMillis(timeStamp);
		calendar.add(Calendar.YEAR, 0);
		calendar.add(Calendar.MONTH, -1);
		calendar.set(Calendar.DAY_OF_MONTH, 1);// 设置为1号,当前日期既为本月第一天
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return sdf.format(calendar.getTimeInMillis());
	}

	/**
	 * 获取上月的结束时间
	 * 
	 * @param timeStamp
	 * @return
	 */
	public static String getBackMonthEndTime(Long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTimeInMillis(timeStamp);
		calendar.add(Calendar.YEAR, 0);
		calendar.add(Calendar.MONTH, -1);
		calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));// 获取当前月最后一天
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		return sdf.format(calendar.getTimeInMillis());
	}

	public static String getLastQuarterEnd(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTime(date);
		calendar.set(Calendar.MONTH, ((int) calendar.get(Calendar.MONTH) / 3 - 1) * 3 + 2);
		calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
		calendar.set(Calendar.HOUR_OF_DAY, calendar.getActualMaximum(Calendar.HOUR_OF_DAY));
		calendar.set(Calendar.MINUTE, calendar.getActualMaximum(Calendar.MINUTE));
		calendar.set(Calendar.SECOND, calendar.getActualMaximum(Calendar.SECOND));
		calendar.set(Calendar.MILLISECOND, calendar.getActualMaximum(Calendar.MILLISECOND));
		return sdf.format(calendar.getTimeInMillis());
	}

	public static String getLastQuarterStart(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTime(date);
		calendar.set(Calendar.MONTH, ((int) calendar.get(Calendar.MONTH) / 3 - 1) * 3);
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return sdf.format(calendar.getTimeInMillis());
	}

	public static String getQuarterEnd(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTime(date);
		int month = calendar.get(Calendar.MONTH);
		calendar.set(Calendar.MONTH, (month + 3) / 3 * 3);
		calendar.set(Calendar.DATE, 1);
		return sdf.format(new Date(calendar.getTime().getTime() - 24 * 60 * 60 * 1000));
	}

	public static String getQuarterStart(Date date) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.setTime(date);
		int month = calendar.get(Calendar.MONTH);
		calendar.set(Calendar.MONTH, month / 3 * 3);
		calendar.set(Calendar.DATE, 1);
		return sdf.format(calendar.getTime());
	}

	public static String getYesterTime(String t) {
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.set(Calendar.HOUR_OF_DAY, -24);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		return sdf.format(calendar.getTime()) + t;
	}

	public static String getTodayTime(String t) {
		Calendar calendar = Calendar.getInstance();// 获取当前日期
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		return sdf.format(calendar.getTime()) + t;
	}

//	public static HSSFWorkbook exportAllAssess() {
//
//      File file = new File("C:/Users/xinzhao/Downloads/NAT申请.xlsx");
//      HSSFWorkbook workbook = null;
//      if(file.exists()) {    //文件存在
//          try {//创建workbook
//              workbook = new HSSFWorkbook(new FileInputStream(file));
//          }catch(Exception e){
//              e.printStackTrace();
//          }
//      }
//      return workbook;
//  }
	public static void main(String[] args) throws ParseException {
		
		String t1 = getYesterTime(" 06:00:00");
		String t2 = getTodayTime(" 05:59:59");
		System.out.println(t1);
		System.out.println(t2);
	}
	
}
