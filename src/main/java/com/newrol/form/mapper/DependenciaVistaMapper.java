package com.newrol.form.mapper;


import com.newrol.form.DependenciaVistaForm;
import com.newrol.model.DependenciaVista;

public class DependenciaVistaMapper extends MapperImpl<DependenciaVista,DependenciaVistaForm>{


	public DependenciaVista getEntidad(DependenciaVistaForm form) {
		DependenciaVista ent = new DependenciaVista();

		return ent;
	}	
	
	public DependenciaVistaForm getForm(DependenciaVista ent) {
		DependenciaVistaForm form=new DependenciaVistaForm();
		if (ent != null){
			form.setId(ent.getIdDependencia());
			form.setCodigo(ent.getCodigo());	
			form.setCodigoPadre(ent.getCodigoPadre());
			form.setNivel(ent.getNivel());
			form.setNombre(ent.getNombre());
			form.setResponsable(ent.getResponsable());
			form.setCargo(ent.getCargo());
			form.setLegajo(ent.getLegajo());
			form.setCantidadLegajos(ent.getCantidadLegajos());
			form.setCantidadHijos(ent.getCantidadHijos());
			form.setIdFoto(ent.getIdFoto());
			form.setNombreFoto(ent.getNombreFoto());

		}
		return form;
	}


}
