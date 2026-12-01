package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.PortalPanelesDao; ////PortalPaneles
import com.newrol.model.PortalPaneles;
import com.newrol.services.ServicePortalPaneles;
	
@Service("servicePortalPaneles")
public class ServicePortalPanelesImp extends GenericServiceImpl<PortalPaneles> implements ServicePortalPaneles {

	@Autowired
	private PortalPanelesDao portalPanelesDao;
	@Override
	protected GenericDao getDao() {
		return portalPanelesDao;
	}
	@Override
	public List<PortalPaneles> getPanelesByPortalId(Integer id) {
		// TODO Auto-generated method stub
		return portalPanelesDao.getPanelesByPortalId(id);
	}
	
	@Override
	public void deleteByIdPortal(int id) {
		// TODO Auto-generated method stub
		portalPanelesDao.deleteByIdPortal(id);
	}

}
