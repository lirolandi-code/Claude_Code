package com.newrol.form;

import java.util.List;

public class MenuItemForm {
	

	private int id;
	private String nombre; 
	private String descripcion;
	private String muestraMenu;
	private String call;
	private String url;
	private String urlDestino;
	private String nombreMenu;
	private Integer idMenu;
	private MenuForm menu;
	private Integer idSubMenu;
	private List<MenuItemListadoForm> menuesItemListado;
	private List<MenuItemListadoForm> menuesContextual;

	private int posicion;
	private int idServicio;
	private String codigoServicio;
	private String administrafotoengap;
	private String activo;
	private String loginInfinite;
	
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public String getMuestraMenu() {
		return muestraMenu;
	}
	public void setMuestraMenu(String muestraMenu) {
		this.muestraMenu = muestraMenu;
	}
	public String getCall() {
		return call;
	}
	public void setCall(String call) {
		this.call = call;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public String getUrlDestino() {
		return urlDestino;
	}
	public void setUrlDestino(String urlDestino) {
		this.urlDestino = urlDestino;
	}
	public String getNombreMenu() {
		return nombreMenu;
	}
	public void setNombreMenu(String nombreMenu) {
		this.nombreMenu = nombreMenu;
	}
	public Integer getIdMenu() {
		return idMenu;
	}
	public void setIdMenu(Integer idMenu) {
		this.idMenu = idMenu;
	}
	public MenuForm getMenu() {
		return menu;
	}
	public void setMenu(MenuForm menu) {
		this.menu = menu;
	}
	public int getIdServicio() {
		return idServicio;
	}
	public void setIdServicio(int idServicio) {
		this.idServicio = idServicio;
	}
	public int getPosicion() {
		return posicion;
	}
	public void setPosicion(int posicion) {
		this.posicion = posicion;
	}
	public Integer getIdSubMenu() {
		return idSubMenu;
	}
	public void setIdSubMenu(Integer idSubMenu) {
		this.idSubMenu = idSubMenu;
	}
	public List<MenuItemListadoForm> getMenuesItemListado() {
		return menuesItemListado;
	}
	public void setMenuesItemListado(List<MenuItemListadoForm> menuesItemListado) {
		this.menuesItemListado = menuesItemListado;
	}
	public List<MenuItemListadoForm> getMenuesContextual() {
		return menuesContextual;
	}
	public void setMenuesContextual(List<MenuItemListadoForm> menuesContextual) {
		this.menuesContextual = menuesContextual;
	}
	public String getAdministrafotoengap() {
		return administrafotoengap;
	}
	public void setAdministrafotoengap(String administrafotoengap) {
		this.administrafotoengap = administrafotoengap;
	}
	public String getActivo() {
		return activo;
	}
	public void setActivo(String activo) {
		this.activo = activo;
	}
	public String getCodigoServicio() {
		return codigoServicio;
	}
	public void setCodigoServicio(String codigoServicio) {
		this.codigoServicio = codigoServicio;
	}

	public String getLoginInfinite() {
		return loginInfinite;
	}

	public void setLoginInfinite(String loginInfinite) {
		this.loginInfinite = loginInfinite;
	}
}
