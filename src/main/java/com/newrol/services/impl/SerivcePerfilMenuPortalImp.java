package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.PerfilDao;
import com.newrol.dao.PerfilMenuPortalDao;
import com.newrol.model.Perfil;
import com.newrol.model.PerfilMenuPortal;
import com.newrol.services.ServicePerfil;
import com.newrol.services.ServicePerfilMenuPortal;
	
@Service("servicePerfilMenuPortal")
public class SerivcePerfilMenuPortalImp extends GenericServiceImpl<PerfilMenuPortal> implements ServicePerfilMenuPortal{

	
	@Autowired
	private PerfilMenuPortalDao perfilMenuPortalDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return perfilMenuPortalDao;
	}

    public List<PerfilMenuPortal> getPerfilMenuPortalById(Integer idPerfil){
    	List <PerfilMenuPortal> listado=perfilMenuPortalDao.getPerfilMenuPortalById(idPerfil);
    	return listado;
    }
}
