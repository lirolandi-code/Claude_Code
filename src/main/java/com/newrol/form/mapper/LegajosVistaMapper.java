package com.newrol.form.mapper;


import com.newrol.form.LegajosVistaForm;
import com.newrol.model.LegajosVista;

public class LegajosVistaMapper extends MapperImpl<LegajosVista,LegajosVistaForm>{


	public LegajosVista getEntidad(LegajosVistaForm form) {
		LegajosVista ent = new LegajosVista();
		if (form != null){
			ent.setLegajo(form.getLegajo());
			ent.setNombre(form.getNombre());
			ent.setFechaNacimiento(form.getFechaNacimiento());
			ent.setNrodocumento(form.getNrodocumento());
			ent.setUbicacionfisica_1(form.getUbicacionfisica_1());
			ent.setFechaingreso(form.getFechaingreso());
			//ent.setPuesto(form.getPuesto());
		}
		return ent;
	}

	public LegajosVistaForm getForm(LegajosVista ent) {
		LegajosVistaForm legajos_v=new LegajosVistaForm();
		if (ent != null){
			legajos_v.setNombre(ent.getNombre());
			legajos_v.setLegajo(ent.getLegajo());
			legajos_v.setFechaNacimiento(ent.getFechaNacimiento());
			legajos_v.setNrodocumento(ent.getNrodocumento());
			legajos_v.setUbicacionfisica_1(ent.getUbicacionfisica_1());
			legajos_v.setFechaingreso(ent.getFechaingreso());
			//legajos_v.setPuesto(ent.getPuesto());
		}
		return legajos_v;
	}
}