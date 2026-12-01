package com.newrol.form;

import java.math.BigInteger;

public class UsuarioAccesosVistaForm {
	
	private int idUsuario; 
	private int idMenuItem;
	private int idPortal; 
	private BigInteger cantidadAccesos;
	private String menuItemNombre;
	
	public int getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(int idUsuario) {
		this.idUsuario = idUsuario;
	}
	public int getIdMenuItem() {
		return idMenuItem;
	}
	public void setIdMenuItem(int idMenuItem) {
		this.idMenuItem = idMenuItem;
	}
	public int getIdPortal() {
		return idPortal;
	}
	public void setIdPortal(int idPortal) {
		this.idPortal = idPortal;
	}
	public BigInteger getCantidadAccesos() {
		return cantidadAccesos;
	}
	public void setCantidadAccesos(BigInteger cantidadAccesos) {
		this.cantidadAccesos = cantidadAccesos;
	}
	public String getMenuItemNombre() {
		return menuItemNombre;
	}
	public void setMenuItemNombre(String menuItemNombre) {
		this.menuItemNombre = menuItemNombre;
	}

	
}
