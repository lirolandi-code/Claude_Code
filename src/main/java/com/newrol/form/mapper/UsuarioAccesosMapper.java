package com.newrol.form.mapper;

import com.newrol.form.UsuarioAccesosForm;
import com.newrol.model.UsuarioAccesos;

public class UsuarioAccesosMapper extends MapperImpl<UsuarioAccesos,UsuarioAccesosForm>{


	public UsuarioAccesos getEntidad(UsuarioAccesosForm form) {
		UsuarioAccesos ent = new UsuarioAccesos();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}	
			ent.setIdMenuItem(form.getIdMenuItem());
			ent.setIdPortal(form.getIdPortal());
			ent.setIdUsuario(form.getIdUsuario());
		}
		return ent;
	}

	public UsuarioAccesosForm getForm(UsuarioAccesos ent) {
		UsuarioAccesosForm usuarioAccesos=new UsuarioAccesosForm();
		if (ent != null){
			usuarioAccesos.setId(ent.getId());
			usuarioAccesos.setIdMenuItem(ent.getIdMenuItem());
			usuarioAccesos.setIdPortal(ent.getIdPortal());
			usuarioAccesos.setIdUsuario(ent.getIdUsuario());
		}
		return usuarioAccesos;
	}
}