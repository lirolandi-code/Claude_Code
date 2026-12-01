package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.IndicadorDependenciasDao;
import com.newrol.model.IndicadorDependencias;
import com.newrol.services.ServiceIndicadorDependencia;
	
@Service("serviceIndicadorDependencias")
public class ServiceIndicadorDependeciaImpl extends GenericServiceImpl<IndicadorDependencias> implements ServiceIndicadorDependencia{

	
	@Autowired
	private IndicadorDependenciasDao indicadorDependenciasDao;
	@Override
	protected GenericDao getDao() {
		return indicadorDependenciasDao;

	}
	
}
