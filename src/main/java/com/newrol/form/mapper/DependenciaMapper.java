package com.newrol.form.mapper;


import com.newrol.form.DependenciaForm;
import com.newrol.model.Dependencia;

public class DependenciaMapper extends MapperImpl<Dependencia,DependenciaForm>{


	public Dependencia getEntidad(DependenciaForm form) {
		Dependencia ent = new Dependencia();

		return ent;
	}

	public DependenciaForm getForm(Dependencia ent) {
		DependenciaForm form=new DependenciaForm();
		if (ent != null){
			form.setId(ent.getId());
			form.setCodigo(ent.getCodigo());	
			form.setCodigoPadre(ent.getCodigoPadre());
			form.setNivel(ent.getNivel());
			form.setNombre(ent.getNombre());;


		}
		return form;
	}


}
