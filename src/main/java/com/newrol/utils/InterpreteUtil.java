package com.newrol.utils;

import java.text.ParseException;
import java.util.Calendar;

public class InterpreteUtil {
	//Se agregan al String la cantidad necesaria de espacios hasta que el tamanio sea igual a totalSize
	public static String  getStringWithExtraSpaces(String value,int totalSize) {
		String paddedString = String.format("%-"+String.valueOf(totalSize)+"s", value);
		return paddedString;
	}
}
