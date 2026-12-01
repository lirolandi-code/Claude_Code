package com.newrol.form.mapper;

import com.newrol.form.EquipoForm;
import com.newrol.model.Equipo;

public class EquipoMapper extends MapperImpl<Equipo,EquipoForm>{


	public Equipo getEntidad(EquipoForm form) {
		Equipo ent = new Equipo();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setNombre(form.getNombre());
			ent.setDescripcion(form.getDescripcion());
		}
		return ent;
	}

	public EquipoForm getForm(Equipo ent) {
		EquipoForm eq=new EquipoForm();
		if (ent != null){
			eq.setId(ent.getId());
			eq.setNombre(ent.getNombre());
			eq.setDescripcion(ent.getDescripcion());
		}
		return eq;
	}
}