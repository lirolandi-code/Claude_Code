package com.newrol.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity(name="liquidaciontareausuarios")
public class LiquidacionTareaUsuarios {
	
	@Id
	@GeneratedValue
	private int id;
	
	//@ManyToOne(fetch=FetchType.EAGER)
	//@JoinColumn(name="idUsuario")
	//private Usuario usuario;
	
	@Column(name="idUsuario")
	private Integer idUsuario;
	
	@Column(name="idLiquidacionEstados")
	private Integer idLiquidacionWorkflow;
	
	@Column(name = "idEvento")
	private Integer idEvento;
	
	@Column(name = "idTarea")
	private Integer idTarea;
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}

	//public Usuario getUsuario() {
	//	return usuario;
	//}

	//public void setUsuario(Usuario usuario) {
	//	this.usuario = usuario;
	//}

	public Integer getIdUsuario() {
		return idUsuario;
	}

	public void setIdUsuario(Integer idUsuario) {
		this.idUsuario = idUsuario;
	}
	
	public Integer getIdLiquidacionWorkflow() {
		return idLiquidacionWorkflow;
	}

	public void setIdLiquidacionWorkflow(Integer idLiquidacionWorkflow) {
		this.idLiquidacionWorkflow = idLiquidacionWorkflow;
	}

	public Integer getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(Integer idEvento) {
		this.idEvento = idEvento;
	}

	public Integer getIdTarea() {
		return idTarea;
	}

	public void setIdTarea(Integer idTarea) {
		this.idTarea = idTarea;
	}
}
