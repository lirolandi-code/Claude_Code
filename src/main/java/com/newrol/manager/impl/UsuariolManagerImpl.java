package com.newrol.manager.impl;

import java.util.List;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.MenuForm;
import com.newrol.form.UsuarioForm;
import com.newrol.form.mapper.UsuarioMapper;
import com.newrol.manager.EquipoManager;
import com.newrol.manager.PerfilManager;
import com.newrol.manager.UsuarioManager;
import com.newrol.model.Usuario;
import com.newrol.services.ServiceUsuario;

@Service("usuarioManager")
public class UsuariolManagerImpl implements UsuarioManager{

	@Autowired
	ServiceUsuario usuarioService;
	@Autowired
	PerfilManager perfilManager;
	@Autowired
	EquipoManager equipoManager;
	
	protected ServiceUsuario getService(){
		return usuarioService;
	}

	protected UsuarioMapper getMapper(){
		return new UsuarioMapper();
	}

	@Override
	public UsuarioForm getById(int numero) {
		return getMapper().getForm(usuarioService.findById(numero));
	}

	@Override
	public List<UsuarioForm> getAll() {
		List<Usuario> lista = usuarioService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public DataView saveOrUpdate(UsuarioForm usuario) {
		DataView response = new DataView();
		try {
			usuarioService.saveOrUpdate(getMapper().getEntidad(usuario));
		} catch (ConstraintViolationException e) {
			response.setError(e.getCause().getMessage());
			response.setTypeResponse("errorUsuario");
			
		} catch (Exception e){
			response.setError("Hubo un problema, por favor intente mas tarde.");
		}
		return response;
	}
	
	@Override
	public DataView delete(int id) {
		DataView respuesta = new DataView();
		try {
			Usuario usuario = new Usuario();
			usuario.setId(id);
			usuarioService.delete(usuario);
		} catch(Exception e){
			if(e.getCause() instanceof ConstraintViolationException){
				respuesta.setError("No se pudo eliminar. El Usuario se está utilizando.");
				
			} else {
				respuesta.setError("Hubo un problema, por favor intente mas tarde.");
			}
		}
		
		return respuesta;
	}

	@Override
	public List<UsuarioForm> getUsersByEquipo(Integer idEquipo) {
		List<Usuario> usuarios = usuarioService.getUsersByEquipo(idEquipo);
		return getMapper().getFormList(usuarios);
	}

	public UsuarioForm create() {
		UsuarioForm usuario = new UsuarioForm();
		usuario.setPerfiles(perfilManager.getAll());
		usuario.setEquipos(equipoManager.getAll());
		return usuario;
	}

	public ServiceUsuario getUsuarioService() {
		return usuarioService;
	}

	public void setUsuarioService(ServiceUsuario usuarioService) {
		this.usuarioService = usuarioService;
	}

	public PerfilManager getPerfilManager() {
		return perfilManager;
	}

	public void setPerfilManager(PerfilManager perfilManager) {
		this.perfilManager = perfilManager;
	}

	@Override
	public UsuarioForm getUserByAlias(String alias) {
		return getMapper().getForm(usuarioService.getUserByAlias(alias));
	}

	

	
}