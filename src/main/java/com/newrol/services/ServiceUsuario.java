package com.newrol.services;


import java.util.List;

import com.newrol.form.UsuarioForm;
import com.newrol.model.Usuario;


public interface ServiceUsuario extends GenericService<Usuario> {

	Usuario getUserByAlias(String alias);
	List<Usuario> getUsersByEquipo(Integer idEquipo);
}
