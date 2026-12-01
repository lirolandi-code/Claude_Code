package com.newrol.form;

public class GapFormField {
	String cursorY;
	String cursorX;
	String text;
	String type;
	String value;
	String length;
	String tipoDato;
	private int id;
	private String descripcion;
	private boolean esF4Especial;
	private String codigoLookup;
	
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
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public String getLength() {
		return length;
	}
	public void setLength(String length) {
		this.length = length;
	}
	public String getTipoDato() {
		return tipoDato;
	}
	public void setTipoDato(String tipoDato) {
		this.tipoDato = tipoDato;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	@Override
	public String toString() {
		return "GapFormField [cursorY=" + cursorY + ", cursorX=" + cursorX + ", text=" + text + ", type=" + type
				+ ", value=" + value + ", length=" + length + ", tipoDato=" + tipoDato + ", id=" + id + ", descripcion="
				+ descripcion + "]";
	}
	public boolean isEsF4Especial() {
		return esF4Especial;
	}
	public void setEsF4Especial(boolean esF4Especial) {
		this.esF4Especial = esF4Especial;
	}
	public String getCodigoLookup() {
		return codigoLookup;
	}
	public void setCodigoLookup(String codigoLookup) {
		this.codigoLookup = codigoLookup;
	}

}
