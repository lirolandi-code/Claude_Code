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

@Entity(name="perfiles")
public class Perfil {

	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 

 
	@Column(name = "descripcion")
	private String descripcion;
	
	@Column(name = "activo")
	private String activo;
	
	@OneToMany(fetch = FetchType.EAGER, mappedBy = "perfil", cascade=CascadeType.ALL, orphanRemoval=true)
	@Fetch (FetchMode.SELECT)
	private Set<PerfilMenuPortal> perfilMenuPortal;
	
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
	public Set<PerfilMenuPortal> getPerfilMenuPortal() {
		return perfilMenuPortal;
	}
	public void setPerfilMenuPortal(Set<PerfilMenuPortal> perfilMenuPortal) {
		this.perfilMenuPortal = perfilMenuPortal;
	}
}