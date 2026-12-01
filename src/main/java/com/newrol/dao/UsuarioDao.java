package com.newrol.dao;

import java.util.List;
import com.newrol.model.Usuario;

public interface UsuarioDao extends GenericDao<Usuario> {
	
	Usuario getUserByAlias(String alias);
	List<Usuario> getUsersByEquipo(Integer idEquipo);
	Integer getLegajoByUsuario(String username);
	Usuario getUsuarioById(Integer idUsuario);
}