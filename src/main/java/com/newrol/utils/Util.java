package com.newrol.utils;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Properties;


public class Util {
	public static Properties getPropertiess() {
		Properties properties = new Properties();

		//String propertyFolder = "/properties";
		InputStream is = null;
		is  = Util.class.getClassLoader().getResourceAsStream("svWeb.properties");
		try {
			properties.load(is);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return properties;

	}
}
