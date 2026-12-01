package com.newrol.form.mapper;


import com.newrol.form.DependenciaLegajosForm;
import com.newrol.model.DependenciaLegajos;

public class DependenciaLegajoMapper extends MapperImpl<DependenciaLegajos,DependenciaLegajosForm>{


	public DependenciaLegajos getEntidad(DependenciaLegajosForm form) {
		DependenciaLegajos ent = new DependenciaLegajos();

		return ent;
	}

	public DependenciaLegajosForm getForm(DependenciaLegajos ent) {
		DependenciaLegajosForm form=new DependenciaLegajosForm();
		if (ent != null){
			form.setId(ent.getId());
			form.setCodigoDependencia(ent.getCodigoDependencia());
			form.setLegajo(ent.getLegajo());
		}
		return form;
	}


}
