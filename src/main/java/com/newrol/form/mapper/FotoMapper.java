package com.newrol.form.mapper;

import com.newrol.form.FotoForm;
import com.newrol.model.Foto;

public class FotoMapper extends MapperImpl<Foto, FotoForm>{


	public Foto getEntidad(FotoForm form) {
		Foto ent = new Foto();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			
			ent.setNombre(form.getNombre());
			ent.setDescripcion(form.getDescripcion());
		}
		return ent;
	}

	public FotoForm getForm(Foto ent) {
		FotoForm form = new FotoForm();
		if (ent != null){
			form.setId(ent.getId());
			form.setNombre(ent.getNombre());
			form.setDescripcion(ent.getDescripcion());
		}
		return form;
	}




}