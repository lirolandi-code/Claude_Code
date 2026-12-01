package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.ServicioDao;
import com.newrol.model.Servicio;
import com.newrol.services.ServiceServicio;
	
@Service("serviceUsuario")
public class ServiceUsuarioImpl extends GenericServiceImpl<Servicio> implements ServiceServicio {

	@Autowired
	private ServicioDao servicioDao;
	@Override
	protected GenericDao getDao() {
		return servicioDao;
	}

}
