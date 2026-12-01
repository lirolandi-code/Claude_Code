package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.PanelesDao;
import com.newrol.model.Panel;
import com.newrol.services.ServicePaneles;
	
@Service("servicePaneles")
public class ServicePanelesImp extends GenericServiceImpl<Panel> implements ServicePaneles{

	
	@Autowired
	private PanelesDao panelesDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return panelesDao;
	}

}
