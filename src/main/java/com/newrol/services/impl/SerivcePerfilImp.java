package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.PerfilDao;
import com.newrol.model.Perfil;
import com.newrol.services.ServicePerfil;
	
@Service("servicePerfil")
public class SerivcePerfilImp extends GenericServiceImpl<Perfil> implements ServicePerfil{

	
	@Autowired
	private PerfilDao perfilDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return perfilDao;
	}


}
