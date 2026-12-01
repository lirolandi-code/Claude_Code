package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.VariablesDao;
import com.newrol.model.Documento;
import com.newrol.model.Variable;
import com.newrol.services.ServiceVariables;
import org.springframework.transaction.annotation.Transactional;

@Service("serviceVariables")
public class ServiceVariablesImp extends GenericServiceImpl<Variable> implements ServiceVariables{

	
	@Autowired
	private VariablesDao variablesDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return variablesDao;
	}

	@Override
	@Transactional(readOnly = true)
	public Variable findByCodigo(String codigo) {
		return variablesDao.findByCodigo(codigo);
	}

}
