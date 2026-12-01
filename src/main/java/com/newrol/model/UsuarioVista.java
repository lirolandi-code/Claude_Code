package com.newrol.model;

public class UsuarioVista {
	
	private int id; 
	private String nombre; 
	private String usuario; 
	private String email; 
	private Integer IdEquipo;
	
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
	public String getUsuario() {
		return usuario;
	}
	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public Integer getIdEquipo() {
		return IdEquipo;
	}
	public void setIdEquipo(Integer idEquipo) {
		IdEquipo = idEquipo;
	}
}
