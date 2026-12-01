package com.newrol.form;

import com.newrol.model.Usuario;

public class LiquidacionTareaUsuariosForm {
	
	private int id;
	private Usuario usuario; 
	private Integer idLiquidacionWorkflow;
	private Integer idEvento;
	private Integer idTarea;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public Usuario getUsuario() {
		return usuario;
	}
	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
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
