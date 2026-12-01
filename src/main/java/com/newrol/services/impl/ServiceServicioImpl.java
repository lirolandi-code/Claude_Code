package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.UsuarioDao;
import com.newrol.model.Usuario;
import com.newrol.services.ServiceUsuario;
	
@Service("serviceServicio")
public class ServiceServicioImpl extends GenericServiceImpl<Usuario> implements ServiceUsuario {

	@Autowired
	private UsuarioDao usuarioDao;

	@Override
	protected GenericDao getDao() {
		return usuarioDao;
	}
	
	@Override
	public Usuario getUserByAlias(String alias) {
		return usuarioDao.getUserByAlias(alias);
	}
	
	@Override
	public List<Usuario> getUsersByEquipo(Integer idEquipo) {
		return usuarioDao.getUsersByEquipo(idEquipo);
	}

}
