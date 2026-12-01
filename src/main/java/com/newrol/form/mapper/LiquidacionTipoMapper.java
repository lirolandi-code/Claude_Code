package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.List;

import com.newrol.form.LiquidacionTipoForm;
import com.newrol.model.LiquidacionTipos;

public class LiquidacionTipoMapper extends MapperImpl<LiquidacionTipos, LiquidacionTipoForm> {

	
	public LiquidacionTipos getEntidad(LiquidacionTipoForm form) {
		LiquidacionTipos ent = new LiquidacionTipos();
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setCodigo(form.getCodigo());
			ent.setDescripcion(form.getDescripcion());
			ent.setTipo(form.getTipo());
		}
		
		return ent;
	}

	public LiquidacionTipoForm getForm(LiquidacionTipos ent) {
		LiquidacionTipoForm form = new LiquidacionTipoForm();
		if (ent != null) {
			form.setId(ent.getId());
			form.setCodigo(ent.getCodigo());
			form.setDescripcion(ent.getDescripcion());
			form.setTipo(ent.getTipo());
		}
			

		return form;
	}
	
	public List<LiquidacionTipoForm> getFormList(List<LiquidacionTipos> tipos) {
		List<LiquidacionTipoForm> tiposForm = new ArrayList<LiquidacionTipoForm>();
		for (LiquidacionTipos tipo : tipos) { 
		    tiposForm.add(getForm(tipo));
		}
		return tiposForm;
	}


}