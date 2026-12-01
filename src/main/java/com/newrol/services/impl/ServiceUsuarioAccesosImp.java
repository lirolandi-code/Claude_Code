package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.UsuarioAccesosDao;
import com.newrol.model.UsuarioAccesos;
import com.newrol.services.ServiceUsuarioAccesos;
	
@Service("serviceUsuarioAccesos")
public class ServiceUsuarioAccesosImp extends GenericServiceImpl<UsuarioAccesos> implements ServiceUsuarioAccesos{

	
	@Autowired
	private UsuarioAccesosDao usuarioAccesosDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return usuarioAccesosDao;
	}

}
