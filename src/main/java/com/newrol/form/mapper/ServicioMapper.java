package com.newrol.form.mapper;

import com.newrol.form.ServicioForm;
import com.newrol.form.UsuarioForm;
import com.newrol.model.Perfil;
import com.newrol.model.Servicio;
import com.newrol.model.Usuario;

public class ServicioMapper extends MapperImpl<Servicio,ServicioForm>{


	public Servicio getEntidad(ServicioForm form) {
		Servicio ent = new Servicio();
		if (form != null){
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			ent.setCodigo(form.getCodigo());
			ent.setDescripcion(form.getDescripcion());
			ent.setActivo(form.getActivo());
		}
		return ent;
	}

	public ServicioForm getForm(Servicio ent) {
		ServicioForm servicio = new ServicioForm();
		if (ent != null){
			servicio.setId(ent.getId());
			servicio.setCodigo(ent.getCodigo());
			servicio.setDescripcion(ent.getDescripcion());
			servicio.setActivo(ent.getActivo());
		}
		return servicio;
	}


}