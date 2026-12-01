package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.EquipoDao;
import com.newrol.dao.GenericDao;
import com.newrol.model.Equipo;
import com.newrol.services.ServiceEquipo;
	
@Service("serviceEquipo")
public class ServiceEquipoImp extends GenericServiceImpl<Equipo> implements ServiceEquipo{

	
	@Autowired
	private EquipoDao equipoDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return equipoDao;
	}


}
