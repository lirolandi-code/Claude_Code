package com.newrol.model;

import java.util.Date;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import org.codehaus.jackson.annotate.JsonIgnore;

@Entity(name="eventos")
public class Evento {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Column(name = "titulo")
	private String titulo; 
	
	@Column(name = "descripcion")
	private String descripcion; 
	
	@Column(name = "importancia")
	private int importancia; 
	
	@OneToOne()
	@JoinColumn(name = "idUsuario")
	@JsonIgnore
	private Usuario usuario; 
	
	@Column(name = "fechaHoraDesde")
	private Date fechaHoraDesde; 
	
	@Column(name = "fechaHoraHasta")
	private Date fechaHoraHasta; 

	@Column(name = "diaCompleto")
	private String diaCompleto;
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public int getImportancia() {
		return importancia;
	}

	public void setImportancia(int importancia) {
		this.importancia = importancia;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public Date getFechaHoraDesde() {
		return fechaHoraDesde;
	}

	public void setFechaHoraDesde(Date fechaHoraDesde) {
		this.fechaHoraDesde = fechaHoraDesde;
	}

	public Date getFechaHoraHasta() {
		return fechaHoraHasta;
	}

	public void setFechaHoraHasta(Date fechaHoraHasta) {
		this.fechaHoraHasta = fechaHoraHasta;
	}

	public String getDiaCompleto() {
		return diaCompleto;
	}

	public void setDiaCompleto(String diaCompleto) {
		this.diaCompleto = diaCompleto;
	}
}
