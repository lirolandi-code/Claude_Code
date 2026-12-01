package com.newrol.form;

public class Search {
	String cursorY;
	String cursorX;
	String name;
	String value="";
	boolean hasLook;
	public String getCursorY() {
		return cursorY;
	}
	public void setCursorY(String cursorY) {
		this.cursorY = cursorY;
	}
	public String getCursorX() {
		return cursorX;
	}
	public void setCursorX(String cursorX) {
		this.cursorX = cursorX;
	}
	public String getValue() {
		return value;
	}
	public void setText(String value) {
		this.value = value;
	}
	public boolean isHasLook() {
		return hasLook;
	}
	public void setHasLook(boolean hasLook) {
		this.hasLook = hasLook;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setValue(String value) {
		this.value = value;
	}
	

}
