package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.NovedadDao;
import com.newrol.model.Novedad;
import com.newrol.services.ServiceNovedad;
	
@Service("serviceNovedad")
public class ServiceNovedadImp extends GenericServiceImpl<Novedad> implements ServiceNovedad{

	
	@Autowired
	private NovedadDao novedadDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return novedadDao;
	}


}
