package com.newrol.model;

import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity(name="portales")
public class Portal {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 
 
	@Column(name = "descripcion")
	private String descripcion;
	
	@Column(name = "fileImagen")
	private String fileImagen;
	
	@Column(name = "activo")
	private String activo;
	
	@OneToMany(fetch = FetchType.EAGER, mappedBy = "portal",cascade=CascadeType.ALL, orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	private Set<PortalPaneles> portalPaneles;
	

	public String getActivo() {
		return activo;
	}
	public void setActivo(String activo) {
		this.activo = activo;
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
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
//	public Set<Menu> getMenues() {
//		return menues;
//	}
//	public void setMenues(Set<Menu> menues) {
//		this.menues = menues;
//	}
	public String getFileImagen() {
		return fileImagen;
	}
	public void setFileImagen(String fileImagen) {
		this.fileImagen = fileImagen;
	}
	public Set<PortalPaneles> getPortalPaneles() {
		return portalPaneles;
	}
	public void setPortalPaneles(Set<PortalPaneles> portalPaneles) {
		this.portalPaneles = portalPaneles;
	}

}
