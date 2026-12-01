package com.newrol.form.mapper;

import com.newrol.form.NovedadForm;
import com.newrol.model.Novedad;

public class NovedadMapper extends MapperImpl<Novedad,NovedadForm>{


	public Novedad getEntidad(NovedadForm form) {
		Novedad ent = new Novedad();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			ent.setCodigo(form.getCodigo());
			ent.setNombre(form.getNombre());
			ent.setEsnovedadmedica(form.getEsnovedadmedica());
		}
		return ent;
	}

	public NovedadForm getForm(Novedad ent) {
		NovedadForm novedad=new NovedadForm();
		if (ent != null){
			novedad.setId(ent.getId());	
			novedad.setNombre(ent.getNombre());
			novedad.setCodigo(ent.getCodigo());
			novedad.setEsnovedadmedica(ent.getEsnovedadmedica());
		}
		return novedad;
	}


}