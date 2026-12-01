package com.newrol.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

@Entity(name="notificaciones")
public class Notificacion {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Type(type="text")
	@Column(name = "mensaje")
	private String mensaje; 
	
	@Column(name = "vigenteDesde")
	private Date vigenteDesde; 
	
	@Column(name = "vigenteHasta")
	private Date vigenteHasta; 
	
	@Column(name = "usuario")
	private String usuario;
	
	@Column(name = "leido")
	private String leido;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getMensaje() {
		return mensaje;
	}
	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}
	public Date getVigenteDesde() {
		return vigenteDesde;
	}
	public void setVigenteDesde(Date vigenteDesde) {
		this.vigenteDesde = vigenteDesde;
	}
	public Date getVigenteHasta() {
		return vigenteHasta;
	}
	public void setVigenteHasta(Date vigenteHasta) {
		this.vigenteHasta = vigenteHasta;
	}
	public String getUsuario() {
		return usuario;
	}
	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}
	public String getLeido() {
		return leido;
	}
	public void setLeido(String leido) {
		this.leido = leido;
	}
	
}
