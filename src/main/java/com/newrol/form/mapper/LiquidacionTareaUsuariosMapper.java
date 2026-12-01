package com.newrol.form.mapper;

import com.newrol.form.LiquidacionTareaUsuariosForm;
import com.newrol.model.LiquidacionTareaUsuarios;
import com.newrol.model.Usuario;

public class LiquidacionTareaUsuariosMapper extends MapperImpl<LiquidacionTareaUsuarios, LiquidacionTareaUsuariosForm> {

	
	public LiquidacionTareaUsuarios getEntidad(LiquidacionTareaUsuariosForm form) {
		LiquidacionTareaUsuarios ent = new LiquidacionTareaUsuarios();
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setIdUsuario(form.getUsuario().getId());
			ent.setIdLiquidacionWorkflow(form.getIdLiquidacionWorkflow());
			ent.setIdEvento(form.getIdEvento());
			ent.setIdTarea(form.getIdTarea());
		}
		
		return ent;
	}
	

	public LiquidacionTareaUsuariosForm getForm(LiquidacionTareaUsuarios ent) {
		LiquidacionTareaUsuariosForm form = new LiquidacionTareaUsuariosForm();
		if (ent != null) {
			form.setId(ent.getId());
			Usuario usuario = new Usuario();
			usuario.setId(ent.getIdUsuario());
			form.setUsuario(usuario);
			form.setIdLiquidacionWorkflow(ent.getIdLiquidacionWorkflow());
			form.setIdEvento(ent.getIdEvento());
			form.setIdTarea(ent.getIdTarea());
		}
			
		return form;
	}
}