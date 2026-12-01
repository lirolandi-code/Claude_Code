package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.UsuarioAccesosVistaDao;
import com.newrol.model.UsuarioAccesosVista;
import com.newrol.services.ServiceUsuarioAccesosVista;
	
@Service("serviceUsuarioAccesosVista")
public class ServiceUsuarioAccesosVistaImp extends GenericServiceImpl<UsuarioAccesosVista> implements ServiceUsuarioAccesosVista{
	
	@Autowired
	private UsuarioAccesosVistaDao usuarioAccesosVistaDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return usuarioAccesosVistaDao;
	}
	
	@Override
	public List<Object> getByFilter(int portalId, int userId) {
		return usuarioAccesosVistaDao.getByFilter(portalId, userId);
	}

}
