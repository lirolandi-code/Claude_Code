package com.newrol.form.mapper;

import java.math.BigInteger;

import com.newrol.form.UsuarioAccesosVistaForm;
import com.newrol.model.UsuarioAccesosVista;

public class UsuarioAccesosVistaMapper extends MapperImpl<UsuarioAccesosVista,UsuarioAccesosVistaForm>{


	public UsuarioAccesosVista getEntidad(UsuarioAccesosVistaForm form) {
		UsuarioAccesosVista ent = new UsuarioAccesosVista();
		if (form != null){
			ent.setIdMenuItem(form.getIdMenuItem());
			ent.setIdPortal(form.getIdPortal());
			ent.setIdUsuario(form.getIdUsuario());
			ent.setCantidadAccesos(form.getCantidadAccesos().intValue());
			ent.setMenuItemNombre(form.getMenuItemNombre());
		}
		return ent;
	}

	public UsuarioAccesosVistaForm getForm(UsuarioAccesosVista ent) {
		UsuarioAccesosVistaForm usuarioAccesos_v=new UsuarioAccesosVistaForm();
		if (ent != null){
			usuarioAccesos_v.setIdMenuItem(ent.getIdMenuItem());
			usuarioAccesos_v.setIdPortal(ent.getIdPortal());
			usuarioAccesos_v.setIdUsuario(ent.getIdUsuario());
			usuarioAccesos_v.setCantidadAccesos(BigInteger.valueOf(ent.getCantidadAccesos()));
			usuarioAccesos_v.setMenuItemNombre(ent.getMenuItemNombre());
		}
		return usuarioAccesos_v;
	}
}