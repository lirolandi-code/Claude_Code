package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.PortalesDao;
import com.newrol.model.Portal;
import com.newrol.services.ServicePortal;
	
@Service("servicePortal")
public class SerivcePortalImp extends GenericServiceImpl<Portal> implements ServicePortal{

	
	@Autowired
	private PortalesDao portalesDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return portalesDao;
	}


}
