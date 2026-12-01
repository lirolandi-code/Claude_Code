package com.newrol.form;

import java.util.Date;
import java.util.List;

import com.newrol.model.Equipo;

public class UsuarioForm {
	

	private int id;
	private String nombre; 
	private String cuil;
	private Integer legajo;
	private String sector;
	private String sexo;
	private String email;
	private String interno;
	private String usuario;
	private Integer idPerfil;
	private String nombrePerfil;
	private String admin;
	private List<PerfilForm> perfiles;
	private Equipo equipo;
	private List<EquipoForm> equipos;
	private String claveEncriptada;
	private Integer msjNoLeidos;
	private Date ultimaActividad;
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
	

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public Integer getIdPerfil() {
		return idPerfil;
	}

	public void setIdPerfil(Integer idPerfil) {
		this.idPerfil = idPerfil;
	}

	public String getNombrePerfil() {
		return nombrePerfil;
	}

	public void setNombrePerfil(String nombrePerfil) {
		this.nombrePerfil = nombrePerfil;
	}
	
	public String getAdmin() {
		return admin;
	}

	public void setAdmin(String admin) {
		this.admin = admin;
	}

	public List<PerfilForm> getPerfiles() {
		return perfiles;
	}

	public void setPerfiles(List<PerfilForm> perfiles) {
		this.perfiles = perfiles;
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

	public List<EquipoForm> getEquipos() {
		return equipos;
	}

	public void setEquipos(List<EquipoForm> equipos) {
		this.equipos = equipos;
	}

	public String getClaveEncriptada() {
		return claveEncriptada;
	}

	public void setClaveEncriptada(String claveEncriptada) {
		this.claveEncriptada = claveEncriptada;
	}

	public Integer getMsjNoLeidos() {
		return msjNoLeidos;
	}

	public void setMsjNoLeidos(Integer msjNoLeidos) {
		this.msjNoLeidos = msjNoLeidos;
	}

	public Date getUltimaActividad() {
		return ultimaActividad;
	}

	public void setUltimaActividad(Date ultimaActividad) {
		this.ultimaActividad = ultimaActividad;
	}
}
