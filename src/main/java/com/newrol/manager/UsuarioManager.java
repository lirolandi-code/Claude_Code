package com.newrol.manager;

import java.util.List;

import com.newrol.form.DataView;
import com.newrol.form.UsuarioForm;

public interface UsuarioManager {

	UsuarioForm getById(int numero);
	
	DataView saveOrUpdate (UsuarioForm usuario);
	
	List<UsuarioForm> getAll();

	UsuarioForm create();

	UsuarioForm getUserByAlias(String alias);

	DataView delete(int id);
	List<UsuarioForm> getUsersByEquipo(Integer idEquipo);
		
}
