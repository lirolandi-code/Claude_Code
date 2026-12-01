package com.newrol.form.mapper;

import com.newrol.form.UsuarioForm;
import com.newrol.model.Perfil;
import com.newrol.model.Usuario;

public class UsuarioMapper extends MapperImpl<Usuario,UsuarioForm>{


	public Usuario getEntidad(UsuarioForm form) {
		Usuario ent = new Usuario();
		if (form != null){
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			ent.setNombre(form.getNombre());
			ent.setAlias(form.getUsuario());
			ent.setCuil(form.getCuil());
			ent.setInterno(form.getInterno());
			ent.setLegajo(form.getLegajo());
			ent.setSector(form.getSector());
			ent.setSexo(form.getSexo());
			ent.setEmail(form.getEmail());
			Perfil perfil = new Perfil();
			perfil.setId(form.getIdPerfil());
			ent.setPerfil(perfil);
			ent.setAdmin(form.getAdmin());
			ent.setEquipo(form.getEquipo());
			ent.setClaveEncriptada(form.getClaveEncriptada());
			ent.setEsCoordinador(form.getEsCoordinador());
		}
		return ent;
	}

	public UsuarioForm getForm(Usuario ent) {
		UsuarioForm usuario=new UsuarioForm();
		if (ent != null){
			usuario.setId(ent.getId());
			usuario.setNombre(ent.getNombre());
			usuario.setUsuario(ent.getAlias());
			usuario.setCuil(ent.getCuil());
			usuario.setInterno(ent.getInterno());
			usuario.setLegajo(ent.getLegajo());
			usuario.setSector(ent.getSector());
			usuario.setSexo(ent.getSexo());
			usuario.setEmail(ent.getEmail());
			usuario.setIdPerfil(ent.getPerfil().getId());
			usuario.setNombrePerfil(ent.getPerfil().getNombre());
			usuario.setAdmin(ent.getAdmin());
			usuario.setEquipo(ent.getEquipo());
			usuario.setClaveEncriptada(ent.getClaveEncriptada());
			usuario.setEsCoordinador(ent.getEsCoordinador());
		}
		return usuario;
	}


}