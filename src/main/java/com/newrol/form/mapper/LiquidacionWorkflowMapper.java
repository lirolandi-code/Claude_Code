package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.HashSet;

import org.hibernate.LazyInitializationException;

import com.newrol.form.LiquidacionWorkflowForm;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.LiquidacionWorkflow;

public class LiquidacionWorkflowMapper extends MapperImpl<LiquidacionWorkflow, LiquidacionWorkflowForm> {

	
	public LiquidacionWorkflow getEntidad(LiquidacionWorkflowForm form) {
		LiquidacionWorkflow ent = new LiquidacionWorkflow();
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setCodigo(form.getCodigo());
			ent.setEstado(form.getEstado());
			ent.setUsuario(form.getUsuario());
			ent.setIdEvento(form.getIdEvento());
			ent.setFechaActualizacion(form.getFechaActualizacion());
			ent.setLiquidacionTarea(form.getLiquidacionTarea());
			ent.setIdTarea(form.getIdTarea());
		}
		
		return ent;
	}
	
	public LiquidacionWorkflow getEntidadNew(LiquidacionTareas tarea, String codLiquidacion, String usuario) {
		LiquidacionWorkflow ent = new LiquidacionWorkflow();
		
		ent.setCodigo(codLiquidacion);
		ent.setEstado(null);
		ent.setUsuario(usuario);
		ent.setIdEvento(null);
		ent.setFechaActualizacion(null);
		ent.setLiquidacionTarea(tarea);
		ent.setIdTarea(null);
		
		return ent;
	}

	public LiquidacionWorkflowForm getForm(LiquidacionWorkflow ent) {
		LiquidacionWorkflowForm form = new LiquidacionWorkflowForm();
		if (ent != null) {
			form.setId(ent.getId());
			form.setCodigo(ent.getCodigo());
			form.setEstado(ent.getEstado());
			form.setUsuario(ent.getUsuario());
			form.setIdEvento(ent.getIdEvento());
			form.setFechaActualizacion(ent.getFechaActualizacion());
			form.setLiquidacionTarea(ent.getLiquidacionTarea());
			form.setIdTarea(ent.getIdTarea());
		}
			

		return form;
	}


}