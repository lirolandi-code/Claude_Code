package com.newrol.model;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity(name="menuitems")
public class MenuItem {

	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 

 
	@Column(name = "descripcion")
	private String descripcion;
	
	@Column(name = "posicion")
	private int posicion;
	
	@Column(name = "callsv")
	private String call;
	
	@Column(name = "url")
	private String url;
	
	@Column(name = "urlDestino")
	private String urlDestino;
	
	@Column(name = "idSubMenu")
	private Integer idSubMenu;
	
	@OneToOne()
	@JoinColumn(name = "idMenu")
	private Menu menu;
	
	@OneToOne()
	@JoinColumn(name = "idServicio")
	private Servicio servicio;
	
	@Column(name = "activo")
	private String activo;
	
	@OneToMany(fetch = FetchType.EAGER, mappedBy = "menuItem", cascade=CascadeType.ALL, orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	@OrderBy("posicion")
	private Set<MenuItemListado> menuesItemsListado;

	@Column(name = "Administrafotoengap")
	private String administrafotoengap;

	@Column(name = "LoginInfinite")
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

	public int getPosicion() {
		return posicion;
	}

	public void setPosicion(int posicion) {
		this.posicion = posicion;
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

	public Menu getMenu() {
		return menu;
	}

	public void setMenu(Menu menu) {
		this.menu = menu;
	}

	public Integer getIdSubMenu() {
		return idSubMenu;
	}

	public void setIdSubMenu(Integer idSubMenu) {
		this.idSubMenu = idSubMenu;
	}

	public Set<MenuItemListado> getMenuesItemsListado() {
		return menuesItemsListado;
	}

	public void setMenuesItemsListado(Set<MenuItemListado> menuesItemsListado) {
		this.menuesItemsListado = menuesItemsListado;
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

	public String getUrlDestino() {
		return urlDestino;
	}

	public void setUrlDestino(String urlDestino) {
		this.urlDestino = urlDestino;
	}

	public Servicio getServicio() {
		return servicio;
	}

	public void setServicio(Servicio servicio) {
		this.servicio = servicio;
	}

	public String getLoginInfinite() {
		return loginInfinite;
	}

	public void setLoginInfinite(String loginInfinite) {
		this.loginInfinite = loginInfinite;
	}
}


