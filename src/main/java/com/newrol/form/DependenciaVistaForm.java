package com.newrol.form;

public class DependenciaVistaForm {
	

	private int id;
	private String codigo; 
	private String nombre;
	private String codigoPadre;
	private Integer nivel;
	private String cargo;
	private String responsable;
	private byte[] foto;
	private Integer legajo;
	private Long cantidadLegajos;
	private Long cantidadHijos;
	private Integer idFoto;
	private String nombreFoto;
	
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getCodigo() {
		return codigo;
	}
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getCodigoPadre() {
		return codigoPadre;
	}
	public void setCodigoPadre(String codigoPadre) {
		this.codigoPadre = codigoPadre;
	}
	public Integer getNivel() {
		return nivel;
	}
	public void setNivel(Integer nivel) {
		this.nivel = nivel;
	}
	public String getCargo() {
		return cargo;
	}
	public void setCargo(String cargo) {
		this.cargo = cargo;
	}
	public String getResponsable() {
		return responsable;
	}
	public void setResponsable(String responsable) {
		this.responsable = responsable;
	}
	public byte[] getFoto() {
		return foto;
	}
	public void setFoto(byte[] foto) {
		this.foto = foto;
	}
	public Integer getLegajo() {
		return legajo;
	}
	public void setLegajo(Integer legajo) {
		this.legajo = legajo;
	}
	public Long getCantidadLegajos() {
		return cantidadLegajos;
	}
	public void setCantidadLegajos(Long cantidadLegajos) {
		this.cantidadLegajos = cantidadLegajos;
	}
	public Integer getIdFoto() {
		return idFoto;
	}
	public void setIdFoto(Integer idFoto) {
		this.idFoto = idFoto;
	}
	public String getNombreFoto() {
		return nombreFoto;
	}
	public void setNombreFoto(String nombreFoto) {
		this.nombreFoto = nombreFoto;
	}
	public Long getCantidadHijos() {
		return cantidadHijos;
	}
	public void setCantidadHijos(Long cantidadHijos) {
		this.cantidadHijos = cantidadHijos;
	}

	
}
