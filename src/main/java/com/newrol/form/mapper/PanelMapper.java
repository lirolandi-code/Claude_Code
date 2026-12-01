package com.newrol.form.mapper;

import com.newrol.form.PanelForm;
import com.newrol.model.Panel;

public class PanelMapper extends MapperImpl<Panel,PanelForm>{


	public Panel getEntidad(PanelForm form) {
		Panel ent = new Panel();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setNombre(form.getNombre());
			ent.setDescripcion(form.getDescripcion());
			ent.setActivo(form.getActivo());
		}
		return ent;
	}

	public PanelForm getForm(Panel ent) {
		PanelForm panel=new PanelForm();
		if (ent != null){
			panel.setId(ent.getId());
			panel.setNombre(ent.getNombre());
			panel.setDescripcion(ent.getDescripcion());
			panel.setActivo(ent.getActivo());
		}
		return panel;
	}
}