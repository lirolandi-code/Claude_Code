package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

@Entity(name="usuarios")
public class Usuario {

	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "nombre")
	private String nombre; 

	@Column(name = "cuil")
	private String cuil;
	
	@Column(name = "legajo")
	private Integer legajo;
	
	@Column(name = "sector")
	private String sector;
	
	@Column(name = "sexo")
	private String sexo;
	
	@Column(name = "email")
	private String email;
	
	@Column(name = "interno")
	private String interno;
	
	@Column(name = "usuario")
	private String alias;
	
	@Column(name = "admin")
	private String admin;

	@Column(name = "claveEncriptada")
	private String claveEncriptada;
	
	@OneToOne()
	@JoinColumn(name = "idPerfil")
	private Perfil perfil;
	
	@OneToOne()
	@JoinColumn(name = "idEquipo")
	private Equipo equipo;

	@Column(name = "es_coordinador", length = 1)
	private String esCoordinador;

	public String getEsCoordinador() {
		return esCoordinador;
	}

	public void setEsCoordinador(String esCoordinador) {
		this.esCoordinador = esCoordinador;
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

	public String getCuil() {
		return cuil;
	}

	public void setCuil(String cuil) {
		this.cuil = cuil;
	}

	public Integer getLegajo() {
		return legajo;
	}

	public void setLegajo(Integer legajo) {
		this.legajo = legajo;
	}

	public String getSector() {
		return sector;
	}

	public void setSector(String sector) {
		this.sector = sector;
	}

	public String getSexo() {
		return sexo;
	}

	public void setSexo(String sexo) {
		this.sexo = sexo;
	}

	public String getInterno() {
		return interno;
	}

	public void setInterno(String interno) {
		this.interno = interno;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public void setPerfil(Perfil perfil) {
		this.perfil = perfil;
	}

	public String getAdmin() {
		return admin;
	}

	public void setAdmin(String admin) {
		this.admin = admin;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Equipo getEquipo() {
		return equipo;
	}

	public void setEquipo(Equipo equipo) {
		this.equipo = equipo;
	}

	public String getClaveEncriptada() {
		return claveEncriptada;
	}

	public void setClaveEncriptada(String claveEncriptada) {
		this.claveEncriptada = claveEncriptada;
	}
}