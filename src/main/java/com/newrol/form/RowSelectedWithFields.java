package com.newrol.form;

import java.util.List;

public class RowSelectedWithFields {
	String cursorY;
	String cursorX;
	List<GapFormField> fields;
	
	
	public List<GapFormField> getFields() {
		return fields;
	}
	public void setFields(List<GapFormField> fields) {
		this.fields = fields;
	}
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
