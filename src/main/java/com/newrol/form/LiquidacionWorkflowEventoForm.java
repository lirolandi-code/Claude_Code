package com.newrol.form;

import java.sql.Timestamp;

import com.newrol.model.Evento;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.Tarea;

public class LiquidacionWorkflowEventoForm {
	
	private LiquidacionWorkflowForm work;
	private EventoForm evento;
	private TareaForm tarea;
	
	public LiquidacionWorkflowForm getWork() {
		return work;
	}
	public void setWork(LiquidacionWorkflowForm work) {
		this.work = work;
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
	
	
}
