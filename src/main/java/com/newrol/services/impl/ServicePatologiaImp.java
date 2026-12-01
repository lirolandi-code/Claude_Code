package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.PatologiaDao;
import com.newrol.model.Patologia;
import com.newrol.services.ServicePatologia;
	
@Service("servicePatologia")
public class ServicePatologiaImp extends GenericServiceImpl<Patologia> implements ServicePatologia{

	
	@Autowired
	private PatologiaDao patologiaDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return patologiaDao;
	}


}
