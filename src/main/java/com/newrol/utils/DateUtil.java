package com.newrol.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import com.newrol.form.TipoSeccionEnum;

public class DateUtil {
	//Ver que los dias y meses devuelvan con 0 adelante si es 1 character
	public static String  getDay(String dateToTransform) throws ParseException{
		Calendar cal=dateToString(dateToTransform);
		int day=cal.get(Calendar.DAY_OF_MONTH);
		String finalDayFormat = String.format("%02d",day);
		return finalDayFormat;
	}
	public static String  getMonth(String dateToTransform) throws ParseException{
		
		Calendar cal=dateToString(dateToTransform);
		int month=cal.get(Calendar.MONTH);
		String finalMonthFormat = String.format("%02d",month+1);
		return finalMonthFormat;
	}
	public static String  getYear(String dateToTransform) throws ParseException{
		Calendar cal=dateToString(dateToTransform);
		int year=cal.get(Calendar.YEAR);
		return Integer.toString(year);
	}
	public static String  getHora(String time) throws ParseException{
		String[] timeSeparated = time.split(":");
		return timeSeparated[0];
	}
	public static String  getMinuto(String time) throws ParseException{
		String[] timeSeparated = time.split(":");
		return timeSeparated[1];
	}
	private static Calendar dateToString(String dateToTransform) throws ParseException{
		SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
		Date date = formatter.parse(dateToTransform);
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		return cal;
		
	}

}
