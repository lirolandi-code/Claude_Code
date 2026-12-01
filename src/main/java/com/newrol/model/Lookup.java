package com.newrol.model;


import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity(name="lookups")
public class Lookup {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "Codigolookup")
	private String codigoLookup; 

 
	@Column(name = "Codigo")
	private String codigo;
	
	@Column(name = "Descripcion")
	private String descripcion;
	
	@Column(name = "Numero")
	private Integer numero;
	
	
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
	public String getCodigoLookup() {
		return codigoLookup;
	}
	public void setCodigoLookup(String codigoLookup) {
		this.codigoLookup = codigoLookup;
	}
	public String getCodigo() {
		return codigo;
	}
	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}
	public Integer getNumero() {
		return numero;
	}
	public void setNumero(Integer numero) {
		this.numero = numero;
	}
	
}
