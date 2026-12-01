package com.newrol.form;

public class LiquidacionTareaDatosUsuarioForm {
	
	private int id;
	private Integer idUsuario;
	private String nombreUsuario;
	private Integer idEquipoUsuario;
	private String aliasUsuario;
	private Integer idLiquidacionWorkflow;
	private EventoForm evento;
	private TareaForm tarea;
	private String checked;
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public Integer getIdLiquidacionWorkflow() {
		return idLiquidacionWorkflow;
	}
	public void setIdLiquidacionWorkflow(Integer idLiquidacionWorkflow) {
		this.idLiquidacionWorkflow = idLiquidacionWorkflow;
	}
	public EventoForm getEvento() {
		return evento;
	}
	public void setEvento(EventoForm evento) {
		this.evento = evento;
	}
	public TareaForm getTarea() {
		return tarea;
	}
	public void setTarea(TareaForm tarea) {
		this.tarea = tarea;
	}
	public Integer getIdUsuario() {
		return idUsuario;
	}
	public void setIdUsuario(Integer idUsuario) {
		this.idUsuario = idUsuario;
	}
	public String getNombreUsuario() {
		return nombreUsuario;
	}
	public void setNombreUsuario(String nombreUsuario) {
		this.nombreUsuario = nombreUsuario;
	}
	public Integer getIdEquipoUsuario() {
		return idEquipoUsuario;
	}
	public void setIdEquipoUsuario(Integer idEquipoUsuario) {
		this.idEquipoUsuario = idEquipoUsuario;
	}
	public String getAliasUsuario() {
		return aliasUsuario;
	}
	public void setAliasUsuario(String aliasUsuario) {
		this.aliasUsuario = aliasUsuario;
	}
	public String getChecked() {
		return checked;
	}
	public void setChecked(String checked) {
		this.checked = checked;
	}
}
