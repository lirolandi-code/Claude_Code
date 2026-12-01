package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.LookupDao;
import com.newrol.model.Lookup;
import com.newrol.services.ServiceLookup;
	
@Service("serviceLookup")
public class ServiceLookupImpl extends GenericServiceImpl<Lookup> implements ServiceLookup{

	
	@Autowired
	private LookupDao lookupDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return lookupDao;
	}
	@Override
	public Lookup findByCodigo(String codigoLookup,String codigo) {
		return lookupDao.findByCode(codigoLookup,codigo);

	}


}
