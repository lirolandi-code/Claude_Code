package com.newrol.form.mapper;

import com.newrol.form.PatologiaForm;
import com.newrol.model.Patologia;

public class PatologiaMapper extends MapperImpl<Patologia,PatologiaForm>{


	public Patologia getEntidad(PatologiaForm form) {
		Patologia ent = new Patologia();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setNombre(form.getNombre());
		}
		return ent;
	}

	public PatologiaForm getForm(Patologia ent) {
		PatologiaForm patologia=new PatologiaForm();
		if (ent != null){
			patologia.setId(ent.getId());
			patologia.setNombre(ent.getNombre());
			
		}
		return patologia;
	}


}