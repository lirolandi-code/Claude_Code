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

@Entity(name="menues")
public class Menu {
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 

 
	@Column(name = "descripcion")
	private String descripcion;
	
	@Column(name = "activo")
	private String activo;
	
	@OneToMany(fetch = FetchType.EAGER, mappedBy = "menu",cascade=CascadeType.ALL, orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	private Set<MenuPortal> menuPortal;
	 
	@OneToMany(fetch = FetchType.EAGER, mappedBy = "menu", cascade=CascadeType.ALL, orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	@OrderBy("posicion")
	private Set<MenuItem> menuesItems;
	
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
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getActivo() {
		return activo;
	}
	public void setActivo(String activo) {
		this.activo = activo;
	}
	public Set<MenuItem> getMenuesItems() {
		return menuesItems;
	}
	public void setMenuesItems(Set<MenuItem> menuesItems) {
		this.menuesItems = menuesItems;
	}
	public Set<MenuPortal> getMenuPortal() {
		return menuPortal;
	}
	public void setMenuPortal(Set<MenuPortal> menuPortal) {
		this.menuPortal = menuPortal;
	}

}
