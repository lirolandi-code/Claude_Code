package com.newrol.form;

public class RowSelected {
	String cursorY;
	String cursorX;
	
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
	@Override
	public String toString() {
		return "RowSelected [cursorY=" + cursorY + ", cursorX=" + cursorX + "]";
	}

}
